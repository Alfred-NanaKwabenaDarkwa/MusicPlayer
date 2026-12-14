package com.aether.player.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aether.player.data.local.preferences.ThemePreferencesManager
import com.aether.player.data.repository.MusicRepository
import com.aether.player.playback.PlaybackController
import com.aether.player.ui.theme.AppTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val repository = MusicRepository(application)
    val themePreferencesManager = ThemePreferencesManager(application)
    val playbackController = PlaybackController(application, repository)

    val appTheme: StateFlow<AppTheme> = themePreferencesManager.selectedTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppTheme.MIDNIGHT_GLASS
    )

    val customAccentHex: StateFlow<Int?> = themePreferencesManager.customAccentColor.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allSongs = repository.allSongs
    val isScanning = repository.isScanning

    val recentlyPlayed = repository.recentlyPlayedSongs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val mostPlayed = repository.mostPlayedSongs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val recentlyAdded = repository.recentlyAddedSongs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val playlists = repository.playlists.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favorites = repository.favoriteSongs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun scanMedia() {
        viewModelScope.launch {
            repository.scanLocalMedia()
        }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            themePreferencesManager.setTheme(theme)
        }
    }

    fun setCustomAccent(accentHex: Int) {
        viewModelScope.launch {
            themePreferencesManager.setCustomAccent(accentHex)
        }
    }

    override fun onCleared() {
        super.onCleared()
        playbackController.release()
    }
}
