package com.vibeyoutube.player.di

import android.content.Context
import androidx.room.Room
import com.google.android.exoplayer2.database.ExoDatabaseProvider
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.vibeyoutube.player.VibeYouTubeApplication
import com.vibeyoutube.player.data.api.InnerTubeClient
import com.vibeyoutube.player.data.db.AppDatabase
import com.vibeyoutube.player.data.repository.VideoRepository
import com.vibeyoutube.player.download.DownloadManager
import com.vibeyoutube.player.player.VibeMediaController
import com.vibeyoutube.player.sponsorblock.SponsorBlockClient
import com.vibeyoutube.player.ui.settings.SettingsViewModel
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ApplicationComponent
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.android.scopes.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Named

@Module
@InstallIn(ApplicationComponent::class)
object AppModule {

    @Provides
    @Singleton
    @Named("IoDispatcher")
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    @Named("MainDispatcher")
    fun provideMainDispatcher(): CoroutineDispatcher = Dispatchers.Main

    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(logging)
            .addNetworkInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept-Encoding", "gzip, deflate")
                    .build()
                chain.proceed(request)
            }
            .cache(null) // We handle caching ourselves via ExoPlayer
            .build()
    }

    @Provides
    @Singleton
    fun provideGson(): com.google.gson.Gson = com.google.gson.GsonBuilder()
        .setLenient()
        .serializeNulls()
        .create()

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "vibeyoutube.db"
    ).apply {
        fallbackToDestructiveMigration()
    }.build()

    @Provides
    @Singleton
    fun provideExoDatabaseProvider(@ApplicationContext context: Context): ExoDatabaseProvider =
        ExoDatabaseProvider(context)

    @Provides
    @Singleton
    fun provideDefaultHttpDataSourceFactory(@ApplicationContext context: Context): DefaultHttpDataSource.Factory {
        val app = context.applicationContext as VibeYouTubeApplication
        return app.createDefaultHttpDataSource()
    }
}

@Module
@InstallIn(ActivityRetainedComponent::class)
abstract class RetainedModule {

    @Binds
    @ActivityRetainedScoped
    abstract fun bindVideoRepository(impl: VideoRepository): VideoRepository

    @Binds
    @ActivityRetainedScoped
    abstract fun bindInnerTubeClient(impl: InnerTubeClient): InnerTubeClient

    @Binds
    @ActivityRetainedScoped
    abstract fun bindSponsorBlockClient(impl: SponsorBlockClient): SponsorBlockClient

    @Binds
    @ActivityRetainedScoped
    abstract fun bindDownloadManager(impl: DownloadManager): DownloadManager

    @Binds
    @ActivityRetainedScoped
    abstract fun bindMediaController(impl: VibeMediaController): VibeMediaController

    @Binds
    @ActivityRetainedScoped
    abstract fun bindSettingsViewModel(impl: SettingsViewModel): SettingsViewModel
}

// Qualifier annotations
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainDispatcher