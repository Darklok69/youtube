package com.vibeyoutube.player.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
import com.vibeyoutube.player.ui.components.GlassComponents.GlassTextField
import com.vibeyoutube.player.ui.components.GlassComponents.GlassElevation
import com.vibeyoutube.player.ui.home.VideoCard
import com.vibeyoutube.player.ui.theme.VibeYouTubeTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    onVideoClick: (UiVideo) -> Unit,
    onBackClick: () -> Unit
) {
    val viewModel: SearchViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchText = remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    val recentSearches by remember { mutableStateOf(viewModel.uiState.value.recentSearches) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Search bar
        item {
            SearchBar(
                searchText = searchText,
                focusRequester = focusRequester,
                onSearchClick = { query ->
                    viewModel.search(query)
                    viewModel.addToHistory(query)
                },
                onClearClick = { viewModel.clearSearch() },
                onBackClick = onBackClick
            )
        }

        // Search results
        if (uiState.showResults) {
            item {
                if (uiState.isLoading) {
                    SearchResultsSkeleton()
                } else if (uiState.videos.isEmpty() && searchText.value.isNotBlank()) {
                    EmptySearchState(query = searchText.value)
                } else {
                    SearchResultsList(
                        videos = uiState.videos,
                        onVideoClick = onVideoClick
                    )
                }
            }
        } else {
            // Search suggestions / history
            item {
                if (recentSearches.isNotEmpty()) {
                    RecentSearchesSection(
                        searches = recentSearches,
                        onSearchClick = { query ->
                            searchText.value = query
                            viewModel.search(query)
                        },
                        onClearClick = { viewModel.clearSearch() }
                    )
                }

                item {
                    TrendingSearchesSection(
                        searches = uiState.trendingSearches,
                        onSearchClick = { query ->
                            searchText.value = query
                            viewModel.search(query)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    searchText: MutableState<String>,
    focusRequester: FocusRequester,
    onSearchClick: (String) -> Unit,
    onClearClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassIconButton(onClick = onBackClick) {
            Icon(painterResource(id = R.drawable.ic_arrow_back), contentDescription = "Back", tint = VibeYouTubeTheme.colors.onSurface)
        }

        GlassTextField(
            value = searchText.value,
            onValueChange = { searchText.value = it },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onKeyEvent { event ->
                    if (event.key == Key.Enter && event.type == androidx.compose.ui.input.key.KeyEventType.KeyDown) {
                        onSearchClick(searchText.value.trim())
                        true
                    } else false
                },
            placeholder = "Search videos, channels, playlists…",
            leadingIcon = {
                Icon(painterResource(id = R.drawable.ic_search), contentDescription = "Search", tint = VibeYouTubeTheme.colors.onSurfaceVariant)
            },
            trailingIcon = {
                if (searchText.value.isNotBlank()) {
                    GlassIconButton(onClick = { searchText.value = "" }) {
                        Icon(painterResource(id = R.drawable.ic_close), contentDescription = "Clear", tint = VibeYouTubeTheme.colors.onSurfaceVariant)
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search
            ),
            keyboardActions = androidx.compose.ui.text.input.KeyboardActions(
                onSearch = { onSearchClick(searchText.value.trim()) }
            )
        )
    }
}

@Composable
fun SearchResultsList(
    videos: List<UiVideo>,
    onVideoClick: (UiVideo) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "${videos.size} results",
            style = VibeYouTubeTheme.typography.bodyMedium,
            color = VibeYouTubeTheme.colors.onSurfaceVariant
        )

        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(videos) { video ->
                SearchResultCard(video = video, onClick = { onVideoClick(video) })
            }
        }
    }
}

@Composable
fun SearchResultCard(
    video: UiVideo,
    onClick: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = null)
            .padding(12.dp),
        elevation = GlassElevation.Level1,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .width(160.dp)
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

                // Duration
                Box(
                    modifier = Modifier
                        .padding(6.dp)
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

            // Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.title,
                    style = VibeYouTubeTheme.typography.titleMedium,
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

                Text(
                    text = "${video.formatViewCount()} • ${video.formatPublishedTime()}",
                    style = VibeYouTubeTheme.typography.bodySmall,
                    color = VibeYouTubeTheme.colors.onSurfaceVariant
                )

                // Tags
                if (video.category.isNotBlank()) {
                    GlassSurface(
                        modifier = Modifier
                            .padding(4.dp, 8.dp)
                            .height(24.dp),
                        elevation = GlassElevation.None,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = video.category,
                            style = VibeYouTubeTheme.typography.labelSmall,
                            color = VibeYouTubeTheme.colors.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecentSearchesSection(
    searches: List<String>,
    onSearchClick: (String) -> Unit,
    onClearClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Recent searches", style = VibeYouTubeTheme.typography.titleMedium, color = VibeYouTubeTheme.colors.onSurface)
            GlassIconButton(onClick = onClearClick) {
                Text("Clear all", style = VibeYouTubeTheme.typography.labelMedium, color = VibeYouTubeTheme.colors.primary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(searches) { query ->
                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .combinedClickable(onClick = { onSearchClick(query) }, onLongClick = null),
                    elevation = GlassElevation.Level1,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(id = R.drawable.ic_history), contentDescription = "History", tint = VibeYouTubeTheme.colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                            Text(query, style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurface)
                        }
                        Icon(painterResource(id = R.drawable.ic_close), contentDescription = "Remove", tint = VibeYouTubeTheme.colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun TrendingSearchesSection(
    searches: List<String>,
    onSearchClick: (String) -> Unit
) {
    if (searches.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Trending searches", style = VibeYouTubeTheme.typography.titleMedium, color = VibeYouTubeTheme.colors.onSurface)

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
        ) {
            items(searches) { query ->
                GlassSurface(
                    modifier = Modifier
                        .padding(vertical = 8.dp, horizontal = 16.dp)
                        .combinedClickable(onClick = { onSearchClick(query) }, onLongClick = null),
                    elevation = GlassElevation.Level1,
                    shape = MaterialTheme.shapes.small
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(painterResource(id = R.drawable.ic_trending_up), contentDescription = "Trending", tint = VibeYouTubeTheme.colors.tertiary, modifier = Modifier.size(16.dp))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(query, style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptySearchState(query: String) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        elevation = GlassElevation.Level2
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(painterResource(id = R.drawable.ic_search_off), contentDescription = "No results", tint = VibeYouTubeTheme.colors.onSurfaceVariant, modifier = Modifier.size(64.dp))
            Text("No results found", style = VibeYouTubeTheme.typography.titleLarge, color = VibeYouTubeTheme.colors.onSurface)
            Text("Try different keywords for \"$query\"", style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun SearchResultsSkeleton() {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(5) {
            SearchResultSkeleton()
        }
    }
}

@Composable
fun SearchResultSkeleton() {
    GlassSurface(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        elevation = GlassElevation.Level1,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            GlassShimmer(modifier = Modifier.width(160.dp).aspectRatio(16f / 9f).clip(MaterialTheme.shapes.small))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f).padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassShimmer(modifier = Modifier.fillMaxWidth().height(20.dp))
                GlassShimmer(modifier = Modifier.fillMaxWidth().width(0.7f).height(14.dp))
                GlassShimmer(modifier = Modifier.fillMaxWidth().width(0.5f).height(14.dp))
            }
        }
    }
}