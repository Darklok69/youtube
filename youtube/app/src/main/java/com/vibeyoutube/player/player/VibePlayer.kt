package com.vibeyoutube.player.player

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.source.MergingMediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DefaultDataSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.vibeyoutube.player.data.model.VideoStream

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
    val context = LocalContext.current
    val player = remember(context) { ExoPlayer.Builder(context).build() }
    var selectedVideo by remember(videoId, streams) { mutableStateOf(streams.firstOrNull()) }
    var selectedAudio by remember(videoId, audioStreams) { mutableStateOf(audioStreams.firstOrNull()) }
    var isPlaying by remember { mutableStateOf(false) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }

    val latestOnError by rememberUpdatedState(onError)
    val latestOnCompletion by rememberUpdatedState(onCompletion)

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(state: Int) {
                durationMs = player.duration.coerceAtLeast(0L)
                if (state == Player.STATE_ENDED) latestOnCompletion()
            }

            override fun onPlayerError(error: PlaybackException) {
                latestOnError(error.message ?: "Playback failed")
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(videoId, selectedVideo, selectedAudio, autoPlay) {
        val video = selectedVideo
        if (video == null) {
            player.stop()
            player.clearMediaItems()
            return@LaunchedEffect
        }

        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
        val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
        val mediaFactory = ProgressiveMediaSource.Factory(dataSourceFactory)
        val videoSource = mediaFactory.createMediaSource(
            MediaItem.fromUri(Uri.parse(video.url))
        )

        val source = if (video.isVideoOnly && selectedAudio != null) {
            val audioSource = mediaFactory.createMediaSource(
                MediaItem.fromUri(Uri.parse(selectedAudio!!.url))
            )
            MergingMediaSource(videoSource, audioSource)
        } else {
            videoSource
        }

        player.setMediaSource(source)
        player.prepare()
        player.playWhenReady = autoPlay
        positionMs = 0L
        durationMs = 0L
    }

    LaunchedEffect(player) {
        while (true) {
            positionMs = player.currentPosition.coerceAtLeast(0L)
            durationMs = player.duration.coerceAtLeast(0L)
            kotlinx.coroutines.delay(500)
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            factory = { viewContext ->
                PlayerView(viewContext).apply {
                    useController = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    this.player = player
                }
            },
            update = { it.player = player }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = videoTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Slider(
                value = if (durationMs > 0) positionMs.toFloat().coerceIn(0f, durationMs.toFloat()) else 0f,
                onValueChange = { value -> positionMs = value.toLong() },
                onValueChangeFinished = {
                    if (durationMs > 0) player.seekTo(positionMs.coerceIn(0L, durationMs))
                },
                valueRange = 0f..(durationMs.coerceAtLeast(1L).toFloat()),
                enabled = durationMs > 0
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = {
                    if (player.isPlaying) player.pause() else player.play()
                }) {
                    Text(if (isPlaying) "Pause" else "Play")
                }

                Button(
                    enabled = streams.size > 1,
                    onClick = {
                        val index = streams.indexOfFirst { it == selectedVideo }.coerceAtLeast(0)
                        selectedVideo = streams[(index + 1) % streams.size]
                        selectedVideo?.let(onQualityChange)
                    }
                ) {
                    Text(selectedVideo?.qualityLabel ?: "Quality")
                }

                Button(
                    enabled = audioStreams.isNotEmpty(),
                    onClick = {
                        if (audioStreams.isNotEmpty()) {
                            val index = audioStreams.indexOfFirst { it == selectedAudio }.coerceAtLeast(0)
                            selectedAudio = audioStreams[(index + 1) % audioStreams.size]
                        }
                    }
                ) {
                    Text("Audio")
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(onClick = {
                    playbackSpeed = when {
                        playbackSpeed < 1.5f -> 1.5f
                        playbackSpeed < 2f -> 2f
                        else -> 1f
                    }
                    player.setPlaybackSpeed(playbackSpeed)
                    onSpeedChange(playbackSpeed)
                }) {
                    Text("${playbackSpeed}x")
                }
            }
        }
    }
}
