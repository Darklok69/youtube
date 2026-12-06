package com.vibeyoutube.player.download

import com.vibeyoutube.player.di.IoDispatcher

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.google.android.exoplayer2.upstream.cache.Cache
import com.google.android.exoplayer2.upstream.cache.CacheDataSink
import com.google.android.exoplayer2.upstream.cache.CacheDataSource
import com.google.android.exoplayer2.upstream.cache.SimpleCache
import com.vibeyoutube.player.data.model.VideoStream
import com.vibeyoutube.player.VibeYouTubeApplication
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadManager @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val application: VibeYouTubeApplication
) {

    companion object {
        private const val DOWNLOAD_DIR = "VibeYouTube/Downloads"
    }

    suspend fun startDownload(
        videoId: String,
        title: String,
        videoStream: VideoStream,
        audioStream: VideoStream?,
        onProgress: (Long, Long) -> Unit // downloaded, total
    ): Result<File> = withContext(ioDispatcher) {
        try {
            val downloadDir = getDownloadDirectory()
            val sanitizedTitle = sanitizeFileName(title)
            val videoFile = File(downloadDir, "${sanitizedTitle}_${videoStream.height}p_${videoStream.itag}.${videoStream.container}")
            val audioFile = audioStream?.let { stream ->
                File(downloadDir, "${sanitizedTitle}_audio_${stream.itag}.${stream.container}")
            }

            // Download video stream
            val videoResult = downloadStream(videoStream.url, videoFile, onProgress)
            if (videoResult.isFailure()) return@withContext videoResult

            // Download audio stream if available
            var finalVideoFile = videoFile
            if (audioStream != null) {
                val audioResult = downloadStream(audioStream.url, audioFile!!, { _, _ -> })
                if (audioResult.isSuccess()) {
                    // Merge video and audio (would need ffmpeg - simplified for now)
                    // For now, just use video with audio if it has audio
                    if (!videoStream.isVideoOnly) {
                        finalVideoFile = videoFile
                    }
                }
            }

            Result.success(finalVideoFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun downloadStream(
        url: String,
        outputFile: File,
        onProgress: (Long, Long) -> Unit
    ): Result<File> = withContext(ioDispatcher) {
        var dataSource: DataSource? = null
        try {
            val dataSourceFactory = createDownloadDataSource()
            val source = dataSourceFactory.createDataSource()
            dataSource = source
            val request = com.google.android.exoplayer2.upstream.DataSpec(Uri.parse(url))
            val openedLength = source.open(request)
            val totalBytes = if (openedLength == com.google.android.exoplayer2.C.LENGTH_UNSET.toLong()) -1L else openedLength

            FileOutputStream(outputFile).use { output ->
                val buffer = ByteArray(8192)
                var downloaded = 0L
                while (true) {
                    val read = source.read(buffer, 0, buffer.size)
                    if (read == -1) break
                    output.write(buffer, 0, read)
                    downloaded += read
                    onProgress(downloaded, totalBytes)
                }
                output.flush()
            }
            Result.success(outputFile)
        } catch (e: Exception) {
            outputFile.delete()
            Result.failure(e)
        } finally {
            try { dataSource?.close() } catch (_: Exception) { }
        }
    }

    private fun createDownloadDataSource(): CacheDataSource.Factory {
        val cache = application.getDownloadCache()
        val upstreamFactory = application.createDefaultHttpDataSource()

        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR or CacheDataSource.FLAG_BLOCK_ON_CACHE)
    }

    private fun getDownloadDirectory(): File {
        val externalDir = application.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val downloadDir = File(externalDir, DOWNLOAD_DIR)
        if (!downloadDir.exists()) {
            downloadDir.mkdirs()
        }
        return downloadDir
    }

    private fun sanitizeFileName(name: String): String {
        return name
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .replace(Regex("\\s+"), "_")
            .take(100)
    }

    suspend fun cancelDownload(videoId: String) = withContext(ioDispatcher) {
        // Implementation for cancelling
    }

    suspend fun deleteDownload(file: File) = withContext(ioDispatcher) {
        file.delete()
    }
}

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
}