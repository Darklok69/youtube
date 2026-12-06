package com.vibeyoutube.player

import android.app.Application
import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.room.Room
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.database.DatabaseProvider
import com.google.android.exoplayer2.database.ExoDatabaseProvider
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultDataSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.google.android.exoplayer2.upstream.cache.Cache
import com.google.android.exoplayer2.upstream.cache.CacheDataSource
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor
import com.google.android.exoplayer2.upstream.cache.SimpleCache
import com.vibeyoutube.player.data.db.AppDatabase
import com.vibeyoutube.player.data.repository.VideoRepository
import com.vibeyoutube.player.di.AppModule
import com.vibeyoutube.player.sponsorblock.SponsorBlockClient
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

@HiltAndroidApp
class VibeYouTubeApplication : Application() {

    companion object {
        private const val CACHE_SIZE = 200 * 1024 * 1024L // 200MB
        private const val DOWNLOAD_CACHE_SIZE = 500 * 1024 * 1024L // 500MB
        @JvmStatic
        lateinit var instance: VibeYouTubeApplication
            private set
    }

    private lateinit var videoCache: Cache
    private lateinit var downloadCache: Cache
    private lateinit var databaseProvider: DatabaseProvider

    override fun onCreate() {
        super.onCreate()
        instance = this
        initializeDatabaseProvider()
        initializeCaches()
        // Pre-warm ExoPlayer
        ExoPlayer.Builder(this).build().release()
    }

    private fun initializeCaches() {
        val cacheDir = cacheDir
        val videoCacheDir = cacheDir.resolve("video_cache")
        val downloadCacheDir = cacheDir.resolve("download_cache")

        videoCache = SimpleCache(
            videoCacheDir,
            LeastRecentlyUsedCacheEvictor(CACHE_SIZE),
            databaseProvider
        )

        downloadCache = SimpleCache(
            downloadCacheDir,
            LeastRecentlyUsedCacheEvictor(DOWNLOAD_CACHE_SIZE),
            databaseProvider
        )
    }

    private fun initializeDatabaseProvider() {
        databaseProvider = ExoDatabaseProvider(this)
    }

    fun getVideoCache(): Cache = videoCache
    fun getDownloadCache(): Cache = downloadCache
    fun getDatabaseProvider(): DatabaseProvider = databaseProvider

    // Helper to create cached data source
    fun createCachedDataSource(
        defaultDataSource: DataSource.Factory,
        cache: Cache = videoCache
    ): DataSource.Factory {
        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(defaultDataSource)
            .setCacheReadDataSinkFactory(null)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR or CacheDataSource.FLAG_BLOCK_ON_CACHE)
    }

    // Helper for default HTTP data source with optimized settings for Redmi Note 11
    fun createDefaultHttpDataSource(): DefaultHttpDataSource.Factory {
        return DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(10000)
            .setReadTimeoutMs(20000)
            .setRequestProperties(mapOf(
                "User-Agent" to "com.vibeyoutube.player/1.0 (Linux; Android 12)"
            ))
            .setAllowCrossProtocolRedirects(true)
    }

    fun createDefaultDataSource(): DefaultDataSource.Factory {
        return DefaultDataSource.Factory(this)
            .setHttpDataSourceFactory(createDefaultHttpDataSource())
    }
}

// Hilt Entry Point for manual injection where needed
@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppEntryPoint {
    fun videoRepository(): VideoRepository
    fun appDatabase(): AppDatabase
    fun sponsorBlockClient(): SponsorBlockClient
}

fun Application.appEntryPoint(): AppEntryPoint =
    EntryPointAccessors.fromApplication(this, AppEntryPoint::class.java)