package com.vibeyoutube.player.data.api

import com.vibeyoutube.player.di.IoDispatcher

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.vibeyoutube.player.data.model.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

private inline fun JSONArray.anyJSONObject(predicate: (JSONObject) -> Boolean): Boolean {
    for (index in 0 until length()) {
        val item = optJSONObject(index) ?: continue
        if (predicate(item)) return true
    }
    return false
}

@Singleton
class InnerTubeClient @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val okHttpClient: OkHttpClient,
    private val gson: Gson
) {

    companion object {
        // Android VR client - returns un-ad-injected streamingData
        private const val CLIENT_NAME = "ANDROID_VR"
        private const val CLIENT_VERSION = "1.60.19"
        private const val ANDROID_SDK_VERSION = 32
        private const val API_KEY = "AIzaSyA8eiZmM1FaDVjRy-df2KTyQ_vz_yYM39w"

        private const val BASE_URL = "https://www.youtube.com/youtubei/v1/"
        private const val USER_AGENT = "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12; en_US; Quest 3)"

        private const val HL = "en"
        private const val GL = "US"
        private const val TIMEZONE = "UTC"
        private const val EXPERIMENTS_TOKEN = ""
    }

    private val jsonMediaType = "application/json".toMediaType()

    private fun buildContext(): JSONObject = JSONObject().apply {
        put("client", JSONObject().apply {
            put("clientName", CLIENT_NAME)
            put("clientVersion", CLIENT_VERSION)
            put("androidSdkVersion", ANDROID_SDK_VERSION)
            put("hl", HL)
            put("gl", GL)
            put("timezone", TIMEZONE)
            put("experimentsToken", EXPERIMENTS_TOKEN)
            put("deviceMake", "Xiaomi")
            put("deviceModel", "Redmi Note 11")
            put("osName", "Android")
            put("osVersion", "12")
            put("userInterfaceTheme", "USER_INTERFACE_THEME_DARK")
        })
    }

    private fun buildRequest(endpoint: String, body: JSONObject): Request {
        return Request.Builder()
            .url("$BASE_URL$endpoint?key=$API_KEY&prettyPrint=false")
            .post(body.toString().toRequestBody(jsonMediaType))
            .header("User-Agent", USER_AGENT)
            .header("Content-Type", "application/json")
            .header("X-YouTube-Client-Name", "301")
            .header("X-YouTube-Client-Version", CLIENT_VERSION)
            .build()
    }

    private suspend fun <T> executeRequest(endpoint: String, body: JSONObject, parser: (JSONObject) -> T): Result<T> = withContext(ioDispatcher) {
        try {
            val request = buildRequest(endpoint, body)
            val response = okHttpClient.newCall(request).execute()
            response.use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${resp.code}: ${resp.message}"))
                }
                val json = JSONObject(resp.body?.string() ?: "{}")
                if (json.has("error")) {
                    val error = json.getJSONObject("error")
                    return@withContext Result.failure(Exception("InnerTube Error: ${error.optString("message", "Unknown")}"))
                }
                Result.success(parser(json))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== PLAYER ====================

    suspend fun getPlayer(videoId: String): Result<VideoDetails> = withContext(ioDispatcher) {
        val body = JSONObject().apply {
            put("videoId", videoId)
            put("context", buildContext())
            put("contentCheckOk", true)
            put("racyCheckOk", true)
            put("params", "")
            put("playbackContext", JSONObject().apply {
                put("contentPlaybackContext", JSONObject().apply {
                    put("html5Preference", "HTML5_PREF_WANTS")
                    put("signatureTimestamp", System.currentTimeMillis() / 1000)
                })
            })
        }

        executeRequest("player", body) { json ->
            parsePlayerResponse(json, videoId)
        }
    }

    private fun parsePlayerResponse(json: JSONObject, videoId: String): VideoDetails {
        val videoDetails = json.optJSONObject("videoDetails")
        val streamingData = json.optJSONObject("streamingData")
        val microformat = json.optJSONObject("microformat")?.optJSONObject("playerMicroformatRenderer")

        val title = videoDetails?.optString("title") ?: "Unknown"
        val channelId = videoDetails?.optString("channelId") ?: ""
        val channelName = videoDetails?.optString("author") ?: ""
        val channelAvatar = videoDetails?.optJSONObject("channelThumbnail")?.optJSONArray("thumbnails")?.optJSONObject(0)?.optString("url") ?: ""
        val duration = videoDetails?.optString("lengthSeconds")?.toLong() ?: 0
        val viewCount = videoDetails?.optString("viewCount")?.toLong() ?: 0
        val publishedAt = microformat?.optString("publishDate")?.let { parseIso8601(it) } ?: System.currentTimeMillis()
        val description = videoDetails?.optString("shortDescription") ?: ""
        val isLive = videoDetails?.optBoolean("isLiveContent") ?: false
        val isShort = duration > 0 && duration <= 60 && !isLive
        val category = microformat?.optString("category") ?: ""
        val tags = videoDetails?.optJSONArray("keywords")?.let { arr ->
            (0 until arr.length()).map { arr.getString(it) }
        } ?: emptyList()
        val likeCount = videoDetails?.optString("likeCount")?.toLong() ?: 0
        val allowsEmbedding = videoDetails?.optBoolean("allowEmbedding") ?: true
        val ageRestricted = videoDetails?.optBoolean("isAgeRestricted") ?: false
        val isPrivate = videoDetails?.optBoolean("isPrivate") ?: false
        val isUnlisted = videoDetails?.optBoolean("isUnlisted") ?: false

        val video = Video(
            id = videoId,
            title = title,
            channelId = channelId,
            channelName = channelName,
            channelAvatar = channelAvatar,
            thumbnailUrl = videoDetails?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")?.optJSONObject(0)?.optString("url") ?: "",
            duration = duration,
            viewCount = viewCount,
            publishedAt = publishedAt,
            description = description,
            isLive = isLive,
            isShort = isShort,
            category = category,
            tags = tags,
            likeCount = likeCount,
            allowsEmbedding = allowsEmbedding,
            ageRestricted = ageRestricted,
            isPrivate = isPrivate,
            isUnlisted = isUnlisted
        )

        val streams = mutableListOf<VideoStream>()
        val audioStreams = mutableListOf<VideoStream>()

        fun parseFormats(arr: org.json.JSONArray?, isAdaptive: Boolean) {
            arr?.let { formats ->
                for (i in 0 until formats.length()) {
                    val f = formats.getJSONObject(i)
                    val url = f.optString("url", "")
                    if (url.isEmpty()) continue

                    val mimeType = f.optString("mimeType", "")
                    val itag = f.optInt("itag", 0)
                    val bitrate = f.optLong("bitrate", 0)
                    val width = f.optInt("width", 0)
                    val height = f.optInt("height", 0)
                    val fps = f.optInt("fps", 30)
                    val quality = f.optString("quality", "")
                    val qualityLabel = f.optString("qualityLabel", "")
                    val contentLength = f.optLong("contentLength", 0)
                    val projectionType = f.optString("projectionType", "RECTANGULAR")
                    val codecs = f.optString("codecs", "")

                    val isAudio = mimeType.startsWith("audio/")
                    val isVideo = mimeType.startsWith("video/")

                    val container = when {
                        mimeType.contains("mp4") -> "mp4"
                        mimeType.contains("webm") -> "webm"
                        mimeType.contains("ogg") -> "ogg"
                        else -> "unknown"
                    }

                    val codec = when {
                        codecs.contains("av01") -> "AV1"
                        codecs.contains("vp9") -> "VP9"
                        codecs.contains("vp8") -> "VP8"
                        codecs.contains("avc1") -> "H.264"
                        codecs.contains("opus") -> "Opus"
                        codecs.contains("mp4a") -> "AAC"
                        else -> "Unknown"
                    }

                    val stream = VideoStream(
                        url = url,
                        itag = itag,
                        mimeType = mimeType,
                        quality = quality,
                        qualityLabel = qualityLabel,
                        width = width,
                        height = height,
                        bitrate = bitrate,
                        fps = fps,
                        isAudioOnly = isAudio,
                        isVideoOnly = isVideo && !isAudio,
                        codec = codec,
                        container = container,
                        contentLength = contentLength,
                        projectionType = projectionType
                    )

                    if (isAudio) {
                        audioStreams.add(stream)
                    } else {
                        streams.add(stream)
                    }
                }
            }
        }

        parseFormats(streamingData?.optJSONArray("formats"), false)
        parseFormats(streamingData?.optJSONArray("adaptiveFormats"), true)

        // Sort streams: video first by quality desc, then audio by bitrate desc
        val sortedStreams = streams.sortedWith(compareByDescending<VideoStream> { it.height }.thenByDescending { it.bitrate })
        val sortedAudio = audioStreams.sortedByDescending { it.bitrate }

        // Parse captions
        val captions = mutableListOf<CaptionTrack>()
        json.optJSONObject("captions")?.optJSONObject("playerCaptionsTracklistRenderer")?.optJSONArray("captionTracks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val c = arr.getJSONObject(i)
                captions.add(CaptionTrack(
                    languageCode = c.optString("languageCode", ""),
                    languageName = c.optJSONObject("name")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: c.optJSONObject("name")?.optString("simpleText", "") ?: "",
                    isAutoGenerated = c.optBoolean("isAutoGenerated", false),
                    url = c.optString("baseUrl", ""),
                    kind = c.optString("kind", "captions")
                ))
            }
        }

        // Parse thumbnails
        val thumbnails = mutableListOf<Thumbnail>()
        videoDetails?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")?.let { arr ->
            for (i in 0 until arr.length()) {
                val t = arr.getJSONObject(i)
                thumbnails.add(Thumbnail(
                    url = t.optString("url", ""),
                    width = t.optInt("width", 0),
                    height = t.optInt("height", 0)
                ))
            }
        }

        // Parse chapters
        val chapters = mutableListOf<Chapter>()
        json.optJSONObject("chapters")?.optJSONObject("chaptersRenderer")?.optJSONArray("chapters")?.let { arr ->
            for (i in 0 until arr.length()) {
                val c = arr.getJSONObject(i).optJSONObject("chapterRenderer")
                if (c != null) {
                    chapters.add(Chapter(
                        title = c.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: "",
                        startTime = c.optString("timeRangeStartMillis", "0").toLong(),
                        endTime = c.optString("timeRangeEndMillis", "0").toLong(),
                        thumbnailUrl = c.optJSONObject("thumbnail")?.optJSONArray("thumbnails")?.optJSONObject(0)?.optString("url") ?: ""
                    ))
                }
            }
        }

        return VideoDetails(
            video = video,
            streams = sortedStreams,
            audioStreams = sortedAudio,
            captions = captions,
            thumbnails = thumbnails,
            chapters = chapters,
            relatedVideos = emptyList(), // Will be fetched separately
            comments = null // Will be fetched separately
        )
    }

    // ==================== SEARCH ====================

    suspend fun search(query: String, pageToken: String? = null): Result<SearchResult> = withContext(ioDispatcher) {
        val body = JSONObject().apply {
            put("query", query)
            put("context", buildContext())
            put("params", pageToken ?: "")
        }

        executeRequest("search", body) { json ->
            parseSearchResponse(json)
        }
    }

    private fun parseSearchResponse(json: JSONObject): SearchResult {
        val videos = linkedMapOf<String, UiVideo>()
        val channels = linkedMapOf<String, Channel>()
        val playlists = linkedMapOf<String, Playlist>()

        fun walk(node: Any?) {
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("videoRenderer")?.let { renderer ->
                        val id = renderer.optString("videoId")
                        if (id.isNotBlank() && !videos.containsKey(id)) {
                            videos[id] = parseVideoRenderer(renderer)
                        }
                    }
                    node.optJSONObject("channelRenderer")?.let { renderer ->
                        val channel = parseChannelRenderer(renderer)
                        if (channel.id.isNotBlank()) channels.putIfAbsent(channel.id, channel)
                    }
                    node.optJSONObject("playlistRenderer")?.let { renderer ->
                        val playlist = parsePlaylistRenderer(renderer)
                        if (playlist.id.isNotBlank()) playlists.putIfAbsent(playlist.id, playlist)
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        walk(node.opt(keys.next()))
                    }
                }
                is JSONArray -> {
                    for (index in 0 until node.length()) {
                        walk(node.opt(index))
                    }
                }
            }
        }

        walk(json)

        fun findContinuation(node: Any?): String? {
            return when (node) {
                is JSONObject -> {
                    node.optJSONObject("continuationCommand")?.optString("token")?.takeIf { it.isNotBlank() }
                        ?: run {
                            val keys = node.keys()
                            var found: String? = null
                            while (keys.hasNext() && found == null) {
                                found = findContinuation(node.opt(keys.next()))
                            }
                            found
                        }
                }
                is JSONArray -> {
                    var found: String? = null
                    for (index in 0 until node.length()) {
                        if (found != null) break
                        found = findContinuation(node.opt(index))
                    }
                    found
                }
                else -> null
            }
        }

        return SearchResult(
            videos = videos.values.toList(),
            channels = channels.values.toList(),
            playlists = playlists.values.toList(),
            continuationToken = findContinuation(json),
            estimatedResults = videos.size.toLong()
        )
    }

    private fun largestThumbnailUrl(renderer: JSONObject): String {
        val thumbnails = renderer.optJSONObject("thumbnail")?.optJSONArray("thumbnails") ?: return ""
        var bestUrl = ""
        var bestWidth = -1
        for (index in 0 until thumbnails.length()) {
            val item = thumbnails.optJSONObject(index) ?: continue
            val width = item.optInt("width", 0)
            if (width > bestWidth) {
                bestWidth = width
                bestUrl = item.optString("url", "")
            }
        }
        return bestUrl
    }

    private fun parseVideoRenderer(v: JSONObject): UiVideo {
        val id = v.optString("videoId")
        val title = v.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: v.optJSONObject("title")?.optString("simpleText") ?: ""
        val thumb = largestThumbnailUrl(v)
        val channel = v.optJSONObject("ownerText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: ""
        val channelAvatar = v.optJSONObject("channelThumbnail")?.optJSONArray("thumbnails")?.optJSONObject(0)?.optString("url") ?: ""
        val durationText = v.optJSONObject("lengthText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: v.optJSONObject("lengthText")?.optString("simpleText") ?: "0:00"
        val duration = parseDuration(durationText)
        val viewCountText = v.optJSONObject("viewCountText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: v.optJSONObject("viewCountText")?.optString("simpleText") ?: "0"
        val viewCount = parseViewCount(viewCountText)
        val publishedText = v.optJSONObject("publishedTimeText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: ""
        val publishedAt = parseRelativeTime(publishedText)
        val isLive = v.optJSONObject("badges")?.optJSONArray("runs")?.anyJSONObject { it.optString("text", "").lowercase().contains("live") } ?: false
        val isShort = duration > 0 && duration <= 60 && !isLive

        return UiVideo(
            id = id,
            title = title,
            channelName = channel,
            channelAvatar = channelAvatar,
            thumbnailUrl = thumb,
            duration = duration,
            viewCount = viewCount,
            publishedAt = publishedAt,
            isLive = isLive,
            isShort = isShort,
            category = ""
        )
    }

    private fun parseChannelRenderer(c: JSONObject): Channel {
        return Channel(
            id = c.optString("channelId", ""),
            name = c.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: c.optJSONObject("title")?.optString("simpleText") ?: "",
            handle = c.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")?.optString("canonicalBaseUrl", "")?.removePrefix("/@") ?: "",
            avatarUrl = c.optJSONObject("thumbnail")?.optJSONArray("thumbnails")?.optJSONObject(0)?.optString("url") ?: "",
            bannerUrl = "",
            description = "",
            subscriberCount = c.optJSONObject("subscriberCountText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text")?.let { parseSubscriberCount(it) } ?: 0,
            videoCount = 0,
            viewCount = 0,
            isVerified = c.optJSONObject("ownerBadges")?.optJSONArray("runs")?.anyJSONObject { it.optJSONObject("metadata")?.optJSONObject("badgeRenderer")?.optString("style").orEmpty().contains("VERIFIED") } ?: false
        )
    }

    private fun parsePlaylistRenderer(p: JSONObject): Playlist {
        return Playlist(
            id = p.optString("playlistId", ""),
            title = p.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: p.optJSONObject("title")?.optString("simpleText") ?: "",
            description = "",
            thumbnailUrl = p.optJSONObject("thumbnail")?.optJSONArray("thumbnails")?.optJSONObject(0)?.optString("url") ?: "",
            channelId = "",
            channelName = p.optJSONObject("shortBylineText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: "",
            videoCount = p.optJSONObject("videoCountText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text")?.let { parseViewCount(it).toInt() } ?: 0,
            viewCount = 0,
            publishedAt = 0,
            isPrivate = false
        )
    }

    // ==================== NEXT / RELATED ====================

    suspend fun getNext(videoId: String, params: String = ""): Result<List<UiVideo>> = withContext(ioDispatcher) {
        val body = JSONObject().apply {
            put("videoId", videoId)
            put("context", buildContext())
            put("params", params)
        }

        executeRequest("next", body) { json ->
            val results = mutableListOf<UiVideo>()
            fun walk(o: JSONObject) {
                if (o.has("compactVideoRenderer")) {
                    val v = o.getJSONObject("compactVideoRenderer")
                    val id = v.optString("videoId")
                    if (id.isNotEmpty()) {
                        results.add(parseCompactVideoRenderer(v))
                    }
                }
                val keys = o.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = o.opt(key)
                    if (value is JSONObject) walk(value)
                }
            }
            walk(json)
            results
        }
    }

    private fun parseCompactVideoRenderer(v: JSONObject): UiVideo {
        val id = v.optString("videoId")
        val title = v.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: ""
        val thumb = largestThumbnailUrl(v)
        val channel = v.optJSONObject("longBylineText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: ""
        val channelAvatar = v.optJSONObject("channelThumbnail")?.optJSONArray("thumbnails")?.optJSONObject(0)?.optString("url") ?: ""
        val durationText = v.optJSONObject("lengthText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: "0:00"
        val duration = parseDuration(durationText)
        val viewCountText = v.optJSONObject("viewCountText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: "0"
        val viewCount = parseViewCount(viewCountText)
        val publishedText = v.optJSONObject("publishedTimeText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: ""
        val publishedAt = parseRelativeTime(publishedText)

        return UiVideo(
            id = id,
            title = title,
            channelName = channel,
            channelAvatar = channelAvatar,
            thumbnailUrl = thumb,
            duration = duration,
            viewCount = viewCount,
            publishedAt = publishedAt,
            isLive = false,
            isShort = duration > 0 && duration <= 60,
            category = ""
        )
    }

    // ==================== COMMENTS ====================

    suspend fun getComments(videoId: String, continuation: String? = null): Result<CommentSection> = withContext(ioDispatcher) {
        val body = JSONObject().apply {
            put("context", buildContext())
            put("videoId", videoId)
            continuation?.let { put("continuation", it) }
        }

        executeRequest("comment/get", body) { json ->
            parseComments(json)
        }
    }

    private fun parseComments(json: JSONObject): CommentSection {
        val comments = mutableListOf<Comment>()
        var continuationToken: String? = null

        fun walk(o: JSONObject) {
            if (o.has("commentRenderer")) {
                val c = o.getJSONObject("commentRenderer")
                comments.add(parseCommentRenderer(c))
            } else if (o.has("continuationItemRenderer")) {
                continuationToken = o.optJSONObject("continuationItemRenderer")?.optJSONObject("continuationEndpoint")?.optJSONObject("continuationCommand")?.optString("token")
            }
            val keys = o.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = o.opt(key)
                if (value is JSONObject) walk(value)
            }
        }

        walk(json)

        return CommentSection(
            comments = comments,
            totalCount = comments.size.toLong(),
            continuationToken = continuationToken
        )
    }

    private fun parseCommentRenderer(c: JSONObject): Comment {
        val author = c.optJSONObject("authorText")?.optJSONArray("runs")?.optJSONObject(0) ?: c.optJSONObject("authorText")?.optString("simpleText", "")?.let { JSONObject().put("text", it) }
        val authorChannelId = c.optJSONObject("authorEndpoint")?.optJSONObject("channelEndpoint")?.optString("channelId") ?: ""
        val authorAvatar = c.optJSONObject("authorThumbnail")?.optJSONArray("thumbnails")?.optJSONObject(0)?.optString("url") ?: ""
        val content = c.optJSONObject("contentText")?.optJSONArray("runs")?.let { runs ->
            (0 until runs.length()).joinToString("") { index -> runs.optJSONObject(index)?.optString("text", "").orEmpty() }
        } ?: c.optJSONObject("contentText")?.optString("simpleText") ?: ""
        val likeCount = c.optJSONObject("actionButtons")?.optJSONArray("commentActionButtonsRenderer")?.optJSONObject(0)?.optJSONObject("likeButton")?.optJSONObject("buttonRenderer")?.optJSONObject("accessibility")?.optJSONObject("accessibilityData")?.optString("label")?.let { parseViewCount(it) } ?: 0
        val replyCount = c.optString("replyCount", "0").toLong()
        val publishedAt = c.optJSONObject("publishedTimeText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text")?.let { parseRelativeTime(it) } ?: System.currentTimeMillis()
        val isPinned = c.optBoolean("isPinned", false)
        val isHearted = c.optBoolean("creatorHeart", false)

        return Comment(
            id = c.optString("commentId", ""),
            author = CommentAuthor(
                channelId = authorChannelId,
                name = author?.optString("text") ?: "",
                avatarUrl = authorAvatar,
                isVerified = false
            ),
            content = content,
            likeCount = likeCount,
            replyCount = replyCount,
            publishedAt = publishedAt,
            isPinned = isPinned,
            isHearted = isHearted
        )
    }

    // ==================== HELPERS ====================

    private fun parseDuration(text: String): Long {
        val parts = text.split(":").map { it.toLongOrNull() ?: 0 }
        return when (parts.size) {
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            2 -> parts[0] * 60 + parts[1]
            1 -> parts[0]
            else -> 0
        }
    }

    private fun parseViewCount(text: String): Long {
        val clean = text.replace(Regex("[^0-9.KMBkmb]"), "").uppercase()
        return when {
            clean.endsWith("B") -> (clean.removeSuffix("B").toDouble() * 1_000_000_000).toLong()
            clean.endsWith("M") -> (clean.removeSuffix("M").toDouble() * 1_000_000).toLong()
            clean.endsWith("K") -> (clean.removeSuffix("K").toDouble() * 1_000).toLong()
            else -> clean.toLongOrNull() ?: 0
        }
    }

    private fun parseSubscriberCount(text: String): Long {
        return parseViewCount(text.replace(" subscribers", "").replace(" subscriber", ""))
    }

    private fun parseRelativeTime(text: String): Long {
        val lower = text.lowercase()
        val now = System.currentTimeMillis()
        return when {
            lower.contains("just now") -> now
            lower.contains("minute") -> {
                val num = lower.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 1
                now - num * 60 * 1000
            }
            lower.contains("hour") -> {
                val num = lower.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 1
                now - num * 3600 * 1000
            }
            lower.contains("day") -> {
                val num = lower.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 1
                now - num * 86400 * 1000
            }
            lower.contains("week") -> {
                val num = lower.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 1
                now - num * 604800 * 1000
            }
            lower.contains("month") -> {
                val num = lower.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 1
                now - num * 2592000 * 1000
            }
            lower.contains("year") -> {
                val num = lower.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 1
                now - num * 31536000 * 1000
            }
            else -> now
        }
    }

    private fun parseIso8601(dateString: String): Long {
        try {
            return java.time.Instant.parse(dateString).toEpochMilli()
        } catch (e: Exception) {
            return System.currentTimeMillis()
        }
    }
}

