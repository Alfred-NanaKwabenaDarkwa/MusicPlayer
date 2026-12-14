package com.aether.player.data

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import com.aether.player.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

typealias LocalAudioItem = Song

class LocalMediaScanner(private val context: Context) {

    suspend fun getLocalAudioFiles(): List<Song> = withContext(Dispatchers.IO) {
        val audioItems = mutableListOf<Song>()

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.DATA
        ).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Audio.Media.RELATIVE_PATH)
            }
        }.toTypedArray()

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        try {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                val durCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val dateCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                val trackCol = cursor.getColumnIndex(MediaStore.Audio.Media.TRACK)
                val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                val relativePathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                } else -1

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val rawTitle = if (titleCol != -1) cursor.getString(titleCol) else null
                    val rawArtist = if (artistCol != -1) cursor.getString(artistCol) else null
                    val rawAlbum = if (albumCol != -1) cursor.getString(albumCol) else null
                    val albumId = if (albumIdCol != -1) cursor.getLong(albumIdCol) else -1L
                    val duration = if (durCol != -1) cursor.getLong(durCol) else 0L
                    val dateAdded = if (dateCol != -1) cursor.getLong(dateCol) else 0L
                    val trackNumber = if (trackCol != -1) cursor.getInt(trackCol) else 0
                    val filePath = if (dataCol != -1) cursor.getString(dataCol) ?: "" else ""

                    val folderName = if (relativePathCol != -1 && relativePathCol < cursor.columnCount) {
                        val relPath = cursor.getString(relativePathCol)
                        relPath?.trimEnd('/')?.substringAfterLast('/')?.ifBlank { "Root" } ?: "Internal"
                    } else if (filePath.isNotBlank()) {
                        File(filePath).parentFile?.name ?: "Internal"
                    } else {
                        "Music"
                    }

                    val title = if (!rawTitle.isNullOrBlankOrUnknown()) rawTitle!! else {
                        if (filePath.isNotBlank()) File(filePath).nameWithoutExtension else "Track $id"
                    }

                    val artist = if (rawArtist != null && rawArtist != "<unknown>" && rawArtist.isNotBlank()) rawArtist else "Unknown Artist"
                    val album = if (rawAlbum != null && rawAlbum != "<unknown>" && rawAlbum.isNotBlank()) rawAlbum else "Unknown Album"

                    val uri = ContentUris.withAppendedId(collection, id).toString()

                    audioItems.add(
                        Song(
                            id = id,
                            title = title,
                            artist = artist,
                            album = album,
                            albumId = albumId,
                            uri = uri,
                            duration = duration,
                            dateAdded = dateAdded,
                            folderPath = folderName,
                            genre = "Music",
                            trackNumber = trackNumber
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("LocalMediaScanner", "Error querying MediaStore", e)
        }

        audioItems
    }

    private fun String?.isNullOrBlankOrUnknown(): Boolean {
        return this == null || this.isBlank() || this.equals("<unknown>", ignoreCase = true)
    }
}
