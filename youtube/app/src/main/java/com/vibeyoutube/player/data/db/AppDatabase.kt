package com.vibeyoutube.player.data.db

import androidx.room.*
import com.vibeyoutube.player.data.model.*
import kotlinx.coroutines.flow.Flow

@Database(
    entities = [
        VideoEntity::class,
        HistoryEntity::class,
        WatchLaterEntity::class,
        LikedVideoEntity::class,
        PlaylistEntity::class,
        PlaylistVideoEntity::class,
        DownloadEntity::class,
        SubtitleEntity::class,
        ChannelEntity::class,
        SearchHistoryEntity::class,
        SponsorSegmentEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun videoDao(): VideoDao
    abstract fun historyDao(): HistoryDao
    abstract fun watchLaterDao(): WatchLaterDao
    abstract fun likedVideoDao(): LikedVideoDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun downloadDao(): DownloadDao
    abstract fun subtitleDao(): SubtitleDao
    abstract fun channelDao(): ChannelDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun sponsorSegmentDao(): SponsorSegmentDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: android.content.Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vibeyoutube.db"
                ).apply {
                    fallbackToDestructiveMigration()
                    setJournalMode(JournalMode.WAL)
                    setAutoCloseTimeout(30)
                }.build().also { INSTANCE = it }
            }
    }
}

// ==================== ENTITIES ====================

@Entity(tableName = "videos", indices = [
    Index(value = ["channelId"]),
    Index(value = ["publishedAt"]),
    Index(value = ["isDownloaded"]),
    Index(value = ["isShort"])
])
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val channelId: String,
    val channelName: String,
    val channelAvatar: String,
    val thumbnailUrl: String,
    val duration: Long,
    val viewCount: Long,
    val publishedAt: Long,
    val description: String = "",
    val isLive: Boolean = false,
    val isShort: Boolean = false,
    val category: String = "",
    val tags: String = "", // JSON
    val likeCount: Long = 0,
    val dislikeCount: Long = 0,
    val commentCount: Long = 0,
    val allowsEmbedding: Boolean = true,
    val ageRestricted: Boolean = false,
    val isPrivate: Boolean = false,
    val isUnlisted: Boolean = false,
    val isDownloaded: Boolean = false,
    val downloadPath: String? = null,
    val downloadQuality: String? = null,
    val addedToWatchLater: Boolean = false,
    val isLiked: Boolean = false,
    val watchProgress: Float = 0f,
    val lastWatchedAt: Long = 0,
    val cachedAt: Long = System.currentTimeMillis()
) {
    fun toVideo(): Video = Video(
        id = id, title = title, channelId = channelId, channelName = channelName,
        channelAvatar = channelAvatar, thumbnailUrl = thumbnailUrl, duration = duration,
        viewCount = viewCount, publishedAt = publishedAt, description = description,
        isLive = isLive, isShort = isShort, category = category,
        tags = kotlinx.serialization.json.Json.decodeFromString(tags),
        likeCount = likeCount, dislikeCount = dislikeCount, commentCount = commentCount,
        allowsEmbedding = allowsEmbedding, ageRestricted = ageRestricted,
        isPrivate = isPrivate, isUnlisted = isUnlisted,
        isDownloaded = isDownloaded, downloadPath = downloadPath,
        downloadQuality = downloadQuality, addedToWatchLater = addedToWatchLater,
        isLiked = isLiked, watchProgress = watchProgress, lastWatchedAt = lastWatchedAt
    )
}

@Entity(tableName = "history", indices = [
    Index(value = ["watchedAt"], sortOrder = Index.SortOrder.DESC),
    Index(value = ["videoId"])
])
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val watchedAt: Long = System.currentTimeMillis(),
    val watchDuration: Long = 0,
    val progress: Float = 0f
)

@Entity(tableName = "watch_later", indices = [Index(value = ["addedAt"], sortOrder = Index.SortOrder.DESC)])
data class WatchLaterEntity(
    @PrimaryKey val videoId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "liked_videos", indices = [Index(value = ["likedAt"], sortOrder = Index.SortOrder.DESC)])
data class LikedVideoEntity(
    @PrimaryKey val videoId: String,
    val likedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists", indices = [Index(value = ["createdAt"], sortOrder = Index.SortOrder.DESC)])
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
    val thumbnailUrl: String = "",
    val channelId: String = "",
    val channelName: String = "",
    val videoCount: Int = 0,
    val viewCount: Long = 0,
    val publishedAt: Long = 0,
    val isPrivate: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_videos", primaryKeys = ["playlistId", "videoId"], indices = [Index(value = ["position"])])
data class PlaylistVideoEntity(
    val playlistId: String,
    val videoId: String,
    val position: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads", indices = [
    Index(value = ["status"]),
    Index(value = ["videoId"]),
    Index(value = ["downloadedAt"], sortOrder = Index.SortOrder.DESC)
])
data class DownloadEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val thumbnailUrl: String,
    val channelName: String,
    val duration: Long,
    val quality: String,
    val filePath: String,
    val fileSize: Long,
    val downloadedBytes: Long = 0,
    val status: Int = 0, // 0=pending, 1=downloading, 2=paused, 3=completed, 4=failed
    val errorMessage: String? = null,
    val isAudioOnly: Boolean = false,
    val downloadedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = 0
) {
    companion object {
        const val STATUS_PENDING = 0
        const val STATUS_DOWNLOADING = 1
        const val STATUS_PAUSED = 2
        const val STATUS_COMPLETED = 3
        const val STATUS_FAILED = 4
    }

    val progress: Float get() = if (fileSize > 0) downloadedBytes.toFloat() / fileSize else 0f
}

@Entity(tableName = "subtitles", primaryKeys = ["videoId", "languageCode"])
data class SubtitleEntity(
    val videoId: String,
    val languageCode: String,
    val languageName: String,
    val filePath: String,
    val isAutoGenerated: Boolean = false,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "channels", indices = [Index(value = ["subscriberCount"], sortOrder = Index.SortOrder.DESC)])
data class ChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val handle: String = "",
    val avatarUrl: String = "",
    val bannerUrl: String = "",
    val description: String = "",
    val subscriberCount: Long = 0,
    val videoCount: Long = 0,
    val viewCount: Long = 0,
    val isVerified: Boolean = false,
    val badges: String = "", // JSON
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history", indices = [Index(value = ["searchedAt"], sortOrder = Index.SortOrder.DESC)])
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val query: String,
    val searchedAt: Long = System.currentTimeMillis(),
    val resultCount: Int = 0
)

@Entity(tableName = "sponsor_segments", indices = [Index(value = ["videoId"])])
data class SponsorSegmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val segmentId: String,
    val startTime: Float,
    val endTime: Float,
    val category: String,
    val votes: Int,
    val locked: Int,
    val hidden: Int,
    val shadowHidden: Int,
    val userId: String,
    val uuid: String,
    val submitted: String,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val key: String,
    val value: String
)

// ==================== DAOs ====================

@Dao
interface VideoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(videos: List<VideoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(video: VideoEntity)

    @Query("SELECT * FROM videos WHERE id = :id")
    suspend fun getById(id: String): VideoEntity?

    @Query("SELECT * FROM videos WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<VideoEntity>

    @Query("SELECT * FROM videos WHERE category = :category ORDER BY publishedAt DESC LIMIT :limit")
    suspend fun getByCategory(category: String, limit: Int): List<VideoEntity>

    @Query("SELECT * FROM videos WHERE isShort = 1 ORDER BY publishedAt DESC LIMIT :limit")
    suspend fun getShorts(limit: Int): List<VideoEntity>

    @Query("SELECT * FROM videos WHERE isDownloaded = 1 ORDER BY cachedAt DESC")
    suspend fun getDownloaded(): List<VideoEntity>

    @Query("SELECT * FROM videos WHERE channelId = :channelId ORDER BY publishedAt DESC LIMIT :limit")
    suspend fun getByChannel(channelId: String, limit: Int): List<VideoEntity>

    @Query("SELECT * FROM videos WHERE title LIKE '%' || :query || '%' OR channelName LIKE '%' || :query || '%' ORDER BY viewCount DESC LIMIT :limit")
    suspend fun searchLocal(query: String, limit: Int): List<VideoEntity>

    @Query("UPDATE videos SET watchProgress = :progress, lastWatchedAt = :time WHERE id = :id")
    suspend fun updateWatchProgress(id: String, progress: Float, time: Long)

    @Query("UPDATE videos SET isDownloaded = :downloaded, downloadPath = :path, downloadQuality = :quality WHERE id = :id")
    suspend fun updateDownloadStatus(id: String, downloaded: Boolean, path: String?, quality: String?)

    @Query("UPDATE videos SET addedToWatchLater = :added WHERE id = :id")
    suspend fun updateWatchLater(id: String, added: Boolean)

    @Query("UPDATE videos SET isLiked = :liked WHERE id = :id")
    suspend fun updateLiked(id: String, liked: Boolean)

    @Query("DELETE FROM videos WHERE cachedAt < :threshold")
    suspend fun cleanupOldCache(threshold: Long)

    @RawQuery(observedEntities = [VideoEntity::class])
    fun getAllPaged(query: androidx.sqlite.db.SimpleSQLiteQuery): androidx.paging.PagingSource<Int, VideoEntity>
}

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(history: HistoryEntity)

    @Query("SELECT * FROM history ORDER BY watchedAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<HistoryEntity>

    @Query("SELECT * FROM history WHERE videoId = :videoId ORDER BY watchedAt DESC LIMIT 1")
    suspend fun getLastWatch(videoId: String): HistoryEntity?

    @Query("DELETE FROM history WHERE watchedAt < :threshold")
    suspend fun cleanupOld(threshold: Long)

    @Query("DELETE FROM history WHERE videoId = :videoId")
    suspend fun removeFromHistory(videoId: String)

    @Query("DELETE FROM history")
    suspend fun clearAll()

    @RawQuery(observedEntities = [HistoryEntity::class])
    fun getAllPaged(query: androidx.sqlite.db.SimpleSQLiteQuery): androidx.paging.PagingSource<Int, HistoryEntity>
}

@Dao
interface WatchLaterDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(item: WatchLaterEntity)

    @Query("DELETE FROM watch_later WHERE videoId = :videoId")
    suspend fun remove(videoId: String)

    @Query("SELECT * FROM watch_later ORDER BY addedAt DESC")
    suspend fun getAll(): List<WatchLaterEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM watch_later WHERE videoId = :videoId)")
    suspend fun isInWatchLater(videoId: String): Boolean

    @RawQuery(observedEntities = [WatchLaterEntity::class])
    fun getAllPaged(query: androidx.sqlite.db.SimpleSQLiteQuery): androidx.paging.PagingSource<Int, WatchLaterEntity>
}

@Dao
interface LikedVideoDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(item: LikedVideoEntity)

    @Query("DELETE FROM liked_videos WHERE videoId = :videoId")
    suspend fun remove(videoId: String)

    @Query("SELECT * FROM liked_videos ORDER BY likedAt DESC")
    suspend fun getAll(): List<LikedVideoEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM liked_videos WHERE videoId = :videoId)")
    suspend fun isLiked(videoId: String): Boolean

    @RawQuery(observedEntities = [LikedVideoEntity::class])
    fun getAllPaged(query: androidx.sqlite.db.SimpleSQLiteQuery): androidx.paging.PagingSource<Int, LikedVideoEntity>
}

@Dao
interface PlaylistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addVideo(crossRef: PlaylistVideoEntity)

    @Query("DELETE FROM playlist_videos WHERE playlistId = :playlistId AND videoId = :videoId")
    suspend fun removeVideo(playlistId: String, videoId: String)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: String)

    @Query("SELECT * FROM playlists ORDER BY updatedAt DESC")
    suspend fun getAll(): List<PlaylistEntity>

    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun getById(id: String): PlaylistEntity?

    @Query("SELECT pv.* FROM playlist_videos pv WHERE pv.playlistId = :playlistId ORDER BY pv.position")
    suspend fun getVideos(playlistId: String): List<PlaylistVideoEntity>
}

@Dao
interface DownloadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(download: DownloadEntity)

    @Query("SELECT * FROM downloads WHERE videoId = :videoId")
    suspend fun getByVideoId(videoId: String): DownloadEntity?

    @Query("SELECT * FROM downloads WHERE status IN (0, 1, 2)")
    suspend fun getActive(): List<DownloadEntity>

    @Query("SELECT * FROM downloads WHERE status = 3 ORDER BY downloadedAt DESC")
    suspend fun getCompleted(): List<DownloadEntity>

    @Query("SELECT * FROM downloads ORDER BY downloadedAt DESC")
    suspend fun getAll(): List<DownloadEntity>

    @Query("UPDATE downloads SET status = :status, downloadedBytes = :bytes, errorMessage = :error WHERE videoId = :videoId")
    suspend fun updateProgress(videoId: String, status: Int, bytes: Long, error: String?)

    @Query("DELETE FROM downloads WHERE videoId = :videoId")
    suspend fun delete(videoId: String)

    @RawQuery(observedEntities = [DownloadEntity::class])
    fun getAllPaged(query: androidx.sqlite.db.SimpleSQLiteQuery): androidx.paging.PagingSource<Int, DownloadEntity>
}

@Dao
interface SubtitleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subtitle: SubtitleEntity)

    @Query("SELECT * FROM subtitles WHERE videoId = :videoId")
    suspend fun getByVideoId(videoId: String): List<SubtitleEntity>

    @Query("DELETE FROM subtitles WHERE videoId = :videoId AND languageCode = :lang")
    suspend fun delete(videoId: String, lang: String)
}

@Dao
interface ChannelDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(channel: ChannelEntity)

    @Query("SELECT * FROM channels WHERE id = :id")
    suspend fun getById(id: String): ChannelEntity?

    @Query("SELECT * FROM channels WHERE handle = :handle")
    suspend fun getByHandle(handle: String): ChannelEntity?
}

@Dao
interface SearchHistoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(item: SearchHistoryEntity)

    @Query("SELECT DISTINCT query FROM search_history ORDER BY searchedAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<String>

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun remove(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}

@Dao
interface SponsorSegmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(segments: List<SponsorSegmentEntity>)

    @Query("SELECT * FROM sponsor_segments WHERE videoId = :videoId")
    suspend fun getByVideoId(videoId: String): List<SponsorSegmentEntity>

    @Query("DELETE FROM sponsor_segments WHERE videoId = :videoId")
    suspend fun clearForVideo(videoId: String)

    @Query("DELETE FROM sponsor_segments WHERE cachedAt < :threshold")
    suspend fun cleanupOld(threshold: Long)
}

@Dao
interface SettingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun set(setting: AppSettingsEntity)

    @Query("SELECT value FROM app_settings WHERE key = :key")
    suspend fun get(key: String): String?

    @Query("SELECT * FROM app_settings")
    suspend fun getAll(): List<AppSettingsEntity>

    @Query("DELETE FROM app_settings WHERE key = :key")
    suspend fun delete(key: String)
}

// ==================== TYPE CONVERTERS ====================

class Converters {
    @TypeConverter
    fun fromStringList(list: List<String>): String = kotlinx.serialization.json.Json.encodeToString(list)

    @TypeConverter
    fun toStringList(json: String): List<String> = kotlinx.serialization.json.Json.decodeFromString(json)
}