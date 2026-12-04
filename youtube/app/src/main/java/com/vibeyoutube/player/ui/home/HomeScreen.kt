package com.vibeyoutube.player.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListScope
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
import androidx.compose.ui.text.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vibeyoutube.player.R
import com.vibeyoutube.player.data.model.UiVideo
import com.vibeyoutube.player.ui.components.GlassComponents.GlassCard
import com.vibeyoutube.player.ui.components.GlassComponents.GlassIconButton
import com.vibeyoutube.player.ui.components.GlassComponents.GlassShimmer
import com.vibeyoutube.player.ui.components.GlassComponents.GlassSurface
import com.vibeyoutube.player.ui.components.GlassComponents.GlassElevation
import com.vibeyoutube.player.ui.player.VibePlayer
import com.vibeyoutube.player.ui.theme.VibeYouTubeTheme
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onVideoClick: (UiVideo) -> Unit,
    onSearchClick: () -> Unit,
    onShortsClick: () -> Unit,
    onSubscriptionClick: () -> Unit,
    onLibraryClick: () -> Unit
) {
    val viewModel: HomeViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header
        item {
            HomeHeader(onSearchClick = onSearchClick)
        }

        // Quick actions
        item {
            QuickActionsRow(
                onShortsClick = onShortsClick,
                onSubscriptionClick = onSubscriptionClick,
                onLibraryClick = onLibraryClick
            )
        }

        // Trending
        item {
            VideoSection(
                title = "Trending",
                videos = uiState.trendingVideos,
                onVideoClick = onVideoClick,
                showMoreAction = { /* navigate to trending */ }
            )
        }

        // Shorts shelf
        item {
            ShortsShelf(
                title = "Shorts",
                videos = uiState.trendingVideos.filter { it.isShort }.take(10),
                onVideoClick = onVideoClick,
                onSeeAllClick = onShortsClick
            )
        }

        // Categories (placeholder for now)
        item {
            CategoryRow(
                title = "Music",
                iconRes = R.drawable.ic_music_note,
                onClick = { /* navigate to music */ }
            )
        }

        item {
            CategoryRow(
                title = "Gaming",
                iconRes = R.drawable.ic_videogame_asset,
                onClick = { /* navigate to gaming */ }
            )
        }

        item {
            CategoryRow(
                title = "Learning",
                iconRes = R.drawable.ic_school,
                onClick = { /* navigate to learning */ }
            )
        }

        // Live now
        item {
            VideoSection(
                title = "Live now",
                videos = uiState.trendingVideos.filter { it.isLive }.take(10),
                onVideoClick = onVideoClick,
                showMoreAction = { /* navigate to live */ }
            )
        }
    }
}

@Composable
fun HomeHeader(onSearchClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("VibeYouTube", style = VibeYouTubeTheme.typography.headlineMedium, color = VibeYouTubeTheme.colors.onSurface)
            Text("Liquid Glass Experience", style = VibeYouTubeTheme.typography.bodySmall, color = VibeYouTubeTheme.colors.onSurfaceVariant)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassIconButton(onClick = { /* notifications */ }) {
                Icon(painterResource(id = R.drawable.ic_notifications), contentDescription = "Notifications", tint = VibeYouTubeTheme.colors.onSurface)
            }
            GlassIconButton(onClick = { /* settings */ }) {
                Icon(painterResource(id = R.drawable.ic_settings), contentDescription = "Settings", tint = VibeYouTubeTheme.colors.onSurface)
            }
        }
    }
}

@Composable
fun QuickActionsRow(
    onShortsClick: () -> Unit,
    onSubscriptionClick: () -> Unit,
    onLibraryClick: () -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
    ) {
        items(listOf(
            QuickAction("Shorts", R.drawable.ic_short_video, onShortsClick, VibeYouTubeTheme.colors.tertiary),
            QuickAction("Subscriptions", R.drawable.ic_subscriptions, onSubscriptionClick, VibeYouTubeTheme.colors.secondary),
            QuickAction("Library", R.drawable.ic_library, onLibraryClick, VibeYouTubeTheme.colors.primary),
            QuickAction("History", R.drawable.ic_history, { /* history */ }, VibeYouTubeTheme.colors.onSurfaceVariant),
            QuickAction("Downloads", R.drawable.ic_download, { /* downloads */ }, VibeYouTubeTheme.colors.info),
        )) { action ->
            QuickActionCard(action = action)
        }
    }
}

data class QuickAction(
    val label: String,
    val iconRes: Int,
    val onClick: () -> Unit,
    val color: Color
)

@Composable
fun QuickActionCard(action: QuickAction) {
    GlassSurface(
        modifier = Modifier
            .width(100.dp)
            .height(100.dp)
            .combinedClickable(onClick = action.onClick, onLongClick = null),
        elevation = GlassElevation.Level1,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(id = action.iconRes),
                    contentDescription = action.label,
                    tint = action.color,
                    modifier = Modifier.size(24.dp)
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
            Text(
                text = action.label,
                style = VibeYouTubeTheme.typography.labelSmall,
                color = VibeYouTubeTheme.colors.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
fun VideoSection(
    title: String,
    videos: List<UiVideo>,
    onVideoClick: (UiVideo) -> Unit,
    showMoreAction: () -> Unit
) {
    if (videos.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = VibeYouTubeTheme.typography.titleLarge, color = VibeYouTubeTheme.colors.onSurface)
            GlassIconButton(onClick = showMoreAction) {
                Text("More", style = VibeYouTubeTheme.typography.labelMedium, color = VibeYouTubeTheme.colors.primary)
                Icon(painterResource(id = R.drawable.ic_chevron_right), contentDescription = "More", tint = VibeYouTubeTheme.colors.primary)
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
        ) {
            items(videos) { video ->
                VideoCard(video = video, onClick = { onVideoClick(video) })
            }
        }
    }
}

@Composable
fun VideoCard(
    video: UiVideo,
    onClick: () -> Unit
) {
    val aspectRatio = 16f / 9f
    val cardWidth = 280.dp

    GlassSurface(
        modifier = Modifier
            .width(cardWidth)
            .combinedClickable(onClick = onClick, onLongClick = null),
        elevation = GlassElevation.Level1,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
                    .clip(MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_video_placeholder),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Duration badge
                Box(
                    modifier = Modifier
                        .padding(8.dp)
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

                // Live badge
                if (video.isLive) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopStart),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassSurface(
                            modifier = Modifier.padding(4.dp, 8.dp),
                            elevation = GlassElevation.Level2,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Row(
                                modifier = Modifier.padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(VibeYouTubeTheme.colors.error, androidx.compose.foundation.shape.CircleShape)
                                )
                                Text(
                                    text = "LIVE",
                                    style = VibeYouTubeTheme.typography.labelSmall,
                                    color = VibeYouTubeTheme.colors.onSurface
                                )
                            }
                        }
                    }
                }

                // Short badge
                if (video.isShort && !video.isLive) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopStart),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassSurface(
                            modifier = Modifier.padding(4.dp, 8.dp),
                            elevation = GlassElevation.Level2,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                painterResource(id = R.drawable.ic_short_video),
                                contentDescription = "Short",
                                tint = VibeYouTubeTheme.colors.tertiary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            // Video info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.title,
                    style = VibeYouTubeTheme.typography.titleMedium,
                    color = VibeYouTubeTheme.colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = video.channelName,
                        style = VibeYouTubeTheme.typography.bodySmall,
                        color = VibeYouTubeTheme.colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${video.formatViewCount()} • ${video.formatPublishedTime()}",
                        style = VibeYouTubeTheme.typography.bodySmall,
                        color = VibeYouTubeTheme.colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ShortsShelf(
    title: String,
    videos: List<UiVideo>,
    onVideoClick: (UiVideo) -> Unit,
    onSeeAllClick: () -> Unit
) {
    if (videos.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(id = R.drawable.ic_short_video), contentDescription = "Shorts", tint = VibeYouTubeTheme.colors.tertiary, modifier = Modifier.size(24.dp))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = VibeYouTubeTheme.typography.titleLarge, color = VibeYouTubeTheme.colors.onSurface)
            }
            GlassIconButton(onClick = onSeeAllClick) {
                Text("See all", style = VibeYouTubeTheme.typography.labelMedium, color = VibeYouTubeTheme.colors.primary)
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
        ) {
            items(videos) { video ->
                ShortCard(video = video, onClick = { onVideoClick(video) })
            }
        }
    }
}

@Composable
fun ShortCard(
    video: UiVideo,
    onClick: () -> Unit
) {
    val cardWidth = 160.dp

    GlassSurface(
        modifier = Modifier
            .width(cardWidth)
            .combinedClickable(onClick = onClick, onLongClick = null),
        elevation = GlassElevation.Level1,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 16f)
                    .clip(MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_video_placeholder),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.title,
                    style = VibeYouTubeTheme.typography.titleSmall,
                    color = VibeYouTubeTheme.colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = video.channelName,
                    style = VibeYouTubeTheme.typography.bodySmall,
                    color = VibeYouTubeTheme.colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CategoryRow(
    title: String,
    iconRes: Int,
    onClick: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .combinedClickable(onClick = onClick, onLongClick = null),
        elevation = GlassElevation.Level1,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(id = iconRes), contentDescription = title, tint = VibeYouTubeTheme.colors.primary, modifier = Modifier.size(24.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
            Text(title, style = VibeYouTubeTheme.typography.titleMedium, color = VibeYouTubeTheme.colors.onSurface)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
            Icon(painterResource(id = R.drawable.ic_chevron_right), contentDescription = "Navigate", tint = VibeYouTubeTheme.colors.onSurfaceVariant)
        }
    }
}

@Composable
fun VideoSkeleton(modifier: Modifier = Modifier) {
    val cardWidth = 280.dp
    GlassSurface(
        modifier = modifier.width(cardWidth),
        elevation = GlassElevation.Level1,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassShimmer(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.medium)
            )
            GlassShimmer(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).height(20.dp))
            GlassShimmer(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).height(14.dp))
            GlassShimmer(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).height(14.dp))
        }
    }
}