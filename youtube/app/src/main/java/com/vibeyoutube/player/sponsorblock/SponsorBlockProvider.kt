package com.vibeyoutube.player.sponsorblock

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.util.Log
import com.vibeyoutube.player.data.model.SponsorSegment
import com.vibeyoutube.player.VibeYouTubeApplication
import com.vibeyoutube.player.appEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class SponsorBlockProvider : ContentProvider() {

    companion object {
        private const val AUTHORITY = "com.vibeyoutube.player.sponsorblock"
        private const val SEGMENTS_PATH = "segments"

        private const val SEGMENTS = 1
        private const val SEGMENTS_ID = 2

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, SEGMENTS_PATH, SEGMENTS)
            addURI(AUTHORITY, "$SEGMENTS_PATH/*", SEGMENTS_ID)
        }

        fun buildSegmentsUri(videoId: String): Uri {
            return Uri.parse("content://$AUTHORITY/$SEGMENTS_PATH/$videoId")
        }
    }

    private var sponsorBlockClient: SponsorBlockClient? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onCreate(): Boolean {
        val app = context?.applicationContext as? VibeYouTubeApplication
        app?.let {
            sponsorBlockClient = it.appEntryPoint().sponsorBlockClient()
        }
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val match = uriMatcher.match(uri)
        return when (match) {
            SEGMENTS_ID -> {
                val videoId = uri.lastPathSegment ?: return null
                querySegments(videoId)
            }
            else -> null
        }
    }

    private fun querySegments(videoId: String): Cursor {
        val columns = arrayOf(
            "segment_id",
            "video_id",
            "start_time",
            "end_time",
            "category",
            "votes",
            "uuid"
        )

        val matrixCursor = MatrixCursor(columns)

        sponsorBlockClient?.let { client ->
            scope.launch {
                val result = client.getSegments(videoId)
                result.onSuccess { segments ->
                    segments.forEach { segment ->
                        matrixCursor.addRow(arrayOf(
                            segment.segmentId,
                            segment.videoId,
                            segment.startTime,
                            segment.endTime,
                            segment.category,
                            segment.votes,
                            segment.uuid
                        ))
                    }
                }
            }
        }

        return matrixCursor
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            SEGMENTS -> "vnd.android.cursor.dir/vnd.vibeyoutube.sponsorsegment"
            SEGMENTS_ID -> "vnd.android.cursor.item/vnd.vibeyoutube.sponsorsegment"
            else -> null
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}