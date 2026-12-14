package com.aether.player.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aether.player.ui.theme.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_preferences")

class ThemePreferencesManager(private val context: Context) {

    private object Keys {
        val APP_THEME = stringPreferencesKey("app_theme")
        val CUSTOM_ACCENT = intPreferencesKey("custom_accent_color")
        val LAST_PLAYED_URI = stringPreferencesKey("last_played_uri")
        val LAST_PLAYBACK_POS = stringPreferencesKey("last_playback_pos")
    }

    val selectedTheme: Flow<AppTheme> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.APP_THEME] ?: AppTheme.MIDNIGHT_GLASS.name
        try {
            AppTheme.valueOf(themeName)
        } catch (e: Exception) {
            AppTheme.MIDNIGHT_GLASS
        }
    }

    val customAccentColor: Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[Keys.CUSTOM_ACCENT]
    }

    suspend fun setTheme(theme: AppTheme) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_THEME] = theme.name
        }
    }

    suspend fun setCustomAccent(accentColorHex: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_ACCENT] = accentColorHex
        }
    }
}
