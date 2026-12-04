package com.vibeyoutube.player

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vibeyoutube.player.data.repository.VideoRepository
import com.vibeyoutube.player.player.VibeMediaController
import com.vibeyoutube.player.ui.components.GlassComponents.GlassBottomNavigation
import com.vibeyoutube.player.ui.components.GlassComponents.GlassIconButton
import com.vibeyoutube.player.ui.home.HomeScreen
import com.vibeyoutube.player.ui.home.HomeViewModel
import com.vibeyoutube.player.ui.library.LibraryScreen
import com.vibeyoutube.player.ui.library.LibraryViewModel
import com.vibeyoutube.player.ui.player.PlayerScreen
import com.vibeyoutube.player.ui.player.PlayerViewModel
import com.vibeyoutube.player.ui.search.SearchScreen
import com.vibeyoutube.player.ui.search.SearchViewModel
import com.vibeyoutube.player.ui.settings.SettingsScreen
import com.vibeyoutube.player.ui.settings.SettingsViewModel
import com.vibeyoutube.player.ui.theme.VibeYouTubeTheme
import com.vibeyoutube.player.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val homeViewModel: HomeViewModel by viewModel()
    private val searchViewModel: SearchViewModel by viewModel()
    private val libraryViewModel: LibraryViewModel by viewModel()
    private val settingsViewModel: SettingsViewModel by viewModel()
    private val mediaController: VibeMediaController by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VibeYouTubeTheme {
                MaterialTheme {
                    Surface(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
                        MainNavHost()
                    }
                }
            }
        }

        // Handle YouTube links from intent
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.data?.let { uri ->
            if (isYouTubeUrl(uri)) {
                val videoId = extractVideoId(uri)
                videoId?.let { id ->
                    lifecycleScope.launch {
                        // Navigate to player
                    }
                }
            }
        }
    }

    private fun isYouTubeUrl(uri: Uri): Boolean {
        val host = uri.host?.lowercase() ?: return false
        return host.contains("youtube.com") || host.contains("youtu.be")
    }

    private fun extractVideoId(uri: Uri): String? {
        return when {
            uri.pathSegments.contains("watch") -> uri.getQueryParameter("v")
            uri.pathSegments.contains("shorts") -> uri.pathSegments[1]
            uri.host == "youtu.be" -> uri.pathSegments[0]
            else -> null
        }
    }
}

@Composable
fun MainNavHost() {
    val navController = rememberNavController()
    val currentTab = remember { mutableStateOf(NavTab.HOME) }

    NavHost(navController, startDestination = NavTab.HOME.route) {
        composable(NavTab.HOME.route) {
            HomeScreen(
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                onVideoClick = { video ->
                    navController.navigate(NavTab.PLAYER.route + "/$video.id")
                },
                onSearchClick = { currentTab.value = NavTab.SEARCH; navController.navigate(NavTab.SEARCH.route) },
                onShortsClick = { /* navigate to shorts */ },
                onSubscriptionClick = { /* navigate to subscriptions */ },
                onLibraryClick = { currentTab.value = NavTab.LIBRARY; navController.navigate(NavTab.LIBRARY.route) }
            )
        }

        composable(
            route = NavTab.SEARCH.route,
            arguments = androidx.navigation.navArgument("query") { type = androidx.navigation.NavType.StringType }
        ) { backStackEntry ->
            val query = backStackEntry.getString() ?: ""
            SearchScreen(
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                onVideoClick = { video ->
                    navController.navigate(NavTab.PLAYER.route + "/$video.id")
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = NavTab.PLAYER.route + "/{videoId}",
            arguments = listOf(androidx.navigation.navArgument("videoId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val videoId = backStackEntry.getString() ?: ""
            // We need to get the video object - for now pass a minimal one
            val video = com.vibeyoutube.player.data.model.UiVideo(
                id = videoId,
                title = "Loading…",
                channelName = "",
                channelAvatar = "",
                thumbnailUrl = "",
                duration = 0,
                viewCount = 0,
                publishedAt = 0,
                isLive = false,
                isShort = false,
                category = ""
            )
            PlayerScreen(
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                video = video,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(NavTab.LIBRARY.route) {
            LibraryScreen(
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                onVideoClick = { video ->
                    navController.navigate(NavTab.PLAYER.route + "/$video.id")
                }
            )
        }

        composable(NavTab.SETTINGS.route) {
            SettingsScreen(modifier = androidx.compose.ui.Modifier.fillMaxSize())
        }
    }

    // Bottom Navigation
    GlassBottomNavigation(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth()
    ) {
        NavTab.values().forEach { tab ->
            val isSelected = currentTab.value == tab
            GlassIconButton(
                onClick = {
                    currentTab.value = tab
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                        avoidMultipleCopies = true
                    }
                },
                modifier = androidx.compose.ui.Modifier.weight(1f)
            ) {
                Column(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    androidx.compose.material3.Icon(
                        painterResource(tab.iconRes),
                        contentDescription = tab.label,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = androidx.compose.ui.Modifier.size(24.dp)
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.padding(top = 2.dp))
                    androidx.compose.material3.Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

enum class NavTab(val route: String, val label: String, val iconRes: Int) {
    HOME("home", "Home", R.drawable.ic_home),
    SEARCH("search", "Search", R.drawable.ic_search),
    LIBRARY("library", "Library", R.drawable.ic_library),
    SETTINGS("settings", "Settings", R.drawable.ic_settings);

    companion object {
        const val PLAYER = "player"
    }
}