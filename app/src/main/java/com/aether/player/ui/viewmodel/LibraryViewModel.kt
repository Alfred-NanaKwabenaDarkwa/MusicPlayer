package com.aether.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.aether.player.data.model.Album
import com.aether.player.data.model.Artist
import com.aether.player.data.model.Folder
import com.aether.player.data.model.Song
import com.aether.player.data.model.SortBy
import com.aether.player.data.model.SortOrder
import com.aether.player.data.repository.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LibraryTab {
    SONGS,
    ARTISTS,
    ALBUMS,
    PLAYLISTS,
    FOLDERS,
    GENRES
}

class LibraryViewModel : ViewModel() {
    private val _selectedTab = MutableStateFlow(LibraryTab.SONGS)
    val selectedTab: StateFlow<LibraryTab> = _selectedTab.asStateFlow()

    private val _sortBy = MutableStateFlow(SortBy.TITLE)
    val sortBy: StateFlow<SortBy> = _sortBy.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.ASCENDING)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _selectedArtist = MutableStateFlow<Artist?>(null)
    val selectedArtist: StateFlow<Artist?> = _selectedArtist.asStateFlow()

    private val _selectedAlbum = MutableStateFlow<Album?>(null)
    val selectedAlbum: StateFlow<Album?> = _selectedAlbum.asStateFlow()

    private val _selectedFolder = MutableStateFlow<Folder?>(null)
    val selectedFolder: StateFlow<Folder?> = _selectedFolder.asStateFlow()

    fun selectTab(tab: LibraryTab) {
        _selectedTab.value = tab
    }

    fun setSortBy(sortBy: SortBy) {
        _sortBy.value = sortBy
    }

    fun toggleSortOrder() {
        _sortOrder.value = if (_sortOrder.value == SortOrder.ASCENDING) SortOrder.DESCENDING else SortOrder.ASCENDING
    }

    fun selectArtist(artist: Artist?) {
        _selectedArtist.value = artist
    }

    fun selectAlbum(album: Album?) {
        _selectedAlbum.value = album
    }

    fun selectFolder(folder: Folder?) {
        _selectedFolder.value = folder
    }

    fun getSortedSongs(songs: List<Song>, repository: MusicRepository): List<Song> {
        return repository.sortSongs(songs, _sortBy.value, _sortOrder.value)
    }
}
