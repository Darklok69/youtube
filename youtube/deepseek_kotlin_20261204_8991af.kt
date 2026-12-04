// language: Kotlin, file: InnerTube.kt, target: Android 34, kotlin 1.9
package com.example.ytlite

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object InnerTube {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    // Android VR client context — server returns un-ad-injected streamingData.
    private const val CLIENT_NAME = "ANDROID_VR"
    private const val CLIENT_VERSION = "1.60.19"
    private const val API_KEY = "AIzaSyA8eiZmM1FaDVjRy-df2KTyQ_vz_yYM39w" // public InnerTube key, not a secret

    fun player(videoId: String): PlayerResult {
        val body = JSONObject().apply {
            put("videoId", videoId)
            put("context", JSONObject().apply {
                put("client", JSONObject().apply {
                    put("clientName", CLIENT_NAME)
                    put("clientVersion", CLIENT_VERSION)
                    put("androidSdkVersion", 32)
                    put("hl", "en")
                    put("gl", "US")
                })
            })
            put("contentCheckOk", true)
            put("racyCheckOk", true)
            put("params", "")
        }
        val req = Request.Builder()
            .url("https://www.youtube.com/youtubei/v1/player?key=$API_KEY")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .header("User-Agent", "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12; en_US; Quest 3)")
            .header("Content-Type", "application/json")
            .build()
        client.newCall(req).execute().use { r ->
            val json = JSONObject(r.body!!.string())
            return PlayerResult.parse(json)
        }
    }

    data class Stream(val url: String, val itag: Int, val mime: String, val height: Int)
    data class PlayerResult(val title: String, val streams: List<Stream>, val audio: String?, val raw: JSONObject) {
        companion object {
            fun parse(j: JSONObject): PlayerResult {
                val title = j.optJSONObject("videoDetails")?.optString("title") ?: "Unknown"
                val streams = mutableListOf<Stream>()
                var audio: String? = null
                val sd = j.optJSONObject("streamingData")
                sd?.optJSONArray("formats")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val f = arr.getJSONObject(i)
                        if (f.optString("mimeType").startsWith("audio")) audio = f.optString("url")
                        else streams.add(Stream(f.optString("url"), f.optInt("itag"),
                            f.optString("mimeType"), f.optInt("height", 0)))
                    }
                }
                sd?.optJSONArray("adaptiveFormats")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val f = arr.getJSONObject(i)
                        if (f.optString("mimeType").startsWith("audio")) {
                            if (audio == null) audio = f.optString("url")
                        } else if (f.has("url")) {
                            streams.add(Stream(f.optString("url"), f.optInt("itag"),
                                f.optString("mimeType"), f.optInt("height", 0)))
                        }
                    }
                }
                return PlayerResult(title, streams, audio, j)
            }
        }
    }
}