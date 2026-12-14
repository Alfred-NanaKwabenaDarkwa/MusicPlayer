package com.aether.player

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.aether.player.data.model.Album
import com.aether.player.data.model.Artist
import com.aether.player.data.model.Folder
import com.aether.player.data.model.Playlist
import com.aether.player.data.model.Song
import com.aether.player.ui.components.AddToPlaylistDialog
import com.aether.player.ui.components.CreatePlaylistDialog
import com.aether.player.ui.components.EditSongDetailsDialog
import com.aether.player.ui.components.GlassBottomNavigation
import com.aether.player.ui.components.MiniPlayer
import com.aether.player.ui.components.NavDestination
import com.aether.player.ui.components.QueueSheet
import com.aether.player.ui.screens.AlbumDetailScreen
import com.aether.player.ui.screens.ArtistDetailScreen
import com.aether.player.ui.screens.FolderDetailScreen
import com.aether.player.ui.screens.HomeDashboard
import com.aether.player.ui.screens.LibraryScreen
import com.aether.player.ui.screens.NowPlayingScreen
import com.aether.player.ui.screens.PlaylistDetailScreen
import com.aether.player.ui.screens.PlaylistsScreen
import com.aether.player.ui.screens.SearchScreen
import com.aether.player.ui.screens.SettingsScreen
import com.aether.player.ui.theme.AetherPlayerTheme
import com.aether.player.ui.theme.LocalThemePalette
import com.aether.player.ui.viewmodel.LibraryViewModel
import com.aether.player.ui.viewmodel.MainViewModel
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    LIBRARY,
    PLAYLISTS,
    SEARCH,
    SETTINGS,
    NOW_PLAYING,
    ARTIST_DETAIL,
    ALBUM_DETAIL,
    PLAYLIST_DETAIL,
    FOLDER_DETAIL
}

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    private val libraryViewModel: LibraryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val appTheme by mainViewModel.appTheme.collectAsState()
            val customAccentHex by mainViewModel.customAccentHex.collectAsState()

            AetherPlayerTheme(appTheme = appTheme, customAccentHex = customAccentHex) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = LocalThemePalette.current.backgroundBrush.let { androidx.compose.ui.graphics.Color.Transparent }
                ) {
                    val playbackState by mainViewModel.playbackController.playbackState.collectAsState()
                    val allSongs by mainViewModel.allSongs.collectAsState()
                    val recentlyPlayed by mainViewModel.recentlyPlayed.collectAsState()
                    val mostPlayed by mainViewModel.mostPlayed.collectAsState()
                    val recentlyAdded by mainViewModel.recentlyAdded.collectAsState()
                    val playlists by mainViewModel.playlists.collectAsState()
                    val favorites by mainViewModel.favorites.collectAsState()
                    val favoriteUris = remember(favorites) { favorites.map { it.uri }.toSet() }

                    val selectedTab by libraryViewModel.selectedTab.collectAsState()
                    val sortBy by libraryViewModel.sortBy.collectAsState()
                    val sortOrder by libraryViewModel.sortOrder.collectAsState()
                    val selectedArtist by libraryViewModel.selectedArtist.collectAsState()
                    val selectedAlbum by libraryViewModel.selectedAlbum.collectAsState()
                    val selectedFolder by libraryViewModel.selectedFolder.collectAsState()

                    var currentScreen by remember { mutableStateOf(Screen.HOME) }
                    var selectedPlaylist by remember { mutableStateOf<Playlist?>(null) }
                    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
                    var songToAddToPlaylist by remember { mutableStateOf<Song?>(null) }
                    var songToEditDetails by remember { mutableStateOf<Song?>(null) }
                    var showQueueSheet by remember { mutableStateOf(false) }

                    val hazeState = remember { HazeState() }

                    val permissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestMultiplePermissions()
                    ) { permissions ->
                        if (permissions.values.all { it }) {
                            mainViewModel.scanMedia()
                        }
                    }

                    LaunchedEffect(Unit) {
                        val permissions = mutableListOf<String>()
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
                            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
                        }

                        val toRequest = permissions.filter {
                            ContextCompat.checkSelfPermission(this@MainActivity, it) != PackageManager.PERMISSION_GRANTED
                        }.toTypedArray()

                        if (toRequest.isEmpty()) {
                            mainViewModel.scanMedia()
                        } else {
                            permissionLauncher.launch(toRequest)
                        }
                    }

                    fun playTrack(song: Song, queue: List<Song>) {
                        val mediaItems = queue.map { it.toMediaItem() }
                        val index = queue.indexOf(song).coerceAtLeast(0)
                        mainViewModel.playbackController.playMediaQueue(mediaItems, index)
                    }

                    fun playNextTrack(song: Song) {
                        mainViewModel.playbackController.addNext(song.toMediaItem())
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        // Main Screen View Navigation
                        when (currentScreen) {
                            Screen.HOME -> {
                                HomeDashboard(
                                    localMedia = allSongs,
                                    recentlyPlayed = recentlyPlayed,
                                    mostPlayed = mostPlayed,
                                    recentlyAdded = recentlyAdded,
                                    favorites = favorites,
                                    onTrackSelect = { song, list -> playTrack(song, list) },
                                    onSearchClick = { currentScreen = Screen.SEARCH },
                                    onSettingsClick = { currentScreen = Screen.SETTINGS },
                                    onScanClick = { mainViewModel.scanMedia() },
                                    hazeState = hazeState
                                )
                            }

                            Screen.LIBRARY -> {
                                LibraryScreen(
                                    songs = allSongs,
                                    selectedTab = selectedTab,
                                    sortBy = sortBy,
                                    sortOrder = sortOrder,
                                    onTabSelected = { libraryViewModel.selectTab(it) },
                                    onSortByChanged = { libraryViewModel.setSortBy(it) },
                                    onToggleSortOrder = { libraryViewModel.toggleSortOrder() },
                                    onTrackSelect = { song, list -> playTrack(song, list) },
                                    onArtistSelect = { artist ->
                                        libraryViewModel.selectArtist(artist)
                                        currentScreen = Screen.ARTIST_DETAIL
                                    },
                                    onAlbumSelect = { album ->
                                        libraryViewModel.selectAlbum(album)
                                        currentScreen = Screen.ALBUM_DETAIL
                                    },
                                    onPlaylistSelect = { playlist ->
                                        selectedPlaylist = playlist
                                        currentScreen = Screen.PLAYLIST_DETAIL
                                    },
                                    onFolderSelect = { folder ->
                                        libraryViewModel.selectFolder(folder)
                                        currentScreen = Screen.FOLDER_DETAIL
                                    },
                                    onCreatePlaylist = { showCreatePlaylistDialog = true },
                                    onToggleFavorite = { song ->
                                        lifecycleScope.launch { mainViewModel.repository.toggleFavorite(song.uri) }
                                    },
                                    onAddToPlaylist = { song -> songToAddToPlaylist = song },
                                    onPlayNext = { song -> playNextTrack(song) },
                                    onEditDetails = { song -> songToEditDetails = song },
                                    favoriteUris = favoriteUris,
                                    repository = mainViewModel.repository,
                                    hazeState = hazeState
                                )
                            }

                            Screen.PLAYLISTS -> {
                                PlaylistsScreen(
                                    userPlaylists = playlists,
                                    favorites = favorites,
                                    recentlyPlayed = recentlyPlayed,
                                    mostPlayed = mostPlayed,
                                    recentlyAdded = recentlyAdded,
                                    onCreatePlaylist = { showCreatePlaylistDialog = true },
                                    onPlaylistSelect = { playlist ->
                                        selectedPlaylist = playlist
                                        currentScreen = Screen.PLAYLIST_DETAIL
                                    },
                                    onSmartCollectionSelect = { name, songs ->
                                        selectedPlaylist = Playlist(id = -1, name = name, createdAt = 0L, songs = songs)
                                        currentScreen = Screen.PLAYLIST_DETAIL
                                    },
                                    hazeState = hazeState
                                )
                            }

                            Screen.SEARCH -> {
                                BackHandler { currentScreen = Screen.HOME }
                                SearchScreen(
                                    songs = allSongs,
                                    repository = mainViewModel.repository,
                                    onBackClick = { currentScreen = Screen.HOME },
                                    onTrackSelect = { song, list -> playTrack(song, list) },
                                    onArtistSelect = { artist ->
                                        libraryViewModel.selectArtist(artist)
                                        currentScreen = Screen.ARTIST_DETAIL
                                    },
                                    onAlbumSelect = { album ->
                                        libraryViewModel.selectAlbum(album)
                                        currentScreen = Screen.ALBUM_DETAIL
                                    },
                                    onPlaylistSelect = { playlist ->
                                        selectedPlaylist = playlist
                                        currentScreen = Screen.PLAYLIST_DETAIL
                                    },
                                    onToggleFavorite = { song ->
                                        lifecycleScope.launch { mainViewModel.repository.toggleFavorite(song.uri) }
                                    },
                                    onAddToPlaylist = { song -> songToAddToPlaylist = song },
                                    onPlayNext = { song -> playNextTrack(song) },
                                    onEditDetails = { song -> songToEditDetails = song },
                                    favoriteUris = favoriteUris
                                )
                            }

                            Screen.SETTINGS -> {
                                BackHandler { currentScreen = Screen.HOME }
                                SettingsScreen(
                                    currentTheme = appTheme,
                                    onThemeSelect = { mainViewModel.setTheme(it) },
                                    onCustomAccentSelect = { mainViewModel.setCustomAccent(it) },
                                    onScanClick = { mainViewModel.scanMedia() },
                                    songCount = allSongs.size,
                                    onBackClick = { currentScreen = Screen.HOME },
                                    hazeState = hazeState
                                )
                            }

                            Screen.NOW_PLAYING -> {
                                BackHandler { currentScreen = Screen.HOME }
                                val currentUri = playbackState.currentMediaItem?.localConfiguration?.uri?.toString()
                                val isCurrentFav = currentUri != null && favoriteUris.contains(currentUri)

                                NowPlayingScreen(
                                    playbackState = playbackState,
                                    isFavorite = isCurrentFav,
                                    onToggleFavorite = {
                                        if (currentUri != null) {
                                            lifecycleScope.launch { mainViewModel.repository.toggleFavorite(currentUri) }
                                        }
                                    },
                                    onAddToPlaylist = {
                                        val currentSong = allSongs.find { it.uri == currentUri }
                                        if (currentSong != null) {
                                            songToAddToPlaylist = currentSong
                                        }
                                    },
                                    onEditDetails = {
                                        val currentSong = allSongs.find { it.uri == currentUri }
                                        if (currentSong != null) {
                                            songToEditDetails = currentSong
                                        }
                                    },
                                    onOpenQueue = { showQueueSheet = true },
                                    onPlayPauseClick = {
                                        if (playbackState.isPlaying) mainViewModel.playbackController.pause()
                                        else mainViewModel.playbackController.play()
                                    },
                                    onSeek = { pos -> mainViewModel.playbackController.seekTo(pos) },
                                    onSkipNext = { mainViewModel.playbackController.skipToNext() },
                                    onSkipPrevious = { mainViewModel.playbackController.skipToPrevious() },
                                    onRepeatToggle = { mode -> mainViewModel.playbackController.setRepeatMode(mode) },
                                    onShuffleToggle = { shuffle -> mainViewModel.playbackController.setShuffleModeEnabled(shuffle) },
                                    onBackClick = { currentScreen = Screen.HOME },
                                    hazeState = hazeState
                                )
                            }

                            Screen.ARTIST_DETAIL -> {
                                BackHandler { currentScreen = Screen.LIBRARY }
                                selectedArtist?.let { artist ->
                                    ArtistDetailScreen(
                                        artist = artist,
                                        onBackClick = { currentScreen = Screen.LIBRARY },
                                        onTrackSelect = { song, list -> playTrack(song, list) },
                                        onAlbumSelect = { album ->
                                            libraryViewModel.selectAlbum(album)
                                            currentScreen = Screen.ALBUM_DETAIL
                                        },
                                        onToggleFavorite = { song ->
                                            lifecycleScope.launch { mainViewModel.repository.toggleFavorite(song.uri) }
                                        },
                                        onAddToPlaylist = { song -> songToAddToPlaylist = song },
                                        onPlayNext = { song -> playNextTrack(song) },
                                        onEditDetails = { song -> songToEditDetails = song },
                                        favoriteUris = favoriteUris,
                                        hazeState = hazeState
                                    )
                                }
                            }

                            Screen.ALBUM_DETAIL -> {
                                BackHandler { currentScreen = Screen.LIBRARY }
                                selectedAlbum?.let { album ->
                                    AlbumDetailScreen(
                                        album = album,
                                        onBackClick = { currentScreen = Screen.LIBRARY },
                                        onTrackSelect = { song, list -> playTrack(song, list) },
                                        onToggleFavorite = { song ->
                                            lifecycleScope.launch { mainViewModel.repository.toggleFavorite(song.uri) }
                                        },
                                        onAddToPlaylist = { song -> songToAddToPlaylist = song },
                                        onPlayNext = { song -> playNextTrack(song) },
                                        onEditDetails = { song -> songToEditDetails = song },
                                        favoriteUris = favoriteUris,
                                        hazeState = hazeState
                                    )
                                }
                            }

                            Screen.PLAYLIST_DETAIL -> {
                                BackHandler { currentScreen = Screen.PLAYLISTS }
                                selectedPlaylist?.let { playlist ->
                                    PlaylistDetailScreen(
                                        playlist = playlist,
                                        onBackClick = { currentScreen = Screen.PLAYLISTS },
                                        onDeletePlaylist = {
                                            if (playlist.id > 0) {
                                                lifecycleScope.launch {
                                                    mainViewModel.repository.deletePlaylist(playlist.id)
                                                    currentScreen = Screen.PLAYLISTS
                                                }
                                            }
                                        },
                                        onTrackSelect = { song, list -> playTrack(song, list) },
                                        onRemoveFromPlaylist = { song ->
                                            if (playlist.id > 0) {
                                                lifecycleScope.launch {
                                                    mainViewModel.repository.removeSongFromPlaylist(playlist.id, song.uri)
                                                }
                                            }
                                        },
                                        onToggleFavorite = { song ->
                                            lifecycleScope.launch { mainViewModel.repository.toggleFavorite(song.uri) }
                                        },
                                        onAddToPlaylist = { song -> songToAddToPlaylist = song },
                                        onPlayNext = { song -> playNextTrack(song) },
                                        onEditDetails = { song -> songToEditDetails = song },
                                        favoriteUris = favoriteUris,
                                        hazeState = hazeState
                                    )
                                }
                            }

                            Screen.FOLDER_DETAIL -> {
                                BackHandler { currentScreen = Screen.LIBRARY }
                                selectedFolder?.let { folder ->
                                    FolderDetailScreen(
                                        folder = folder,
                                        onBackClick = { currentScreen = Screen.LIBRARY },
                                        onTrackSelect = { song, list -> playTrack(song, list) },
                                        onToggleFavorite = { song ->
                                            lifecycleScope.launch { mainViewModel.repository.toggleFavorite(song.uri) }
                                        },
                                        onAddToPlaylist = { song -> songToAddToPlaylist = song },
                                        onPlayNext = { song -> playNextTrack(song) },
                                        onEditDetails = { song -> songToEditDetails = song },
                                        favoriteUris = favoriteUris,
                                        hazeState = hazeState
                                    )
                                }
                            }
                        }

                        // Floating MiniPlayer & Bottom Navigation (shown on primary tabs)
                        if (currentScreen in listOf(Screen.HOME, Screen.LIBRARY, Screen.PLAYLISTS)) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                            ) {
                                if (playbackState.currentMediaItem != null) {
                                    MiniPlayer(
                                        playbackState = playbackState,
                                        onPlayPauseClick = {
                                            if (playbackState.isPlaying) mainViewModel.playbackController.pause()
                                            else mainViewModel.playbackController.play()
                                        },
                                        onSkipNextClick = { mainViewModel.playbackController.skipToNext() },
                                        onMiniPlayerClick = { currentScreen = Screen.NOW_PLAYING },
                                        modifier = Modifier.padding(bottom = 8.dp),
                                        hazeState = hazeState
                                    )
                                }

                                val currentNavDest = when (currentScreen) {
                                    Screen.HOME -> NavDestination.HOME
                                    Screen.LIBRARY -> NavDestination.LIBRARY
                                    Screen.PLAYLISTS -> NavDestination.PLAYLISTS
                                    Screen.SEARCH -> NavDestination.SEARCH
                                    else -> NavDestination.HOME
                                }

                                GlassBottomNavigation(
                                    currentDestination = currentNavDest,
                                    onDestinationSelected = { dest ->
                                        currentScreen = when (dest) {
                                            NavDestination.HOME -> Screen.HOME
                                            NavDestination.LIBRARY -> Screen.LIBRARY
                                            NavDestination.PLAYLISTS -> Screen.PLAYLISTS
                                            NavDestination.SEARCH -> Screen.SEARCH
                                        }
                                    },
                                    hazeState = hazeState
                                )
                            }
                        }
                    }

                    // Dialogs & Modal Sheets
                    if (showCreatePlaylistDialog) {
                        CreatePlaylistDialog(
                            onDismiss = { showCreatePlaylistDialog = false },
                            onCreate = { name ->
                                lifecycleScope.launch {
                                    mainViewModel.repository.createPlaylist(name)
                                    showCreatePlaylistDialog = false
                                }
                            }
                        )
                    }

                    if (songToAddToPlaylist != null) {
                        AddToPlaylistDialog(
                            playlists = playlists,
                            onDismiss = { songToAddToPlaylist = null },
                            onSelectPlaylist = { playlist ->
                                val song = songToAddToPlaylist
                                if (song != null) {
                                    lifecycleScope.launch {
                                        mainViewModel.repository.addSongToPlaylist(playlist.id, song.uri)
                                        songToAddToPlaylist = null
                                    }
                                }
                            },
                            onCreateNewPlaylist = {
                                songToAddToPlaylist = null
                                showCreatePlaylistDialog = true
                            }
                        )
                    }

                    if (songToEditDetails != null) {
                        val targetSong = songToEditDetails!!
                        EditSongDetailsDialog(
                            song = targetSong,
                            onDismiss = { songToEditDetails = null },
                            onSave = { newTitle, newArtist, newAlbum, newGenre ->
                                lifecycleScope.launch {
                                    mainViewModel.repository.updateSongMetadata(
                                        songUri = targetSong.uri,
                                        title = newTitle,
                                        artist = newArtist,
                                        album = newAlbum,
                                        genre = newGenre
                                    )
                                    songToEditDetails = null
                                }
                            }
                        )
                    }

                    if (showQueueSheet) {
                        QueueSheet(
                            playbackState = playbackState,
                            onDismiss = { showQueueSheet = false },
                            onSelectQueueIndex = { index ->
                                mainViewModel.playbackController.playQueueIndex(index)
                            },
                            onRemoveQueueItem = { index ->
                                mainViewModel.playbackController.removeQueueItem(index)
                            },
                            onClearQueue = {
                                mainViewModel.playbackController.clearQueue()
                            }
                        )
                    }
                }
            }
        }
    }
}
