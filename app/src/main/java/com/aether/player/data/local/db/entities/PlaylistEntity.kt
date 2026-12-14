package com.aether.player.data.local.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_song_cross_ref", primaryKeys = ["playlistId", "songUri", "position"])
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songUri: String,
    val position: Int
)

@Entity(tableName = "song_stats")
data class SongStatsEntity(
    @PrimaryKey val songUri: String,
    val playCount: Int = 0,
    val lastPlayed: Long = 0L
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val songUri: String,
    val addedAt: Long = System.currentTimeMillis()
)
