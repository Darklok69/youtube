package com.vibeyoutube.player

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vibeyoutube.player.ui.components.GlassBottomNavigation
import com.vibeyoutube.player.ui.components.GlassIconButton
import com.vibeyoutube.player.ui.home.HomeScreen
import com.vibeyoutube.player.ui.library.LibraryScreen
import com.vibeyoutube.player.ui.player.PlayerScreen
import com.vibeyoutube.player.ui.search.SearchScreen
import com.vibeyoutube.player.ui.settings.SettingsScreen
import com.vibeyoutube.player.ui.theme.VibeYouTubeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VibeYouTubeTheme {
                MaterialTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        MainNavHost()
                    }
                }
            }
        }
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val uri = intent?.data ?: return
        if (isYouTubeUrl(uri)) extractVideoId(uri)
    }

    private fun isYouTubeUrl(uri: Uri): Boolean {
        val host = uri.host?.lowercase() ?: return false
        return host == "youtube.com" || host.endsWith(".youtube.com") || host == "youtu.be"
    }

    private fun extractVideoId(uri: Uri): String? {
        return when {
            uri.host == "youtu.be" -> uri.pathSegments.firstOrNull()
            uri.pathSegments.firstOrNull() == "watch" -> uri.getQueryParameter("v")
            uri.pathSegments.firstOrNull() == "shorts" -> uri.pathSegments.getOrNull(1)
            else -> null
        }
    }
}

@Composable
fun MainNavHost() {
    val navController = rememberNavController()
    val currentTab = remember { mutableStateOf(NavTab.HOME) }

    Column(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = NavTab.HOME.route,
            modifier = Modifier.weight(1f)
        ) {
            composable(NavTab.HOME.route) {
                HomeScreen(
                    modifier = Modifier.fillMaxSize(),
                    onVideoClick = { video ->
                        navController.navigate("${NavTab.PLAYER}/${video.id}")
                    },
                    onSearchClick = {
                        currentTab.value = NavTab.SEARCH
                        navController.navigate(NavTab.SEARCH.route)
                    },
                    onShortsClick = { },
                    onSubscriptionClick = { },
                    onLibraryClick = {
                        currentTab.value = NavTab.LIBRARY
                        navController.navigate(NavTab.LIBRARY.route)
                    }
                )
            }

            composable(NavTab.SEARCH.route) {
                SearchScreen(
                    modifier = Modifier.fillMaxSize(),
                    onVideoClick = { video ->
                        navController.navigate("${NavTab.PLAYER}/${video.id}")
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = "${NavTab.PLAYER}/{videoId}",
                arguments = listOf(navArgument("videoId") { type = NavType.StringType })
            ) { backStackEntry ->
                val videoId = backStackEntry.arguments?.getString("videoId").orEmpty()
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
                    modifier = Modifier.fillMaxSize(),
                    video = video,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NavTab.LIBRARY.route) {
                LibraryScreen(
                    modifier = Modifier.fillMaxSize(),
                    onVideoClick = { video ->
                        navController.navigate("${NavTab.PLAYER}/${video.id}")
                    }
                )
            }

            composable(NavTab.SETTINGS.route) {
                SettingsScreen(modifier = Modifier.fillMaxSize())
            }
        }

        GlassBottomNavigation(modifier = Modifier.fillMaxWidth()) {
            NavTab.values().forEach { tab ->
                val isSelected = currentTab.value == tab
                GlassIconButton(
                    onClick = {
                        currentTab.value = tab
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        androidx.compose.material3.Icon(
                            painter = painterResource(id = tab.iconRes),
                            contentDescription = tab.label,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        androidx.compose.material3.Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
