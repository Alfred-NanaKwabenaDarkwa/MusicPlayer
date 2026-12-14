package com.aether.player.data

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("aether_prefs", Context.MODE_PRIVATE)

    fun saveLastPlayed(uri: String) {
        prefs.edit().putString("last_played_uri", uri).apply()
    }

    fun getLastPlayed(): String? {
        return prefs.getString("last_played_uri", null)
    }

    fun savePlaybackPosition(position: Long) {
        prefs.edit().putLong("last_playback_position", position).apply()
    }

    fun getPlaybackPosition(): Long {
        return prefs.getLong("last_playback_position", 0L)
    }
}
