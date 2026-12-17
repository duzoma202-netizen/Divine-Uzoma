package com.example.data.local

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

class LocalAudioImporter(private val context: Context) {

    suspend fun extractSong(uri: Uri): SongEntity = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

        val fallbackName = queryDisplayName(uri)
            ?.substringBeforeLast('.')
            ?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.local_audio_artist)

        var title: String? = null
        var artist: String? = null
        var album: String? = null
        var durationMs = 0L
        var artPath: String? = null

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
            album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                ?.trim()
                .orEmpty()
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?: 0L
            val embeddedArt = retriever.embeddedPicture
            if (embeddedArt != null && embeddedArt.isNotEmpty()) {
                artPath = cacheEmbeddedArt(uri.toString(), embeddedArt)
            }
        } catch (_: Exception) {
            // Fall back to display name when metadata retrieval is unsupported
        } finally {
            runCatching { retriever.release() }
        }

        SongEntity(
            uriString = uri.toString(),
            title = title ?: fallbackName,
            artist = artist ?: context.getString(R.string.local_audio_artist),
            album = album.orEmpty(),
            durationMs = durationMs,
            isFavorite = false,
            addedAtMs = System.currentTimeMillis(),
            artPath = artPath
        )
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
    }

    private fun cacheEmbeddedArt(key: String, bytes: ByteArray): String? {
        return runCatching {
            val dir = File(context.filesDir, "album_art").apply { mkdirs() }
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(key.toByteArray())
                .joinToString("") { "%02x".format(it) }
                .take(24)
            val file = File(dir, "$digest.jpg")
            if (!file.exists()) {
                file.writeBytes(bytes)
            }
            file.absolutePath
        }.getOrNull()
    }
}
