// language: Kotlin, file: PlayerScreen.kt
package com.example.ytlite

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.ui.PlayerView

@Composable
fun PlayerScreen(video: VideoItem, onBack: () -> Unit) {
    var streams by remember { mutableStateOf<List<InnerTube.Stream>>(emptyList()) }
    var audio by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf(video.title) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(video.id) {
        try {
            val result = InnerTube.player(video.id)
            streams = result.streams.sortedByDescending { it.height }
            audio = result.audio
            title = result.title
        } catch (e: Exception) { error = e.message }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(8.dp)) {
            TextButton(onClick = onBack) { Text("← Back") }
            Text(title, style = MaterialTheme.typography.titleMedium)
        }
        if (error != null) { Text("Error: $error", Modifier.padding(16.dp)); return }
        if (streams.isEmpty()) { Text("Loading streams…", Modifier.padding(16.dp)); return }

        val url = streams.first().url
        val exo = remember { ExoPlayer.Builder(LocalContext.current).build() }
        LaunchedEffect(url) {
            exo.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
            exo.prepare(); exo.playWhenReady = true
        }
        DisposableEffect(Unit) { onDispose { exo.release() } }

        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply { player = exo }
            },
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )
    }
}