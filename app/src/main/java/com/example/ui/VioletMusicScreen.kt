package com.example.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.DockedPlayerBar
import com.example.ui.components.FilterTabsRow
import com.example.ui.components.HeroBannerCard
import com.example.ui.components.LibraryToolbar
import com.example.ui.components.NowPlayingModalSheet
import com.example.ui.components.PlaylistCardItem
import com.example.ui.components.PlaylistDetailHeader
import com.example.ui.components.SettingsModalSheet
import com.example.ui.components.SongRowItem
import com.example.ui.components.VioletEmptyState
import com.example.ui.components.VioletHeader
import com.example.ui.components.VioletMobileBottomBar
import com.example.ui.components.VioletSidebar
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicMidnight
import com.example.ui.theme.CosmicPlum
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletGlow

@Composable
fun VioletMusicApp(
    viewModel: MusicViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.importAudioUris(uris)
        }
    }

    val openAudioPicker: () -> Unit = {
        audioPickerLauncher.launch(arrayOf("audio/*"))
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeStatusMessage()
        }
    }

    BackHandler(enabled = uiState.selectedPlaylist != null && uiState.activeTab == NavTab.PLAYLISTS) {
        viewModel.closePlaylist()
    }
    BackHandler(enabled = uiState.activeTab != NavTab.HOME && uiState.selectedPlaylist == null) {
        viewModel.selectTab(NavTab.HOME)
    }

    val backgroundBrush = remember {
        Brush.linearGradient(
            colors = listOf(CosmicMidnight, CosmicIndigo, CosmicPlum)
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        val isCompact = maxWidth < 600.dp

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = if (isCompact) 16.dp else 20.dp)
            ) {
                if (!isCompact) {
                    VioletSidebar(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::selectTab,
                        onAddMusic = openAudioPicker,
                        onOpenSettings = viewModel::openSettings,
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 16.dp)
                    )
                    Spacer(modifier = Modifier.width(20.dp))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxSize()
                    ) {
                        AnimatedVisibility(
                            visible = uiState.isImporting,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            LinearProgressIndicator(
                                color = VioletGlow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = if (isCompact) 12.dp else 20.dp,
                                bottom = 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "header") {
                                VioletHeader(
                                    searchQuery = uiState.searchQuery,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onOpenSettings = viewModel::openSettings,
                                    onAddMusic = openAudioPicker,
                                    isCompact = isCompact
                                )
                            }

                            if (uiState.activeTab == NavTab.HOME) {
                                item(key = "hero") {
                                    HeroBannerCard(
                                        onAddMusicClick = openAudioPicker,
                                        isCompact = isCompact
                                    )
                                }
                            }

                            if (uiState.activeTab == NavTab.PLAYLISTS && uiState.selectedPlaylist == null) {
                                item(key = "playlists_header") {
                                    SectionHeadingRow(
                                        title = stringResource(R.string.title_your_playlists),
                                        countLabel = if (uiState.playlists.size == 1) {
                                            "1 playlist"
                                        } else {
                                            "${uiState.playlists.size} playlists"
                                        }
                                    )
                                }
                                item(key = "playlists_toolbar") {
                                    LibraryToolbar(
                                        onShuffle = viewModel::shuffleAndPlay,
                                        onPlayAll = viewModel::playAll,
                                        onCreatePlaylist = viewModel::openCreatePlaylistDialog
                                    )
                                }
                                if (uiState.playlists.isEmpty()) {
                                    item(key = "playlists_empty") {
                                        VioletEmptyState(
                                            title = stringResource(R.string.empty_playlists_title),
                                            subtitle = stringResource(R.string.empty_playlists_subtitle),
                                            showAddButton = uiState.allSongs.isEmpty(),
                                            onAddMusicClick = openAudioPicker
                                        )
                                    }
                                } else {
                                    items(
                                        items = uiState.playlists,
                                        key = { "playlist_${it.playlist.id}" }
                                    ) { playlist ->
                                        PlaylistCardItem(
                                            playlistWithSongs = playlist,
                                            onOpen = { viewModel.openPlaylist(playlist.playlist.id) },
                                            onDelete = { viewModel.deletePlaylist(playlist) }
                                        )
                                    }
                                }
                            } else {
                                val selectedPlaylist = uiState.selectedPlaylist
                                if (uiState.activeTab == NavTab.PLAYLISTS && selectedPlaylist != null) {
                                    item(key = "playlist_detail_header") {
                                        PlaylistDetailHeader(
                                            playlistWithSongs = selectedPlaylist,
                                            onBack = viewModel::closePlaylist,
                                            onDeletePlaylist = { viewModel.deletePlaylist(selectedPlaylist) }
                                        )
                                    }
                                } else {
                                    item(key = "section_head") {
                                        val title = when (uiState.activeTab) {
                                            NavTab.FAVORITES -> stringResource(R.string.title_your_favorites)
                                            NavTab.SONGS -> stringResource(R.string.title_all_songs)
                                            else -> stringResource(R.string.title_your_library)
                                        }
                                        val count = uiState.visibleSongs.size
                                        SectionHeadingRow(
                                            title = title,
                                            countLabel = if (count == 1) "1 song" else "$count songs"
                                        )
                                    }
                                }

                                if (uiState.activeTab == NavTab.HOME || uiState.activeTab == NavTab.SONGS) {
                                    item(key = "filter_tabs") {
                                        FilterTabsRow(
                                            selectedFilter = uiState.libraryFilter,
                                            onSelectFilter = viewModel::selectFilter
                                        )
                                    }
                                }

                                item(key = "toolbar") {
                                    LibraryToolbar(
                                        onShuffle = viewModel::shuffleAndPlay,
                                        onPlayAll = viewModel::playAll,
                                        onCreatePlaylist = viewModel::openCreatePlaylistDialog
                                    )
                                }

                                if (uiState.visibleSongs.isEmpty()) {
                                    item(key = "songs_empty") {
                                        val isFilteredEmpty = uiState.allSongs.isNotEmpty()
                                        val (emptyTitle, emptySubtitle) = when {
                                            uiState.activeTab == NavTab.FAVORITES && uiState.searchQuery.isBlank() -> {
                                                stringResource(R.string.empty_favorites_title) to
                                                    stringResource(R.string.empty_favorites_subtitle)
                                            }
                                            isFilteredEmpty -> {
                                                stringResource(R.string.empty_search_title) to
                                                    stringResource(R.string.empty_search_subtitle)
                                            }
                                            else -> {
                                                stringResource(R.string.empty_library_title) to
                                                    stringResource(R.string.empty_library_subtitle)
                                            }
                                        }
                                        VioletEmptyState(
                                            title = emptyTitle,
                                            subtitle = emptySubtitle,
                                            showAddButton = uiState.allSongs.isEmpty(),
                                            onAddMusicClick = openAudioPicker
                                        )
                                    }
                                } else {
                                    items(
                                        items = uiState.visibleSongs,
                                        key = { "song_${it.id}" }
                                    ) { song ->
                                        val isCurrent = uiState.currentSong?.id == song.id
                                        SongRowItem(
                                            song = song,
                                            isCurrent = isCurrent,
                                            isPlaying = uiState.playerState.isPlaying,
                                            isInsidePlaylist = uiState.activeTab == NavTab.PLAYLISTS && selectedPlaylist != null,
                                            onPlay = { viewModel.playSong(song, uiState.visibleSongs) },
                                            onToggleFavorite = { viewModel.toggleFavorite(song) },
                                            onAddToPlaylist = { viewModel.openPlaylistPickerForSong(song) },
                                            onRemoveFromPlaylist = {
                                                selectedPlaylist?.let {
                                                    viewModel.removeSongFromPlaylist(it.playlist.id, song)
                                                }
                                            },
                                            onRemoveFromLibrary = { viewModel.deleteSong(song) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DockedPlayerBar(
                currentSong = uiState.currentSong,
                playerState = uiState.playerState,
                settings = uiState.settings,
                isCompact = isCompact,
                onTogglePlay = viewModel::togglePlayPause,
                onPrevious = viewModel::previousSong,
                onNext = viewModel::nextSong,
                onToggleShuffle = viewModel::toggleShuffle,
                onToggleRepeat = viewModel::toggleRepeat,
                onSeek = viewModel::seekTo,
                onVolumeChange = viewModel::setVolume,
                onToggleFavorite = viewModel::toggleFavoriteCurrent,
                onExpandPlayer = viewModel::openNowPlaying
            )

            if (isCompact) {
                VioletMobileBottomBar(
                    activeTab = uiState.activeTab,
                    onSelectTab = viewModel::selectTab
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 8.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = ElevatedPlum,
                contentColor = TextPrimary
            )
        }
    }

    val currentSong = uiState.currentSong
    if (uiState.showNowPlayingSheet && currentSong != null) {
        NowPlayingModalSheet(
            song = currentSong,
            playerState = uiState.playerState,
            settings = uiState.settings,
            onDismiss = viewModel::closeNowPlaying,
            onTogglePlay = viewModel::togglePlayPause,
            onPrevious = viewModel::previousSong,
            onNext = viewModel::nextSong,
            onSeek = viewModel::seekTo,
            onToggleShuffle = viewModel::toggleShuffle,
            onToggleRepeat = viewModel::toggleRepeat,
            onToggleFavorite = viewModel::toggleFavoriteCurrent,
            onVolumeChange = viewModel::setVolume,
            onOpenSettings = {
                viewModel.closeNowPlaying()
                viewModel.openSettings()
            }
        )
    }

    if (uiState.showSettingsSheet) {
        SettingsModalSheet(
            settings = uiState.settings,
            onDismiss = viewModel::closeSettings,
            onRepeatChange = viewModel::setRepeatEnabled,
            onAutoplayChange = viewModel::setAutoplayNext,
            onShuffleChange = { enabled ->
                if (enabled != uiState.settings.shuffleEnabled) {
                    viewModel.toggleShuffle()
                }
            },
            onVolumeChange = viewModel::setVolume
        )
    }

    if (uiState.showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            hasSongs = uiState.allSongs.isNotEmpty(),
            onDismiss = viewModel::closeCreatePlaylistDialog,
            onCreate = viewModel::createPlaylist
        )
    }

    val pendingSong = uiState.songForPlaylistPicker
    if (pendingSong != null) {
        AddToPlaylistDialog(
            song = pendingSong,
            playlists = uiState.playlists,
            onDismiss = viewModel::closePlaylistPickerForSong,
            onSelectPlaylist = { playlistId ->
                viewModel.addSongToPlaylist(playlistId, pendingSong)
            },
            onCreateNewPlaylist = {
                viewModel.closePlaylistPickerForSong()
                viewModel.openCreatePlaylistDialog()
            }
        )
    }
}

@Composable
private fun SectionHeadingRow(
    title: String,
    countLabel: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = countLabel,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
