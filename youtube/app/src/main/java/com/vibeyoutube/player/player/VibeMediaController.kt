package com.vibeyoutube.player.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata as Media3Metadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.MediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.upstream.DefaultHttpDataSource
import androidx.media3.session.MediaController as Media3Controller
import androidx.media3.session.MediaSession as Media3Session
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionCommandGroup
import com.google.android.exoplayer2.C
import com.vibeyoutube.player.VibeYouTubeApplication
import com.vibeyoutube.player.data.model.VideoStream
import com.vibeyoutube.player.ui.player.PlayerViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@UnstableApi
@Singleton
class VibeMediaController @Inject constructor(
    private val application: VibeYouTubeApplication
) : LifecycleObserver {

    private var mediaSession: Media3Session? = null
    private var mediaController: Media3Controller? = null
    private var exoPlayer: ExoPlayer? = null
    private var currentVideoId: String? = null
    private var currentTitle: String? = null
    private var currentThumbnail: String? = null
    private var currentChannel: String? = null
    private var playbackJob: Job? = null

    private val notificationId = 1001
    private val channelId = "vibeyoutube_playback"
    private var notificationManager: NotificationManager? = null

    init {
        initializeMediaSession()
        createNotificationChannel()
    }

    private fun initializeMediaSession() {
        exoPlayer = ExoPlayer.Builder(application).build()

        mediaSession = Media3Session.Builder(application, exoPlayer!!)
            .setSessionCommandGroup(
                SessionCommandGroup.DEFAULT
                    .buildUpon()
                    .addCommand(SessionCommand.COMMAND_CODE_SESSION_COMMAND_CUSTOM_LAYOUT)
                    .build()
            )
            .build()

        mediaController = Media3Controller(application, mediaSession!!.sessionToken)
    }

    private fun createNotificationChannel() {
        notificationManager = application.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "VibeYouTube Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Media playback controls"
                sound = null
                enableVibration(false)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    fun play(videoId: String, title: String, thumbnailUrl: String, channelName: String, videoStream: VideoStream, audioStream: VideoStream?) {
        currentVideoId = videoId
        currentTitle = title
        currentThumbnail = thumbnailUrl
        currentChannel = channelName

        val mediaItem = createMediaItem(videoStream, audioStream)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.prepare()
        exoPlayer?.playWhenReady = true

        updateNotification()
        startForegroundService()
    }

    private fun createMediaItem(videoStream: VideoStream, audioStream: VideoStream?): MediaItem {
        val mediaItem = MediaItem.fromUri(videoStream.url)
            .buildUpon()
            .setMediaId(currentVideoId!!)
            .setMediaMetadata(
                Media3Metadata.Builder()
                    .setTitle(currentTitle!!)
                    .setArtist(currentChannel!!)
                    .setArtworkUri(Uri.parse(currentThumbnail!!))
                    .build()
            )
            .build()

        // TODO: Handle separate audio stream if needed
        return mediaItem
    }

    fun pause() {
        exoPlayer?.pause()
        updateNotification()
    }

    fun resume() {
        exoPlayer?.playWhenReady = true
        updateNotification()
    }

    fun seekTo(position: Long) {
        exoPlayer?.seekTo(position)
    }

    fun setPlaybackSpeed(speed: Float) {
        exoPlayer?.playbackParameters = exoPlayer?.playbackParameters?.withSpeed(speed)
    }

    fun getCurrentPosition(): Long = exoPlayer?.currentPosition ?: 0
    fun getDuration(): Long = exoPlayer?.duration ?: 0
    fun isPlaying(): Boolean = exoPlayer?.playWhenReady == true && exoPlayer?.playbackState == C.STATE_READY

    fun getExoPlayer(): ExoPlayer? = exoPlayer

    private fun updateNotification() {
        val isPlaying = isPlaying()
        val position = getCurrentPosition()
        val duration = getDuration()

        val notification = buildNotification(isPlaying, position, duration)
        notificationManager?.notify(notificationId, notification)
    }

    private fun buildNotification(isPlaying: Boolean, position: Long, duration: Long): Notification {
        val playPauseIcon = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow
        val playPauseAction = if (isPlaying) "pause" else "play"

        val pendingIntent = PendingIntent.getActivity(
            application,
            0,
            Intent(application, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val playPausePendingIntent = PendingIntent.getBroadcast(
            application,
            1,
            Intent("com.vibeyoutube.player.ACTION_PLAY_PAUSE"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val nextPendingIntent = PendingIntent.getBroadcast(
            application,
            2,
            Intent("com.vibeyoutube.player.ACTION_NEXT"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val closePendingIntent = PendingIntent.getBroadcast(
            application,
            3,
            Intent("com.vibeyoutube.player.ACTION_CLOSE"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(application, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(currentTitle ?: "VibeYouTube")
            .setContentText(currentChannel ?: "")
            .setLargeIcon(loadThumbnail())
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(isPlaying)
            .setShowWhen(false)
            .setProgress(duration.toInt(), position.toInt(), duration <= 0)
            .addAction(R.drawable.ic_replay_10, "Replay 10s", getReplayPendingIntent())
            .addAction(playPauseIcon, if (isPlaying) "Pause" else "Play", playPausePendingIntent)
            .addAction(R.drawable.ic_forward_10, "Forward 10s", getForwardPendingIntent())
            .addAction(R.drawable.ic_close, "Close", closePendingIntent)
            .setStyle(
                androidx.media3.session.MediaStyleNotificationHelper.MediaStyle(
                    mediaSession!!.sessionToken
                )
                    .setShowActionsInCompactView(0, 1, 2)
                    .setShowCancelButton(true)
                    .setCancelButtonIntent(closePendingIntent)
            )
            .setMediaSession(mediaSession!!.sessionToken)
            .build()
    }

    private fun loadThumbnail(): Bitmap? {
        currentThumbnail?.let { url ->
            try {
                // In real implementation, load bitmap from URL using Coil or Glide
                return BitmapFactory.decodeResource(application.resources, R.drawable.ic_launcher)
            } catch (e: Exception) {
                return null
            }
        }
        return BitmapFactory.decodeResource(application.resources, R.drawable.ic_launcher)
    }

    private fun getReplayPendingIntent(): PendingIntent {
        return PendingIntent.getBroadcast(
            application,
            4,
            Intent("com.vibeyoutube.player.ACTION_REPLAY"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun getForwardPendingIntent(): PendingIntent {
        return PendingIntent.getBroadcast(
            application,
            5,
            Intent("com.vibeyoutube.player.ACTION_FORWARD"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun startForegroundService() {
        val intent = Intent(application, MediaPlaybackService::class.java)
        application.startForegroundService(intent)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun onDestroy() {
        playbackJob?.cancel()
        exoPlayer?.release()
        exoPlayer = null
        mediaSession?.release()
        mediaSession = null
        notificationManager?.cancel(notificationId)
    }
}

// MediaPlaybackService for background playback
class MediaPlaybackService : MediaSessionService() {

    private var mediaSession: Media3Session? = null
    private var exoPlayer: ExoPlayer? = null

    override fun onCreate() {
        super.onCreate()
        exoPlayer = ExoPlayer.Builder(this).build()
        mediaSession = Media3Session.Builder(this, exoPlayer!!).build()
        setSessionToken(mediaSession!!.sessionToken)
    }

    override fun onGetSession(controllerInfo: MediaController.ControllerInfo): Media3Session? {
        return mediaSession
    }

    override fun onDestroy() {
        mediaSession?.release()
        exoPlayer?.release()
        super.onDestroy()
    }
}