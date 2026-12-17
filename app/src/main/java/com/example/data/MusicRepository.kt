package com.example.data

import android.net.Uri
import com.example.data.local.LocalAudioImporter
import com.example.data.local.MusicDao
import com.example.data.local.PlaybackSettings
import com.example.data.local.PlaybackSettingsDataStore
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistSongCrossRef
import com.example.data.local.PlaylistWithSongs
import com.example.data.local.SongEntity
import kotlinx.coroutines.flow.Flow

class MusicRepository(
    private val dao: MusicDao,
    private val settingsStore: PlaybackSettingsDataStore,
    private val importer: LocalAudioImporter
) {
    val allSongs: Flow<List<SongEntity>> = dao.observeAllSongs()
    val playlists: Flow<List<PlaylistWithSongs>> = dao.observePlaylistsWithSongs()
    val settings: Flow<PlaybackSettings> = settingsStore.settingsFlow

    suspend fun importAudioUris(uris: List<Uri>): List<SongEntity> {
        if (uris.isEmpty()) return emptyList()
        val imported = mutableListOf<SongEntity>()
        for (uri in uris) {
            val existing = dao.getSongByUri(uri.toString())
            if (existing == null) {
                imported += importer.extractSong(uri)
            }
        }
        if (imported.isNotEmpty()) {
            val ids = dao.insertSongs(imported)
            return imported.mapIndexed { idx, song ->
                val insertedId = ids.getOrNull(idx) ?: 0L
                if (insertedId > 0L) song.copy(id = insertedId) else song
            }
        }
        return emptyList()
    }

    suspend fun toggleFavorite(song: SongEntity) {
        dao.updateFavorite(song.id, !song.isFavorite)
    }

    suspend fun updateSongDuration(songId: Long, durationMs: Long) {
        if (durationMs > 0L) {
            dao.updateDuration(songId, durationMs)
        }
    }

    suspend fun deleteSong(songId: Long) {
        dao.deleteSongById(songId)
    }

    suspend fun createPlaylist(name: String, initialSongIds: List<Long>): Long {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return -1L
        val playlistId = dao.insertPlaylist(PlaylistEntity(name = trimmed))
        if (initialSongIds.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val refs = initialSongIds.mapIndexed { idx, songId ->
                PlaylistSongCrossRef(
                    playlistId = playlistId,
                    songId = songId,
                    addedAtMs = now + idx
                )
            }
            dao.insertPlaylistSongs(refs)
        }
        return playlistId
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
        dao.insertPlaylistSongs(
            listOf(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
        )
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        dao.removeSongFromPlaylist(playlistId, songId)
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylistById(playlistId)
    }

    suspend fun setRepeatEnabled(enabled: Boolean) = settingsStore.setRepeatEnabled(enabled)
    suspend fun setAutoplayNext(enabled: Boolean) = settingsStore.setAutoplayNext(enabled)
    suspend fun setShuffleEnabled(enabled: Boolean) = settingsStore.setShuffleEnabled(enabled)
    suspend fun setVolume(volume: Float) = settingsStore.setVolume(volume)
}
