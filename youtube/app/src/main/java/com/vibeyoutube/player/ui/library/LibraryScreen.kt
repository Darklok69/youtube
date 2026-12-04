package com.vibeyoutube.player.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextOverflow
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
import com.vibeyoutube.player.ui.theme.VibeYouTubeTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    onVideoClick: (UiVideo) -> Unit
) {
    val viewModel: LibraryViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab = remember { mutableStateOf(viewModel.uiState.selectedTab) }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp, 16.dp, 16.dp, 0.dp)
        ) {
            Column {
                Text("Library", style = VibeYouTubeTheme.typography.headlineMedium, color = VibeYouTubeTheme.colors.onSurface)
                Text("Your videos, playlists, and history", style = VibeYouTubeTheme.typography.bodySmall, color = VibeYouTubeTheme.colors.onSurfaceVariant)
            }
        }

        // Tab row
        LibraryTabRow(
            selectedTab = selectedTab.value,
            onTabClick = { tab ->
                selectedTab.value = tab
            }
        )

        // Tab content
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab.value) {
                LibraryViewModel.LibraryTab.History -> HistoryTab(onVideoClick = onVideoClick)
                LibraryViewModel.LibraryTab.WatchLater -> WatchLaterTab(onVideoClick = onVideoClick)
                LibraryViewModel.LibraryTab.Liked -> LikedVideosTab(onVideoClick = onVideoClick)
                LibraryViewModel.LibraryTab.Downloads -> DownloadsTab(onVideoClick = onVideoClick)
                LibraryViewModel.LibraryTab.Playlists -> PlaylistsTab()
            }
        }
    }
}

@Composable
fun LibraryTabRow(
    selectedTab: LibraryViewModel.LibraryTab,
    onTabClick: (LibraryViewModel.LibraryTab) -> Unit
) {
    val tabs = listOf(
        LibraryViewModel.LibraryTab.History to "History",
        LibraryViewModel.LibraryTab.WatchLater to "Watch Later",
        LibraryViewModel.LibraryTab.Liked to "Liked videos",
        LibraryViewModel.LibraryTab.Downloads to "Downloads",
        LibraryViewModel.LibraryTab.Playlists to "Playlists"
    )

    androidx.foundation.lazy.LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tabs) { (tab, label) ->
            val isSelected = selectedTab == tab
            GlassSurface(
                modifier = Modifier
                    .height(40.dp)
                    .padding(horizontal = 16.dp)
                    .combinedClickable(onClick = { onTabClick(tab) }, onLongClick = null),
                elevation = if (isSelected) GlassElevation.Level1 else GlassElevation.None,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = label,
                    style = VibeYouTubeTheme.typography.labelMedium,
                    color = if (isSelected) VibeYouTubeTheme.colors.primary else VibeYouTubeTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxSize().align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun HistoryTab(onVideoClick: (UiVideo) -> Unit) {
    // TODO: Implement with paging
    GlassSurface(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        elevation = GlassElevation.Level1
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(painterResource(id = R.drawable.ic_history), contentDescription = "History", tint = VibeYouTubeTheme.colors.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Watch History", style = VibeYouTubeTheme.typography.titleLarge, color = VibeYouTubeTheme.colors.onSurface)
            Text("Your watch history will appear here", style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurfaceVariant)
        }
    }
}

@Composable
fun WatchLaterTab(onVideoClick: (UiVideo) -> Unit) {
    GlassSurface(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        elevation = GlassElevation.Level1
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(painterResource(id = R.drawable.ic_watch_later), contentDescription = "Watch Later", tint = VibeYouTubeTheme.colors.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Watch Later", style = VibeYouTubeTheme.typography.titleLarge, color = VibeYouTubeTheme.colors.onSurface)
            Text("Save videos to watch later", style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurfaceVariant)
        }
    }
}

@Composable
fun LikedVideosTab(onVideoClick: (UiVideo) -> Unit) {
    GlassSurface(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        elevation = GlassElevation.Level1
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(painterResource(id = R.drawable.ic_thumb_up), contentDescription = "Liked", tint = VibeYouTubeTheme.colors.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Liked videos", style = VibeYouTubeTheme.typography.titleLarge, color = VibeYouTubeTheme.colors.onSurface)
            Text("Your liked videos will appear here", style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurfaceVariant)
        }
    }
}

@Composable
fun DownloadsTab(onVideoClick: (UiVideo) -> Unit) {
    GlassSurface(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        elevation = GlassElevation.Level1
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(painterResource(id = R.drawable.ic_download), contentDescription = "Downloads", tint = VibeYouTubeTheme.colors.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Downloads", style = VibeYouTubeTheme.typography.titleLarge, color = VibeYouTubeTheme.colors.onSurface)
            Text("Your offline videos will appear here", style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurfaceVariant)
        }
    }
}

@Composable
fun PlaylistsTab() {
    GlassSurface(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        elevation = GlassElevation.Level1
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(painterResource(id = R.drawable.ic_playlist_play), contentDescription = "Playlists", tint = VibeYouTubeTheme.colors.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Playlists", style = VibeYouTubeTheme.typography.titleLarge, color = VibeYouTubeTheme.colors.onSurface)
            Text("Create and manage playlists", style = VibeYouTubeTheme.typography.bodyMedium, color = VibeYouTubeTheme.colors.onSurfaceVariant)
        }
    }
}