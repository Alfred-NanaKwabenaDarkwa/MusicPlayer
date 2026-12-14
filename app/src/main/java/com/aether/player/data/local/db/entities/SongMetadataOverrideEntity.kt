package com.aether.player.data.local.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "song_metadata_overrides")
data class SongMetadataOverrideEntity(
    @PrimaryKey val songUri: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String = "Music"
)
