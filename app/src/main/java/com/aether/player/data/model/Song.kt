package com.aether.player.data.model

import android.content.ContentUris
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val uri: String,
    val duration: Long,
    val dateAdded: Long = 0L,
    val folderPath: String = "",
    val genre: String = "Unknown",
    val trackNumber: Int = 0
) {
    val albumArtUri: Uri
        get() = ContentUris.withAppendedId(
            Uri.parse("content://media/external/audio/albumart"),
            albumId
        )

    fun toMediaItem(): MediaItem {
        return MediaItem.Builder()
            .setUri(uri)
            .setMediaId(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkUri(albumArtUri)
                    .build()
            )
            .build()
    }
}

data class Album(
    val id: Long,
    val name: String,
    val artist: String,
    val songs: List<Song>
) {
    val artworkUri: Uri
        get() = songs.firstOrNull()?.albumArtUri ?: Uri.EMPTY
}

data class Artist(
    val name: String,
    val albums: List<Album>,
    val songs: List<Song>
)

data class Folder(
    val name: String,
    val path: String,
    val songs: List<Song>
)

data class Playlist(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val songs: List<Song>
)

enum class SortBy {
    TITLE,
    ARTIST,
    ALBUM,
    DURATION,
    DATE_ADDED,
    LAST_PLAYED,
    PLAY_COUNT
}

enum class SortOrder {
    ASCENDING,
    DESCENDING
}
