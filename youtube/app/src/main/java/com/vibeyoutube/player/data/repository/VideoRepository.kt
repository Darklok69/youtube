package com.vibeyoutube.player.data.repository

import com.vibeyoutube.player.data.db.LikedVideoEntity
import com.vibeyoutube.player.data.db.SearchHistoryEntity
import com.vibeyoutube.player.data.db.WatchLaterEntity

import com.vibeyoutube.player.di.IoDispatcher
import com.vibeyoutube.player.di.MainDispatcher

import androidx.lifecycle.LiveData
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.cachedIn
import androidx.room.RawQuery
import androidx.sqlite.db.SimpleSQLiteQuery
import com.vibeyoutube.player.data.api.InnerTubeClient
import com.vibeyoutube.player.data.api.Result
import com.vibeyoutube.player.data.db.*
import com.vibeyoutube.player.data.model.*
import com.vibeyoutube.player.sponsorblock.SponsorBlockClient
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRepository @Inject constructor(
    private val database: AppDatabase,
    private val innerTubeClient: InnerTubeClient,
    private val sponsorBlockClient: SponsorBlockClient,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher
) {

    private val videoDao = database.videoDao()
    private val historyDao = database.historyDao()
    private val watchLaterDao = database.watchLaterDao()
    private val likedVideoDao = database.likedVideoDao()
    private val downloadDao = database.downloadDao()
    private val sponsorSegmentDao = database.sponsorSegmentDao()
    private val searchHistoryDao = database.searchHistoryDao()
    private val pagingScope = CoroutineScope(SupervisorJob() + mainDispatcher)

    // Cache for video details
    private val videoDetailsCache = mutableMapOf<String, VideoDetails>()
    private val MAX_CACHE_SIZE = 50

    // ==================== VIDEO DETAILS ====================

    suspend fun getVideoDetails(videoId: String, forceRefresh: Boolean = false): Result<VideoDetails> = withContext(ioDispatcher) {
        if (!forceRefresh) {
            videoDetailsCache[videoId]?.let { return@withContext Result.success(it) }
        }

        val playerResult = innerTubeClient.getPlayer(videoId)
        if (playerResult.isSuccess()) {
            val details = playerResult.getOrThrow()

            // Fetch sponsor segments in parallel
            val sponsorResult = sponsorBlockClient.getSegments(videoId)
            val finalDetails = if (sponsorResult.isSuccess()) {
                details.copy(comments = details.comments) // Sponsor segments handled separately
            } else {
                details
            }

            // Cache the result
            if (videoDetailsCache.size >= MAX_CACHE_SIZE) {
                val firstKey = videoDetailsCache.keys.firstOrNull()
                firstKey?.let { videoDetailsCache.remove(it) }
            }
            videoDetailsCache[videoId] = finalDetails

            // Cache video entity locally
            cacheVideoEntity(finalDetails.video)

            // Cache sponsor segments
            if (sponsorResult.isSuccess()) {
                cacheSponsorSegments(videoId, sponsorResult.getOrThrow())
            }

            Result.success(finalDetails)
        } else {
            // Try to get from local cache
            videoDao.getById(videoId)?.let { cached ->
                Result.success(VideoDetails(
                    video = cached.toVideo(),
                    streams = emptyList(),
                    audioStreams = emptyList(),
                    captions = emptyList(),
                    thumbnails = emptyList(),
                    chapters = emptyList(),
                    relatedVideos = emptyList(),
                    comments = null
                ))
            } ?: Result.failure(playerResult.getOrNull()?.let { Exception("Video not found") } ?: Exception("Failed to load video"))
        }
    }

    private suspend fun cacheVideoEntity(video: Video) {
        videoDao.insert(VideoEntity(
            id = video.id,
            title = video.title,
            channelId = video.channelId,
            channelName = video.channelName,
            channelAvatar = video.channelAvatar,
            thumbnailUrl = video.thumbnailUrl,
            duration = video.duration,
            viewCount = video.viewCount,
            publishedAt = video.publishedAt,
            description = video.description,
            isLive = video.isLive,
            isShort = video.isShort,
            category = video.category,
            tags = Json.encodeToString(ListSerializer(String.serializer()), video.tags),
            likeCount = video.likeCount,
            dislikeCount = video.dislikeCount,
            commentCount = video.commentCount,
            allowsEmbedding = video.allowsEmbedding,
            ageRestricted = video.ageRestricted,
            isPrivate = video.isPrivate,
            isUnlisted = video.isUnlisted,
            isDownloaded = video.isDownloaded,
            downloadPath = video.downloadPath,
            downloadQuality = video.downloadQuality,
            addedToWatchLater = video.addedToWatchLater,
            isLiked = video.isLiked,
            watchProgress = video.watchProgress,
            lastWatchedAt = video.lastWatchedAt
        ))
    }

    private suspend fun cacheSponsorSegments(videoId: String, segments: List<SponsorSegment>) {
        val entities = segments.map { segment ->
            SponsorSegmentEntity(
                videoId = videoId,
                segmentId = segment.segmentId,
                startTime = segment.startTime,
                endTime = segment.endTime,
                category = segment.category,
                votes = segment.votes,
                locked = segment.locked,
                hidden = segment.hidden,
                shadowHidden = segment.shadowHidden,
                userId = segment.userId,
                uuid = segment.uuid,
                submitted = segment.submitted
            )
        }
        sponsorSegmentDao.insertAll(entities)
    }

    suspend fun getSponsorSegments(videoId: String): List<SponsorSegment> = withContext(ioDispatcher) {
        val cached = sponsorSegmentDao.getByVideoId(videoId)
        if (cached.isNotEmpty()) {
            return@withContext cached.map { it.toSponsorSegment() }
        }
        // Fetch from API
        sponsorBlockClient.getSegments(videoId).getOrNull() ?: emptyList()
    }

    private fun SponsorSegmentEntity.toSponsorSegment(): SponsorSegment = SponsorSegment(
        segmentId = segmentId,
        videoId = videoId,
        startTime = startTime,
        endTime = endTime,
        category = category,
        votes = votes,
        locked = locked,
        hidden = hidden,
        shadowHidden = shadowHidden,
        userId = userId,
        uuid = uuid,
        submitted = submitted
    )

    // ==================== SEARCH ====================

    suspend fun search(query: String, pageToken: String? = null): Result<SearchResult> =
        innerTubeClient.search(query, pageToken)

    suspend fun addSearchHistory(query: String) = withContext(ioDispatcher) {
        searchHistoryDao.add(SearchHistoryEntity(query = query, resultCount = 0))
    }

    suspend fun getSearchHistory(limit: Int = 10): List<String> = withContext(ioDispatcher) {
        searchHistoryDao.getRecent(limit)
    }

    suspend fun removeSearchHistory(query: String) = withContext(ioDispatcher) {
        searchHistoryDao.remove(query)
    }

    suspend fun clearSearchHistory() = withContext(ioDispatcher) {
        searchHistoryDao.clearAll()
    }

    // ==================== HOME FEED ====================

    suspend fun getHomeFeed(): Result<List<UiVideo>> = withContext(ioDispatcher) {
        // Try to get trending/popular videos
        innerTubeClient.search("trending videos", null).map { result ->
            result.videos.take(20)
        }
    }

    fun getTrendingPaged(): Flow<androidx.paging.PagingData<UiVideo>> = Pager(
        PagingConfig(pageSize = 20, enablePlaceholders = false)
    ) {
        object : PagingSource<Int, UiVideo>() {
            override suspend fun load(params: PagingSource.LoadParams<Int>): PagingSource.LoadResult<Int, UiVideo> {
                return try {
                    val page = params.key ?: 1
                    val result = innerTubeClient.search("trending", if (page > 1) "page=$page" else null).getOrThrow()
                    PagingSource.LoadResult.Page(
                        data = result.videos,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (result.videos.size < 20) null else page + 1
                    )
                } catch (e: Exception) {
                    PagingSource.LoadResult.Error(e)
                }
            }

            override fun getRefreshKey(state: PagingState<Int, UiVideo>): Int? {
                return state.anchorPosition?.let { state.closestPageToPosition(it)?.prevKey?.plus(1) }
            }
        }
    }.flow.cachedIn(pagingScope)

    fun getShortsPaged(): Flow<androidx.paging.PagingData<UiVideo>> = Pager(
        PagingConfig(pageSize = 20, enablePlaceholders = false)
    ) {
        object : PagingSource<Int, UiVideo>() {
            override suspend fun load(params: PagingSource.LoadParams<Int>): PagingSource.LoadResult<Int, UiVideo> {
                return try {
                    val page = params.key ?: 1
                    val result = innerTubeClient.search("#shorts", if (page > 1) "page=$page" else null).getOrThrow()
                    val shorts = result.videos.filter { it.isShort }
                    PagingSource.LoadResult.Page(
                        data = shorts,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (shorts.size < 20) null else page + 1
                    )
                } catch (e: Exception) {
                    PagingSource.LoadResult.Error(e)
                }
            }

            override fun getRefreshKey(state: PagingState<Int, UiVideo>): Int? {
                return state.anchorPosition?.let { state.closestPageToPosition(it)?.prevKey?.plus(1) }
            }
        }
    }.flow.cachedIn(pagingScope)

    suspend fun getTrending(limit: Int = 20): Result<List<UiVideo>> = withContext(ioDispatcher) {
        innerTubeClient.search("trending", null).map { it.videos.take(limit) }
    }

    suspend fun getShorts(limit: Int = 20): Result<List<UiVideo>> = withContext(ioDispatcher) {
        // Search for shorts content
        innerTubeClient.search("#shorts", null).map { it.videos.filter { it.isShort }.take(limit) }
    }

    suspend fun getRelatedVideos(videoId: String): Result<List<UiVideo>> = withContext(ioDispatcher) {
        innerTubeClient.getNext(videoId)
    }

    // ==================== HISTORY ====================

    suspend fun addToHistory(videoId: String, watchDuration: Long = 0, progress: Float = 0f) = withContext(ioDispatcher) {
        historyDao.insert(HistoryEntity(videoId = videoId, watchDuration = watchDuration, progress = progress))
        videoDao.updateWatchProgress(videoId, progress, System.currentTimeMillis())
    }

    fun getHistoryPaged(): Flow<androidx.paging.PagingData<com.vibeyoutube.player.data.db.HistoryEntity>> = Pager(
        PagingConfig(pageSize = 20, enablePlaceholders = false)
    ) {
        historyDao.getAllPaged(SimpleSQLiteQuery("SELECT * FROM history ORDER BY watchedAt DESC"))
    }.flow.cachedIn(pagingScope)

    suspend fun removeFromHistory(videoId: String) = withContext(ioDispatcher) {
        historyDao.removeFromHistory(videoId)
    }

    suspend fun clearHistory() = withContext(ioDispatcher) {
        historyDao.clearAll()
    }

    // ==================== WATCH LATER ====================

    suspend fun toggleWatchLater(videoId: String): Boolean = withContext(ioDispatcher) {
        val isIn = watchLaterDao.isInWatchLater(videoId)
        if (isIn) {
            watchLaterDao.remove(videoId)
            videoDao.updateWatchLater(videoId, false)
        } else {
            watchLaterDao.add(WatchLaterEntity(videoId = videoId))
            videoDao.updateWatchLater(videoId, true)
        }
        !isIn
    }

    fun getWatchLaterPaged(): Flow<androidx.paging.PagingData<com.vibeyoutube.player.data.db.WatchLaterEntity>> = Pager(
        PagingConfig(pageSize = 20, enablePlaceholders = false)
    ) {
        watchLaterDao.getAllPaged(SimpleSQLiteQuery("SELECT * FROM watch_later ORDER BY addedAt DESC"))
    }.flow.cachedIn(pagingScope)

    suspend fun isInWatchLater(videoId: String): Boolean = withContext(ioDispatcher) {
        watchLaterDao.isInWatchLater(videoId)
    }

    // ==================== LIKED VIDEOS ====================

    suspend fun toggleLike(videoId: String): Boolean = withContext(ioDispatcher) {
        val isLiked = likedVideoDao.isLiked(videoId)
        if (isLiked) {
            likedVideoDao.remove(videoId)
            videoDao.updateLiked(videoId, false)
        } else {
            likedVideoDao.add(LikedVideoEntity(videoId = videoId))
            videoDao.updateLiked(videoId, true)
        }
        !isLiked
    }

    fun getLikedPaged(): Flow<androidx.paging.PagingData<com.vibeyoutube.player.data.db.LikedVideoEntity>> = Pager(
        PagingConfig(pageSize = 20, enablePlaceholders = false)
    ) {
        likedVideoDao.getAllPaged(SimpleSQLiteQuery("SELECT * FROM liked_videos ORDER BY likedAt DESC"))
    }.flow.cachedIn(pagingScope)

    suspend fun isLiked(videoId: String): Boolean = withContext(ioDispatcher) {
        likedVideoDao.isLiked(videoId)
    }

    // ==================== DOWNLOADS ====================

    suspend fun startDownload(
        videoId: String,
        title: String,
        thumbnailUrl: String,
        channelName: String,
        duration: Long,
        quality: String,
        filePath: String,
        fileSize: Long,
        isAudioOnly: Boolean = false
    ) = withContext(ioDispatcher) {
        downloadDao.insert(com.vibeyoutube.player.data.db.DownloadEntity(
            videoId = videoId,
            title = title,
            thumbnailUrl = thumbnailUrl,
            channelName = channelName,
            duration = duration,
            quality = quality,
            filePath = filePath,
            fileSize = fileSize,
            isAudioOnly = isAudioOnly
        ))
    }

    suspend fun updateDownloadProgress(videoId: String, status: Int, bytes: Long, error: String? = null) = withContext(ioDispatcher) {
        downloadDao.updateProgress(videoId, status, bytes, error)
        if (status == com.vibeyoutube.player.data.db.DownloadEntity.STATUS_COMPLETED) {
            downloadDao.getByVideoId(videoId)?.let { download ->
                videoDao.updateDownloadStatus(videoId, true, download.filePath, download.quality)
            }
        }
    }

    suspend fun getActiveDownloads(): List<com.vibeyoutube.player.data.db.DownloadEntity> = withContext(ioDispatcher) {
        downloadDao.getActive()
    }

    suspend fun getCompletedDownloads(): List<com.vibeyoutube.player.data.db.DownloadEntity> = withContext(ioDispatcher) {
        downloadDao.getCompleted()
    }

    fun getAllDownloadsPaged(): Flow<androidx.paging.PagingData<com.vibeyoutube.player.data.db.DownloadEntity>> = Pager(
        PagingConfig(pageSize = 20, enablePlaceholders = false)
    ) {
        downloadDao.getAllPaged(SimpleSQLiteQuery("SELECT * FROM downloads ORDER BY downloadedAt DESC"))
    }.flow.cachedIn(pagingScope)

    suspend fun deleteDownload(videoId: String, deleteFile: Boolean = true) = withContext(ioDispatcher) {
        val download = downloadDao.getByVideoId(videoId)
        if (deleteFile && download != null) {
            java.io.File(download.filePath).delete()
        }
        downloadDao.delete(videoId)
        videoDao.updateDownloadStatus(videoId, false, null, null)
    }

    // ==================== CACHE MANAGEMENT ====================

    suspend fun clearVideoCache() = withContext(ioDispatcher) {
        videoDetailsCache.clear()
        val threshold = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000) // 7 days
        videoDao.cleanupOldCache(threshold)
        sponsorSegmentDao.cleanupOld(threshold)
        historyDao.cleanupOld(threshold)
    }

    suspend fun getCacheSize(): Long = withContext(ioDispatcher) {
        // Calculate approximate cache size
        0L // TODO: Implement actual cache size calculation
    }
}