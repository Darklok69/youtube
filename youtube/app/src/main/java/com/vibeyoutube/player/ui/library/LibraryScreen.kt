@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.vibeyoutube.player.ui.library

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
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
import com.vibeyoutube.player.ui.theme.VibeYouTubeTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    onVideoClick: (UiVideo) -> Unit
) {
    val viewModel: LibraryViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab = remember { mutableStateOf(uiState.selectedTab) }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp, 16.dp, 16.dp, 0.dp)
        ) {
            Column {
                Text("Library", style = Typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("Your videos, playlists, and history", style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

    LazyRow(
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
                    style = Typography.labelMedium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
            Icon(painterResource(id = R.drawable.ic_history), contentDescription = "History", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Watch History", style = Typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("Your watch history will appear here", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Icon(painterResource(id = R.drawable.ic_watch_later), contentDescription = "Watch Later", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Watch Later", style = Typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("Save videos to watch later", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Icon(painterResource(id = R.drawable.ic_thumb_up), contentDescription = "Liked", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Liked videos", style = Typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("Your liked videos will appear here", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Icon(painterResource(id = R.drawable.ic_download), contentDescription = "Downloads", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Downloads", style = Typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("Your offline videos will appear here", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Icon(painterResource(id = R.drawable.ic_playlist_play), contentDescription = "Playlists", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
            Text("Playlists", style = Typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("Create and manage playlists", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}