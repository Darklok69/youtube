package com.vibeyoutube.player.sponsorblock

import com.vibeyoutube.player.di.IoDispatcher

import com.vibeyoutube.player.data.model.SponsorSegment
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SponsorBlockClient @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val okHttpClient: OkHttpClient,
    private val json: Json
) {

    companion object {
        private const val BASE_URL = "https://sponsor.ajay.app/api/"
        private const val USER_AGENT = "VibeYouTube/1.0"
    }

    private val apiClient = okHttpClient.newBuilder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", USER_AGENT)
                .build()
            chain.proceed(request)
        }
        .build()

    suspend fun getSegments(videoId: String, categories: List<String> = getDefaultCategories()): Result<List<SponsorSegment>> = withContext(ioDispatcher) {
        try {
            val categoryParam = categories.joinToString(",")
            val url = "${BASE_URL}skipSegments?videoID=$videoId&categories=$categoryParam&requiredSegments=all&actionType=skip"
            val request = Request.Builder().url(url).get().build()

            val response = apiClient.newCall(request).execute()
            response.use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${resp.code}"))
                }
                val body = resp.body?.string() ?: "[]"
                val segments = json.decodeFromString<List<SponsorSegment>>(body)
                Result.success(segments.filter { it.votes > 0 && it.hidden != true && it.shadowHidden != true })
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitSegment(
        videoId: String,
        startTime: Float,
        endTime: Float,
        category: String,
        userId: String,
        uuid: String
    ): Result<Unit> = withContext(ioDispatcher) {
        try {
            val url = "${BASE_URL}submitSegment"
            val jsonBody = JSONObject()
                .put("videoID", videoId)
                .put("startTime", startTime)
                .put("endTime", endTime)
                .put("category", category)
                .put("userID", userId)
                .put("UUID", uuid)
                .put("service", "YouTube")
                .toString()

            val request = Request.Builder()
                .url(url)
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            val response = apiClient.newCall(request).execute()
            response.use { resp ->
                if (resp.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Failed to submit segment: ${resp.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun voteSegment(uuid: String, userId: String, type: Int): Result<Unit> = withContext(ioDispatcher) {
        try {
            val url = "${BASE_URL}voteSegment"
            val jsonBody = JSONObject()
                .put("UUID", uuid)
                .put("userID", userId)
                .put("type", type)
                .toString()

            val request = Request.Builder()
                .url(url)
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            val response = apiClient.newCall(request).execute()
            response.use { resp ->
                if (resp.isSuccessful) Result.success(Unit) else Result.failure(Exception("Vote failed: ${resp.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getDefaultCategories(): List<String> = listOf(
        "sponsor",
        "intro",
        "outro",
        "selfpromo",
        "interaction",
        "music_offtopic",
        "filler"
    )

    fun getSkippableCategories(): List<String> = listOf(
        "sponsor",
        "intro",
        "outro",
        "selfpromo",
        "interaction",
        "filler"
    )
}

// Result wrapper (same as InnerTubeClient)
sealed class Result<out T> {
    data class Success<out T>(val value: T) : Result<T>()
    data class Failure(val exception: Exception) : Result<Nothing>()

    companion object {
        fun <T> success(value: T): Result<T> = Success(value)
        fun <T> failure(exception: Exception): Result<T> = Failure(exception)
    }

    fun isSuccess(): Boolean = this is Success
    fun isFailure(): Boolean = this is Failure
    fun getOrNull(): T? = when (this) { is Success -> value; is Failure -> null }
    fun getOrThrow(): T = when (this) { is Success -> value; is Failure -> throw exception }
    fun onSuccess(action: (T) -> Unit): Result<T> { if (this is Success) action(value); return this }
    fun onFailure(action: (Exception) -> Unit): Result<T> { if (this is Failure) action(exception); return this }
    fun <R> map(transform: (T) -> R): Result<R> = when (this) { is Success -> Success(transform(value)); is Failure -> this }
    fun <R> flatMap(transform: (T) -> Result<R>): Result<R> = when (this) { is Success -> transform(value); is Failure -> this }
}