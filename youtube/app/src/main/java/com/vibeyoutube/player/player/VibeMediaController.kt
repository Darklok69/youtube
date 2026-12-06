package com.vibeyoutube.player.player

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.media3.exoplayer.ExoPlayer as Media3ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Starts the platform media-session service when background playback is requested.
 * The on-screen player itself is implemented with ExoPlayer 2 in VibePlayer.
 */
@Singleton
class VibeMediaController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun startBackgroundPlaybackService() {
        ContextCompat.startForegroundService(
            context,
            Intent(context, MediaPlaybackService::class.java)
        )
    }
}

/** Media3 service retained for Android media-session integration. */
class MediaPlaybackService : MediaSessionService() {
    private var player: Media3ExoPlayer? = null
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val mediaPlayer = Media3ExoPlayer.Builder(this).build()
        player = mediaPlayer
        mediaSession = MediaSession.Builder(this, mediaPlayer).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onDestroy() {
        mediaSession?.release()
        mediaSession = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
