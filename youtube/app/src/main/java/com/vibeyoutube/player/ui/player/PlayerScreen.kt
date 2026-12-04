package com.vibeyoutube.player.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vibeyoutube.player.R
import com.vibeyoutube.player.data.model.UiVideo
import com.vibeyoutube.player.player.VibePlayer
import com.vibeyoutube.player.ui.components.GlassComponents.GlassIconButton
import com.vibeyoutube.player.ui.components.GlassComponents.GlassSurface
import com.vibeyoutube.player.ui.components.GlassComponents.GlassElevation
import com.vibeyoutube.player.ui.theme.VibeYouTubeTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    modifier: Modifier = Modifier,
    video: UiVideo,
    onBackClick: () -> Unit
) {
    val viewModel: PlayerViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Load video on first composition
    androidx.compose.runtime.LaunchedEffect(video.id) {
        viewModel.loadVideo(video.id)
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            LoadingPlayerView(title = video.title)
        } else if (uiState.error != null) {
            ErrorPlayerView(
                title = video.title,
                error = uiState.error!!,
                onRetry = { viewModel.loadVideo(video.id) },
                onBack = onBackClick
            )
        } else {
            uiState.videoDetails?.let { details ->
                VibePlayer(
                    modifier = Modifier.fillMaxSize(),
                    videoId = video.id,
                    videoTitle = details.video.title,
                    streams = uiState.availableStreams,
                    audioStreams = uiState.availableAudioStreams,
                    autoPlay = true,
                    onError = { error ->
                        // Error handled by VibePlayer internally
                    },
                    onCompletion = { /* navigate to next video */ },
                    onQualityChange = { stream -> viewModel.updateQuality(stream) },
                    onSpeedChange = { speed -> viewModel.updateSpeed(speed) }
                )
            }
        }

        // Top bar overlay (handled by VibePlayer internally)
        // Bottom controls (handled by VibePlayer internally)
    }
}

@Composable
fun LoadingPlayerView(title: String) {
    GlassSurface(
        modifier = Modifier.fillMaxSize(),
        elevation = GlassElevation.None
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            com.vibeyoutube.player.ui.components.GlassComponents.GlassCircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = VibeYouTubeTheme.colors.primary
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Loading video…", style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurfaceVariant)
        }
    }
}

@Composable
fun ErrorPlayerView(
    title: String,
    error: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    GlassSurface(
        modifier = Modifier.fillMaxSize(),
        elevation = GlassElevation.None
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GlassIconButton(onClick = onBack) {
                Icon(painterResource(id = R.drawable.ic_arrow_back), contentDescription = "Back", tint = VibeYouTubeTheme.colors.onSurface)
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(32.dp))

            Icon(
                painterResource(id = R.drawable.ic_error_outline),
                contentDescription = "Error",
                tint = VibeYouTubeTheme.colors.error,
                modifier = Modifier.size(64.dp)
            )

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))

            Text("Playback Error", style = VibeYouTubeTheme.typography.headlineSmall, color = VibeYouTubeTheme.colors.onSurface)

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))

            Text(
                error,
                style = VibeYouTubeTheme.typography.bodyMedium,
                color = VibeYouTubeTheme.colors.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(24.dp))

            com.vibeyoutube.player.ui.components.GlassComponents.GlassButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

// Next up video card (for autoplay)
@Composable
fun NextUpCard(
    video: UiVideo,
    onClick: () -> Unit,
    onDismiss: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = GlassElevation.Level2
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_video_placeholder),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    GlassSurface(
                        modifier = Modifier.padding(4.dp, 8.dp),
                        elevation = GlassElevation.Level2,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = video.formatDuration(),
                            style = VibeYouTubeTheme.typography.labelSmall,
                            color = VibeYouTubeTheme.colors.onSurface
                        )
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row {
                    Text("Up next", style = VibeYouTubeTheme.typography.labelSmall, color = VibeYouTubeTheme.colors.primary)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                    com.vibeyoutube.player.ui.components.GlassComponents.GlassCircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        progress = 0f, // Will animate
                        strokeWidth = 2.dp,
                        size = 12.dp
                    )
                }

                Text(
                    text = video.title,
                    style = VibeYouTubeTheme.typography.titleMedium,
                    color = VibeYouTubeTheme.colors.onSurface,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )

                Text(
                    text = video.channelName,
                    style = VibeYouTubeTheme.typography.bodySmall,
                    color = VibeYouTubeTheme.colors.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    com.vibeyoutube.player.ui.components.GlassComponents.GlassButton(onClick = onClick) {
                        Text("Play now")
                    }
                    com.vibeyoutube.player.ui.components.GlassComponents.GlassButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}