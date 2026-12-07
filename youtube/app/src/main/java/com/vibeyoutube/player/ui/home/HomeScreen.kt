@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package com.vibeyoutube.player.ui.home

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.ui.layout.ContentScale

import com.vibeyoutube.player.ui.theme.Typography
import androidx.compose.material3.MaterialTheme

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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vibeyoutube.player.R
import com.vibeyoutube.player.data.model.UiVideo
import com.vibeyoutube.player.ui.components.GlassCard
import com.vibeyoutube.player.ui.components.GlassIconButton
import com.vibeyoutube.player.ui.components.GlassShimmer
import com.vibeyoutube.player.ui.components.GlassSurface
import com.vibeyoutube.player.ui.components.GlassElevation
import com.vibeyoutube.player.player.VibePlayer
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
    onLibraryClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    val viewModel: HomeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header
        item {
            HomeHeader(onSearchClick = onSearchClick, onSettingsClick = onSettingsClick)
        }

        // Quick actions
        item {
            QuickActionsRow(
                onShortsClick = onShortsClick,
                onLibraryClick = onLibraryClick,
                onCategoryClick = onCategoryClick
            )
        }

        // Trending
        item {
            VideoSection(
                title = "Trending",
                videos = uiState.trendingVideos,
                onVideoClick = onVideoClick,
                showMoreAction = { onCategoryClick("trending videos") }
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
                onClick = { onCategoryClick("music videos") }
            )
        }

        item {
            CategoryRow(
                title = "Gaming",
                iconRes = R.drawable.ic_videogame_asset,
                onClick = { onCategoryClick("gaming videos") }
            )
        }

        item {
            CategoryRow(
                title = "Learning",
                iconRes = R.drawable.ic_school,
                onClick = { onCategoryClick("learning videos") }
            )
        }

        // Live now
        item {
            VideoSection(
                title = "Live now",
                videos = uiState.trendingVideos.filter { it.isLive }.take(10),
                onVideoClick = onVideoClick,
                showMoreAction = { onCategoryClick("live videos") }
            )
        }
    }
}

@Composable
fun HomeHeader(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("VibeYouTube", style = Typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            Text("Your videos, in a calmer space", style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassIconButton(onClick = onSearchClick, elevation = GlassElevation.Level2) {
                Icon(painterResource(id = R.drawable.ic_search), contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurface)
            }
            GlassIconButton(onClick = onSettingsClick, elevation = GlassElevation.Level2) {
                Icon(painterResource(id = R.drawable.ic_settings), contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun QuickActionsRow(
    onShortsClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onCategoryClick: (String) -> Unit
) {
    val actions = listOf(
        QuickAction("Shorts", R.drawable.ic_short_video, onShortsClick, MaterialTheme.colorScheme.tertiary),
        QuickAction("Music", R.drawable.ic_music_note, { onCategoryClick("music videos") }, MaterialTheme.colorScheme.secondary),
        QuickAction("Gaming", R.drawable.ic_videogame_asset, { onCategoryClick("gaming videos") }, MaterialTheme.colorScheme.primary),
        QuickAction("Learning", R.drawable.ic_school, { onCategoryClick("learning videos") }, MaterialTheme.colorScheme.onSurfaceVariant),
        QuickAction("Library", R.drawable.ic_library, onLibraryClick, MaterialTheme.colorScheme.primary)
    )
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
    ) {
        items(actions) { action ->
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
                style = Typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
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
            Text(title, style = Typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            GlassIconButton(onClick = showMoreAction) {
                Text("More", style = Typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Icon(painterResource(id = R.drawable.ic_chevron_right), contentDescription = "More", tint = MaterialTheme.colorScheme.primary)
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
                coil.compose.AsyncImage(
                    model = video.thumbnailUrl,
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
                            style = Typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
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
                                        .background(MaterialTheme.colorScheme.error, androidx.compose.foundation.shape.CircleShape)
                                )
                                Text(
                                    text = "LIVE",
                                    style = Typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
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
                                tint = MaterialTheme.colorScheme.tertiary,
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
                    .padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.title,
                    style = Typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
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
                        style = Typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${video.formatViewCount()} • ${video.formatPublishedTime()}",
                        style = Typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                Icon(painterResource(id = R.drawable.ic_short_video), contentDescription = "Shorts", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(24.dp))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = Typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            }
            GlassIconButton(onClick = onSeeAllClick) {
                Text("See all", style = Typography.labelMedium, color = MaterialTheme.colorScheme.primary)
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
                    .padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.title,
                    style = Typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = video.channelName,
                    style = Typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            Icon(painterResource(id = iconRes), contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
            Text(title, style = Typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
            Icon(painterResource(id = R.drawable.ic_chevron_right), contentDescription = "Navigate", tint = MaterialTheme.colorScheme.onSurfaceVariant)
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