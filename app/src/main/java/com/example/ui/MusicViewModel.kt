package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MusicRepository
import com.example.data.local.LocalAudioImporter
import com.example.data.local.PlaybackSettings
import com.example.data.local.PlaybackSettingsDataStore
import com.example.data.local.PlaylistWithSongs
import com.example.data.local.SongEntity
import com.example.data.local.VioletDatabase
import com.example.player.PlayerState
import com.example.player.VioletPlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class NavTab {
    HOME, SONGS, PLAYLISTS, FAVORITES
}

enum class LibraryFilter {
    ALL, RECENT, FAVORITES
}

data class VioletUiState(
    val activeTab: NavTab = NavTab.HOME,
    val libraryFilter: LibraryFilter = LibraryFilter.ALL,
    val selectedPlaylistId: Long? = null,
    val searchQuery: String = "",
    val allSongs: List<SongEntity> = emptyList(),
    val visibleSongs: List<SongEntity> = emptyList(),
    val playlists: List<PlaylistWithSongs> = emptyList(),
    val selectedPlaylist: PlaylistWithSongs? = null,
    val currentSong: SongEntity? = null,
    val playerState: PlayerState = PlayerState(),
    val settings: PlaybackSettings = PlaybackSettings(),
    val showSettingsSheet: Boolean = false,
    val showNowPlayingSheet: Boolean = false,
    val showCreatePlaylistDialog: Boolean = false,
    val songForPlaylistPicker: SongEntity? = null,
    val isImporting: Boolean = false,
    val statusMessage: String? = null
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MusicRepository = run {
        val db = VioletDatabase.getInstance(application)
        MusicRepository(
            dao = db.musicDao(),
            settingsStore = PlaybackSettingsDataStore(application),
            importer = LocalAudioImporter(application)
        )
    }

    private val playerController = VioletPlayerController(
        context = application,
        scope = viewModelScope,
        onDurationResolved = { songId, durationMs ->
            viewModelScope.launch {
                repository.updateSongDuration(songId, durationMs)
            }
        },
        onTrackEnded = {
            handleTrackEnded()
        }
    )

    private data class NavUiState(
        val activeTab: NavTab = NavTab.HOME,
        val libraryFilter: LibraryFilter = LibraryFilter.ALL,
        val selectedPlaylistId: Long? = null,
        val searchQuery: String = "",
        val showSettingsSheet: Boolean = false,
        val showNowPlayingSheet: Boolean = false,
        val showCreatePlaylistDialog: Boolean = false,
        val songForPlaylistPicker: SongEntity? = null,
        val isImporting: Boolean = false,
        val statusMessage: String? = null
    )

    private val navUiState = MutableStateFlow(NavUiState())
    private val activeQueueIds = MutableStateFlow<List<Long>>(emptyList())

    val uiState: StateFlow<VioletUiState> = combine(
        navUiState,
        repository.allSongs,
        repository.playlists,
        repository.settings,
        playerController.state
    ) { nav, songs, playlists, settings, player ->
        val selectedPlaylist = nav.selectedPlaylistId?.let { id ->
            playlists.firstOrNull { it.playlist.id == id }
        }
        val baseSongs = when (nav.activeTab) {
            NavTab.FAVORITES -> songs.filter { it.isFavorite }
            NavTab.PLAYLISTS -> selectedPlaylist?.songs ?: emptyList()
            NavTab.HOME, NavTab.SONGS -> when (nav.libraryFilter) {
                LibraryFilter.ALL -> songs
                LibraryFilter.RECENT -> songs.asReversed()
                LibraryFilter.FAVORITES -> songs.filter { it.isFavorite }
            }
        }
        val query = nav.searchQuery.trim()
        val visibleSongs = if (query.isEmpty()) {
            baseSongs
        } else {
            baseSongs.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.artist.contains(query, ignoreCase = true) ||
                    it.album.contains(query, ignoreCase = true)
            }
        }
        val currentSong = player.currentSongId?.let { id ->
            songs.firstOrNull { it.id == id }
        }

        VioletUiState(
            activeTab = nav.activeTab,
            libraryFilter = nav.libraryFilter,
            selectedPlaylistId = nav.selectedPlaylistId,
            searchQuery = nav.searchQuery,
            allSongs = songs,
            visibleSongs = visibleSongs,
            playlists = playlists,
            selectedPlaylist = selectedPlaylist,
            currentSong = currentSong,
            playerState = player,
            settings = settings,
            showSettingsSheet = nav.showSettingsSheet,
            showNowPlayingSheet = nav.showNowPlayingSheet,
            showCreatePlaylistDialog = nav.showCreatePlaylistDialog,
            songForPlaylistPicker = nav.songForPlaylistPicker,
            isImporting = nav.isImporting,
            statusMessage = nav.statusMessage ?: player.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VioletUiState()
    )

    init {
        viewModelScope.launch {
            repository.settings.collect { settings ->
                playerController.setVolume(settings.volume)
                playerController.setRepeatOne(settings.repeatEnabled)
            }
        }
    }

    fun selectTab(tab: NavTab) {
        navUiState.update {
            it.copy(
                activeTab = tab,
                libraryFilter = LibraryFilter.ALL,
                selectedPlaylistId = if (tab == NavTab.PLAYLISTS) it.selectedPlaylistId else null
            )
        }
    }

    fun selectFilter(filter: LibraryFilter) {
        navUiState.update { it.copy(libraryFilter = filter) }
    }

    fun openPlaylist(playlistId: Long) {
        navUiState.update { it.copy(selectedPlaylistId = playlistId) }
    }

    fun closePlaylist() {
        navUiState.update { it.copy(selectedPlaylistId = null) }
    }

    fun updateSearchQuery(query: String) {
        navUiState.update { it.copy(searchQuery = query) }
    }

    fun openSettings() {
        navUiState.update { it.copy(showSettingsSheet = true) }
    }

    fun closeSettings() {
        navUiState.update { it.copy(showSettingsSheet = false) }
    }

    fun openNowPlaying() {
        if (uiState.value.currentSong != null) {
            navUiState.update { it.copy(showNowPlayingSheet = true) }
        }
    }

    fun closeNowPlaying() {
        navUiState.update { it.copy(showNowPlayingSheet = false) }
    }

    fun openCreatePlaylistDialog() {
        navUiState.update { it.copy(showCreatePlaylistDialog = true) }
    }

    fun closeCreatePlaylistDialog() {
        navUiState.update { it.copy(showCreatePlaylistDialog = false) }
    }

    fun openPlaylistPickerForSong(song: SongEntity) {
        navUiState.update { it.copy(songForPlaylistPicker = song) }
    }

    fun closePlaylistPickerForSong() {
        navUiState.update { it.copy(songForPlaylistPicker = null) }
    }

    fun consumeStatusMessage() {
        navUiState.update { it.copy(statusMessage = null) }
        playerController.clearError()
    }

    fun importAudioUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            navUiState.update { it.copy(isImporting = true) }
            val added = repository.importAudioUris(uris)
            navUiState.update {
                it.copy(
                    isImporting = false,
                    statusMessage = when {
                        added.size == 1 -> "Added \"${added.first().title}\""
                        added.size > 1 -> "Added ${added.size} tracks to your library"
                        else -> "Selected tracks are already in your library"
                    }
                )
            }
            if (uiState.value.currentSong == null && added.isNotEmpty()) {
                activeQueueIds.value = (uiState.value.allSongs + added).map { it.id }.distinct()
                playerController.loadAndPlay(added.first(), autoplay = false)
            }
        }
    }

    fun playSong(song: SongEntity, queue: List<SongEntity> = uiState.value.visibleSongs) {
        val effectiveQueue = queue.ifEmpty { uiState.value.allSongs }
        activeQueueIds.value = effectiveQueue.map { it.id }
        playerController.loadAndPlay(song, autoplay = true)
    }

    fun playAll() {
        val list = uiState.value.visibleSongs.ifEmpty { uiState.value.allSongs }
        if (list.isEmpty()) {
            navUiState.update { it.copy(statusMessage = "Add music first to start playing.") }
            return
        }
        playSong(list.first(), list)
    }

    fun shuffleAndPlay() {
        val list = uiState.value.visibleSongs.ifEmpty { uiState.value.allSongs }
        if (list.isEmpty()) {
            navUiState.update { it.copy(statusMessage = "Add music first to shuffle.") }
            return
        }
        viewModelScope.launch {
            repository.setShuffleEnabled(true)
        }
        val randomSong = list[Random.nextInt(list.size)]
        playSong(randomSong, list)
    }

    fun togglePlayPause() {
        val current = uiState.value.currentSong
        if (current == null) {
            playAll()
            return
        }
        playerController.togglePlayPause()
    }

    fun nextSong() {
        val state = uiState.value
        val queue = resolvePlaybackQueue(state)
        if (queue.isEmpty()) return

        val currentIdx = queue.indexOfFirst { it.id == state.currentSong?.id }
        val nextSong = if (state.settings.shuffleEnabled && queue.size > 1) {
            val candidates = queue.filterIndexed { index, _ -> index != currentIdx }
            candidates[Random.nextInt(candidates.size)]
        } else {
            val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % queue.size
            queue[nextIdx]
        }
        playerController.loadAndPlay(nextSong, autoplay = true)
    }

    fun previousSong() {
        val state = uiState.value
        if (state.playerState.positionMs > 3_000L) {
            playerController.seekTo(0L)
            return
        }
        val queue = resolvePlaybackQueue(state)
        if (queue.isEmpty()) return

        val currentIdx = queue.indexOfFirst { it.id == state.currentSong?.id }
        val prevIdx = if (currentIdx <= 0) queue.lastIndex else currentIdx - 1
        playerController.loadAndPlay(queue[prevIdx], autoplay = true)
    }

    fun seekTo(positionMs: Long) {
        playerController.seekTo(positionMs)
    }

    fun toggleFavorite(song: SongEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(song)
        }
    }

    fun toggleFavoriteCurrent() {
        val current = uiState.value.currentSong ?: return
        toggleFavorite(current)
    }

    fun deleteSong(song: SongEntity) {
        viewModelScope.launch {
            val isPlayingCurrent = uiState.value.currentSong?.id == song.id
            if (isPlayingCurrent) {
                val remaining = uiState.value.allSongs.filter { it.id != song.id }
                if (remaining.isEmpty()) {
                    playerController.stopAndClear()
                    navUiState.update { it.copy(showNowPlayingSheet = false) }
                } else {
                    playerController.loadAndPlay(remaining.first(), autoplay = false)
                }
            }
            repository.deleteSong(song.id)
            navUiState.update { it.copy(statusMessage = "Removed \"${song.title}\"") }
        }
    }

    fun createPlaylist(name: String, includeAllSongs: Boolean) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val initialIds = if (includeAllSongs) {
                uiState.value.allSongs.map { it.id }
            } else {
                emptyList()
            }
            val newId = repository.createPlaylist(trimmed, initialIds)
            navUiState.update {
                it.copy(
                    showCreatePlaylistDialog = false,
                    activeTab = NavTab.PLAYLISTS,
                    selectedPlaylistId = if (newId > 0L) newId else it.selectedPlaylistId,
                    statusMessage = "Playlist \"$trimmed\" created"
                )
            }
        }
    }

    fun addSongToPlaylist(playlistId: Long, song: SongEntity) {
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, song.id)
            val playlistName = uiState.value.playlists
                .firstOrNull { it.playlist.id == playlistId }
                ?.playlist?.name
                ?: "playlist"
            navUiState.update {
                it.copy(
                    songForPlaylistPicker = null,
                    statusMessage = "Added \"${song.title}\" to $playlistName"
                )
            }
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, song: SongEntity) {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(playlistId, song.id)
            navUiState.update {
                it.copy(statusMessage = "Removed \"${song.title}\" from playlist")
            }
        }
    }

    fun deletePlaylist(playlist: PlaylistWithSongs) {
        viewModelScope.launch {
            repository.deletePlaylist(playlist.playlist.id)
            navUiState.update {
                it.copy(
                    selectedPlaylistId = if (it.selectedPlaylistId == playlist.playlist.id) null else it.selectedPlaylistId,
                    statusMessage = "Deleted \"${playlist.playlist.name}\""
                )
            }
        }
    }

    fun toggleShuffle() {
        val next = !uiState.value.settings.shuffleEnabled
        viewModelScope.launch { repository.setShuffleEnabled(next) }
    }

    fun toggleRepeat() {
        val next = !uiState.value.settings.repeatEnabled
        viewModelScope.launch { repository.setRepeatEnabled(next) }
    }

    fun setRepeatEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setRepeatEnabled(enabled) }
    }

    fun setAutoplayNext(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoplayNext(enabled) }
    }

    fun setVolume(volume: Float) {
        playerController.setVolume(volume)
        viewModelScope.launch { repository.setVolume(volume) }
    }

    private fun handleTrackEnded() {
        val state = uiState.value
        if (!state.settings.repeatEnabled && state.settings.autoplayNext) {
            nextSong()
        }
    }

    private fun resolvePlaybackQueue(state: VioletUiState): List<SongEntity> {
        val songMap = state.allSongs.associateBy { it.id }
        val savedQueue = activeQueueIds.value.mapNotNull { songMap[it] }
        return savedQueue.ifEmpty {
            state.visibleSongs.ifEmpty { state.allSongs }
        }
    }

    override fun onCleared() {
        playerController.release()
        super.onCleared()
    }
}
