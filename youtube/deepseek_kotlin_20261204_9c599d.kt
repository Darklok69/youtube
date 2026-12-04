// language: Kotlin, file: MainActivity.kt
package com.example.ytlite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { App() } }
    }
}

data class VideoItem(val id: String, val title: String, val thumb: String, val channel: String)

suspend fun searchYouTube(q: String): List<VideoItem> = withContext(Dispatchers.IO) {
    val client = OkHttpClient()
    val body = JSONObject().apply {
        put("query", q)
        put("context", JSONObject().apply {
            put("client", JSONObject().apply {
                put("clientName", "ANDROID_VR"); put("clientVersion", "1.60.19")
                put("androidSdkVersion", 32); put("hl", "en"); put("gl", "US")
            })
        })
    }
    val req = Request.Builder()
        .url("https://www.youtube.com/youtubei/v1/search?key=AIzaSyA8eiZmM1FaDVjRy-df2KTyQ_vz_yYM39w")
        .post(body.toString().toRequestBody("application/json".toMediaType()))
        .header("User-Agent", "com.google.android.apps.youtube.vr.oculus/1.60.19")
        .build()
    val r = client.newCall(req).execute().use { it.body!!.string() }
    val root = JSONObject(r)
    val out = mutableListOf<VideoItem>()
    fun walk(o: JSONObject) {
        if (o.has("videoRenderer")) {
            val v = o.getJSONObject("videoRenderer")
            val id = v.optString("videoId")
            val title = v.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: ""
            val thumb = v.optJSONObject("thumbnail")?.optJSONArray("thumbnails")?.optJSONObject(0)?.optString("url") ?: ""
            val channel = v.optJSONObject("ownerText")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text") ?: ""
            if (id.isNotEmpty()) out.add(VideoItem(id, title, thumb, channel))
        }
        for (k in o.keys()) { val n = o.opt(k); if (n is JSONObject) walk(n) }
        if (o.has("contents")) { val c = o.optJSONArray("contents"); c?.let { for (i in 0 until it.length()) walk(it.getJSONObject(i)) } }
    }
    walk(root)
    out
}

@Composable
fun App() {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var playing by remember { mutableStateOf<VideoItem?>(null) }
    val scope = rememberCoroutineScope()

    if (playing != null) {
        PlayerScreen(playing!!) { playing = null }
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row {
            OutlinedTextField(query, { query = it }, label = { Text("Search") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                scope.launch {
                    results = searchYouTube(query)
                }
            }) { Text("Go") }
        }
        LazyColumn(Modifier.padding(top = 16.dp)) {
            items(results) { v ->
                ListItem(
                    headlineContent = { Text(v.title) },
                    supportingContent = { Text(v.channel) },
                    modifier = Modifier.clickable { playing = v }
                )
                Divider()
            }
        }
    }
}