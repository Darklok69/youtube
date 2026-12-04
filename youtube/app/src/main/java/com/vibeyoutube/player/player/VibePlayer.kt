package com.vibeyoutube.player.player

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.PopupWindow
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ComposedModifier
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.Timeline
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.trackselection.MappingTrackSelector
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.vibeyoutube.player.R
import com.vibeyoutube.player.data.model.VideoStream
import com.vibeyoutube.player.ui.components.GlassComponents.GlassButton
import com.vibeyoutube.player.ui.components.GlassComponents.GlassCard
import com.vibeyoutube.player.ui.components.GlassComponents.GlassCircularProgressIndicator
import com.vibeyoutube.player.ui.components.GlassComponents.GlassIconButton
import com.vibeyoutube.player.ui.components.GlassComponents.GlassSlider
import com.vibeyoutube.player.ui.components.GlassComponents.GlassSurface
import com.vibeyoutube.player.ui.components.GlassComponents.SliderColors
import com.vibeyoutube.player.ui.theme.VibeYouTubeTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@Composable
fun VibePlayer(
    modifier: Modifier = Modifier,
    videoId: String,
    videoTitle: String,
    streams: List<VideoStream>,
    audioStreams: List<VideoStream>,
    autoPlay: Boolean = true,
    onError: (String) -> Unit = {},
    onCompletion: () -> Unit = {},
    onQualityChange: (VideoStream) -> Unit = {},
    onSpeedChange: (Float) -> Unit = {}
) {
    val player = remember { createExoPlayer() }
    val currentStream = remember { mutableStateOf(streams.firstOrNull()) }
    val currentAudioStream = remember { mutableStateOf(audioStreams.firstOrNull()) }
    val playbackSpeed = remember { mutableStateOf(1f) }
    val isPlaying = remember { mutableStateOf(false) }
    val currentPosition = remember { mutableStateOf(0L) }
    val duration = remember { mutableStateOf(0L) }
    val bufferedPosition = remember { mutableStateOf(0L) }
    val showControls = remember { mutableStateOf(true) }
    val isFullscreen = remember { mutableStateOf(false) }
    val showQualitySelector = remember { mutableStateOf(false) }
    val showSpeedSelector = remember { mutableStateOf(false) }
    val error = remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    // Initialize player
    LaunchedEffect(videoId) {
        currentStream.value = streams.firstOrNull()
        currentAudioStream.value = audioStreams.firstOrNull()
        setupPlayer(player, currentStream.value, currentAudioStream.value, autoPlay)
    }

    // Player state observation
    LaunchedEffect(player) {
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isPlaying.value = (playbackState == Player.STATE_READY && player.playWhenReady)
            }

            override fun onPlayerError(error: PlaybackException) {
                this@LaunchedEffect.onError(error.message ?: "Playback error")
            }

            override fun onPositionDiscontinuity(reason: Int) {
                if (reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION) {
                    onCompletion()
                }
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                duration.value = player.duration
            }
        })

        val job = scope.launch(Dispatchers.Main) {
            while (true) {
                if (isPlaying.value) {
                    currentPosition.value = player.currentPosition
                    bufferedPosition.value = player.bufferedPosition
                }
                kotlinx.coroutines.delay(200)
            }
        }
        onDispose { job.cancel() }
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    // Tap to toggle controls
    val tapDetector = remember {
        androidx.compose.foundation.gestures.TapGestureDetector(
            onTap = { showControls.value = !showControls.value },
            onDoubleTap = { /* seek forward 10s */ }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures(onTap = { showControls.value = !showControls.value }) },
        contentAlignment = Alignment.Center
    ) {
        // Video Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    setPlayer(player)
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    useController = false
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                view.player = player
            }
        )

        // Loading indicator
        if (player.playbackState == Player.STATE_BUFFERING) {
            GlassCircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = VibeYouTubeTheme.colors.primary
            )
        }

        // Error overlay
        error.value?.let { err ->
            GlassSurface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                elevation = GlassElevation.Level3
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    Icon(
                        painterResource(id = R.drawable.ic_error_outline),
                        contentDescription = "Error",
                        tint = VibeYouTubeTheme.colors.error,
                        modifier = Modifier.size(48.dp)
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
                    Text("Playback Error", style = VibeYouTubeTheme.typography.titleLarge, color = VibeYouTubeTheme.colors.onSurface)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                    Text(err, style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurfaceVariant, textAlign = androidx.compose.ui.text.TextAlign.Center)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(24.dp))
                    GlassButton(onClick = {
                        error.value = null
                        setupPlayer(player, currentStream.value, currentAudioStream.value, true)
                    }) {
                        Text("Retry")
                    }
                }
            }
        }

        // Controls Overlay
        if (showControls.value) {
            VibePlayerControls(
                modifier = Modifier.fillMaxSize(),
                player = player,
                videoTitle = videoTitle,
                streams = streams,
                audioStreams = audioStreams,
                currentStream = currentStream,
                currentAudioStream = currentAudioStream,
                playbackSpeed = playbackSpeed,
                isPlaying = isPlaying,
                currentPosition = currentPosition,
                duration = duration,
                bufferedPosition = bufferedPosition,
                isFullscreen = isFullscreen,
                showQualitySelector = showQualitySelector,
                showSpeedSelector = showSpeedSelector,
                onQualityChange = onQualityChange,
                onSpeedChange = onSpeedChange,
                onToggleFullscreen = { isFullscreen.value = !isFullscreen.value },
                onClose = { /* handled by parent */ },
                onSeek = { position -> player.seekTo(position) }
            )
        }
    }
}

private fun createExoPlayer(): ExoPlayer {
    val trackSelector = DefaultTrackSelector.Builder()
        .setParameters(
            DefaultTrackSelector.Parameters.Builder()
                .setPreferredAudioLanguage("en")
                .setRendererDisabled(1, false) // Video renderer
                .build()
        )
        .build()

    val context = androidx.compose.ui.platform.LocalContext.current
    return ExoPlayer.Builder(context)
        .setTrackSelector(trackSelector)
        .build()
}

private fun setupPlayer(
    player: ExoPlayer,
    videoStream: VideoStream?,
    audioStream: VideoStream?,
    autoPlay: Boolean
) {
    videoStream?.let { video ->
        val mediaItem = MediaItem.fromUri(video.url)
            .buildUpon()
            .setMediaId(video.url)
            .build()

        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = autoPlay
    }
}

// ==================== PLAYER CONTROLS ====================

@Composable
fun VibePlayerControls(
    modifier: Modifier = Modifier,
    player: ExoPlayer,
    videoTitle: String,
    streams: List<VideoStream>,
    audioStreams: List<VideoStream>,
    currentStream: MutableState<VideoStream?>,
    currentAudioStream: MutableState<VideoStream?>,
    playbackSpeed: MutableState<Float>,
    isPlaying: MutableState<Boolean>,
    currentPosition: MutableState<Long>,
    duration: MutableState<Long>,
    bufferedPosition: MutableState<Long>,
    isFullscreen: MutableState<Boolean>,
    showQualitySelector: MutableState<Boolean>,
    showSpeedSelector: MutableState<Boolean>,
    onQualityChange: (VideoStream) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onToggleFullscreen: () -> Unit,
    onClose: () -> Unit,
    onSeek: (Long) -> Unit
) {
    val showControls = remember { mutableStateOf(true) }

    Box(modifier = modifier.fillMaxSize()) {
        // Background gradient for controls
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.3f),
                            Color.Black.copy(alpha = 0.7f),
                            Color.Black.copy(alpha = 0.9f)
                        )
                    )
                )
        )

        // Top bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Top
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(onClick = onClose) {
                    Icon(
                        painterResource(id = R.drawable.ic_close),
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }

                Text(
                    text = videoTitle,
                    style = VibeYouTubeTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                )

                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    GlassIconButton(onClick = { /* cast */ }) {
                        Icon(painterResource(id = R.drawable.ic_cast), contentDescription = "Cast", tint = Color.White)
                    }
                    GlassIconButton(onClick = onToggleFullscreen) {
                        Icon(
                            painterResource(id = if (isFullscreen.value) R.drawable.ic_fullscreen_exit else R.drawable.ic_fullscreen),
                            contentDescription = if (isFullscreen.value) "Exit fullscreen" else "Fullscreen",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Bottom controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom
        ) {
            // Progress bar
            VibeProgressBar(
                modifier = Modifier.fillMaxWidth(),
                currentPosition = currentPosition.value,
                bufferedPosition = bufferedPosition.value,
                duration = duration.value,
                onSeek = onSeek
            )

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(12.dp))

            // Main controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left controls
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)) {
                    GlassIconButton(
                        onClick = { player.seekTo(max(0, player.currentPosition - 10000)) }
                    ) {
                        Icon(painterResource(id = R.drawable.ic_replay_10), contentDescription = "Rewind 10s", tint = Color.White)
                    }

                    GlassIconButton(
                        onClick = { player.playWhenReady = !player.playWhenReady },
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            painterResource(id = if (isPlaying.value) R.drawable.ic_pause else R.drawable.ic_play_arrow),
                            contentDescription = if (isPlaying.value) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    GlassIconButton(
                        onClick = { player.seekTo(min(player.duration, player.currentPosition + 10000)) }
                    ) {
                        Icon(painterResource(id = R.drawable.ic_forward_10), contentDescription = "Forward 10s", tint = Color.White)
                    }
                }

                // Center - time
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatTime(currentPosition.value) + " / " + formatTime(duration.value),
                        style = VibeYouTubeTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                // Right controls
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)) {
                    // Speed
                    GlassIconButton(onClick = { showSpeedSelector.value = !showSpeedSelector.value }) {
                        Icon(painterResource(id = R.drawable.ic_speed), contentDescription = "Speed", tint = Color.White)
                    }

                    // Quality
                    GlassIconButton(onClick = { showQualitySelector.value = !showQualitySelector.value }) {
                        Icon(painterResource(id = R.drawable.ic_settings), contentDescription = "Quality", tint = Color.White)
                    }

                    // PiP
                    GlassIconButton(onClick = { /* PiP */ }) {
                        Icon(painterResource(id = R.drawable.ic_pip), contentDescription = "Picture in Picture", tint = Color.White)
                    }

                    // Volume
                    GlassIconButton(onClick = { player.volume = if (player.volume > 0) 0f else 1f }) {
                        Icon(
                            painterResource(id = if (player.volume > 0) R.drawable.ic_volume_up else R.drawable.ic_volume_off),
                            contentDescription = if (player.volume > 0) "Mute" else "Unmute",
                            tint = Color.White
                        )
                    }
                }
            }

            // Quality selector popup
            if (showQualitySelector.value) {
                QualitySelectorPopup(
                    streams = streams,
                    currentStream = currentStream,
                    onSelect = { stream ->
                        currentStream.value = stream
                        onQualityChange(stream)
                        showQualitySelector.value = false
                    },
                    onDismiss = { showQualitySelector.value = false }
                )
            }

            // Speed selector popup
            if (showSpeedSelector.value) {
                SpeedSelectorPopup(
                    currentSpeed = playbackSpeed,
                    onSelect = { speed ->
                        playbackSpeed.value = speed
                        player.playbackParameters = player.playbackParameters.withSpeed(speed)
                        onSpeedChange(speed)
                        showSpeedSelector.value = false
                    },
                    onDismiss = { showSpeedSelector.value = false }
                )
            }
        }
    }
}

@Composable
fun VibeProgressBar(
    modifier: Modifier = Modifier,
    currentPosition: Long,
    bufferedPosition: Long,
    duration: Long,
    onSeek: (Long) -> Unit
) {
    val progress = if (duration > 0) currentPosition.toFloat() / duration else 0f
    val bufferedProgress = if (duration > 0) bufferedPosition.toFloat() / duration else 0f

    Box(
        modifier = modifier
            .height(4.dp)
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .pointerInput(Unit) {
                androidx.compose.foundation.gestures.detectDragGestures(
                    onDragStart = { },
                    onDrag = { change, _ ->
                        change.consume()
                        val width = this@Box.measure { it.width }.toFloat()
                        val seekProgress = (change.position.x / width).coerceIn(0f, 1f)
                        onSeek((seekProgress * duration).toLong())
                    },
                    onDragEnd = { }
                )
            }
    ) {
        // Buffered track
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(bufferedProgress * modifier.measure { it.width }.toFloat())
                .background(Color.White.copy(alpha = 0.3f))
        )

        // Played track
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(progress * modifier.measure { it.width }.toFloat())
                .background(Color.White)
        )

        // Thumb
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(Color.White, androidx.compose.foundation.shape.CircleShape)
                .offset(x = (progress * modifier.measure { it.width }.toFloat() - 6.dp.toPx()).dp)
                .graphicsLayer {
                    scaleX = if (progress > 0 && progress < 1) 1f else 0f
                    scaleY = if (progress > 0 && progress < 1) 1f else 0f
                }
        )
    }
}

@Composable
fun QualitySelectorPopup(
    streams: List<VideoStream>,
    currentStream: MutableState<VideoStream?>,
    onSelect: (VideoStream) -> Unit,
    onDismiss: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, bottom = 8.dp)
            .height((streams.size * 48 + 16).dp.coerceAtMost(300.dp)),
        elevation = GlassElevation.Level3
    ) {
        Column {
            Text("Quality", style = VibeYouTubeTheme.typography.titleMedium, color = VibeYouTubeTheme.colors.onSurface, modifier = Modifier.padding(16.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                androidx.compose.foundation.lazy.items(streams) { stream ->
                    val isSelected = currentStream.value?.itag == stream.itag
                    GlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { onSelect(stream) },
                                onLongClick = null
                            ),
                        elevation = if (isSelected) GlassElevation.Level1 else GlassElevation.None,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stream.qualityLabel, style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurface)
                            if (isSelected) {
                                Icon(
                                    painterResource(id = R.drawable.ic_check),
                                    contentDescription = "Selected",
                                    tint = VibeYouTubeTheme.colors.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpeedSelectorPopup(
    currentSpeed: MutableState<Float>,
    onSelect: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val speeds = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f)

    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, bottom = 8.dp)
            .height((speeds.size * 48 + 16).dp.coerceAtMost(300.dp)),
        elevation = GlassElevation.Level3
    ) {
        Column {
            Text("Playback speed", style = VibeYouTubeTheme.typography.titleMedium, color = VibeYouTubeTheme.colors.onSurface, modifier = Modifier.padding(16.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                androidx.compose.foundation.lazy.items(speeds) { speed ->
                    val isSelected = currentSpeed.value == speed
                    GlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .combinedClickable(
                                onClick = { onSelect(speed) },
                                onLongClick = null
                            ),
                        elevation = if (isSelected) GlassElevation.Level1 else GlassElevation.None,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${speed}x", style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurface)
                            if (speed == 1f) {
                                Text("Normal", style = VibeYouTubeTheme.typography.bodySmall, color = VibeYouTubeTheme.colors.onSurfaceVariant)
                            }
                            if (isSelected) {
                                Icon(
                                    painterResource(id = R.drawable.ic_check),
                                    contentDescription = "Selected",
                                    tint = VibeYouTubeTheme.colors.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberCoroutineScope(): CoroutineScope = androidx.compose.runtime.rememberCoroutineScope()

fun formatTime(millis: Long): String {
    if (millis == Long.MAX_VALUE || millis < 0) return "--:--"
    val seconds = (millis / 1000).toInt()
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) String.format("%d:%02d:%02d", hours, minutes, secs) else String.format("%d:%02d", minutes, secs)
}

