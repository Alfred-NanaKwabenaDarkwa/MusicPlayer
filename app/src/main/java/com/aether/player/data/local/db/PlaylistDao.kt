package com.aether.player.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.aether.player.data.local.db.entities.PlaylistEntity
import com.aether.player.data.local.db.entities.PlaylistSongCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :newName WHERE id = :playlistId")
    suspend fun renamePlaylist(playlistId: Long, newName: String)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("DELETE FROM playlist_song_cross_ref WHERE playlistId = :playlistId")
    suspend fun clearPlaylistSongs(playlistId: Long)

    @Query("DELETE FROM playlist_song_cross_ref WHERE playlistId = :playlistId AND songUri = :songUri")
    suspend fun removeSongFromPlaylist(playlistId: Long, songUri: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSong(crossRef: PlaylistSongCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSongs(crossRefs: List<PlaylistSongCrossRef>)

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlist_song_cross_ref")
    fun getAllCrossRefs(): Flow<List<PlaylistSongCrossRef>>

    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    suspend fun getPlaylistById(playlistId: Long): PlaylistEntity?

    @Query("SELECT songUri FROM playlist_song_cross_ref WHERE playlistId = :playlistId ORDER BY position ASC")
    fun getSongUrisForPlaylist(playlistId: Long): Flow<List<String>>

    @Query("SELECT songUri FROM playlist_song_cross_ref WHERE playlistId = :playlistId ORDER BY position ASC")
    suspend fun getSongUrisForPlaylistSync(playlistId: Long): List<String>

    @Transaction
    suspend fun setPlaylistSongs(playlistId: Long, songUris: List<String>) {
        clearPlaylistSongs(playlistId)
        val refs = songUris.mapIndexed { index, uri ->
            PlaylistSongCrossRef(playlistId, uri, index)
        }
        insertPlaylistSongs(refs)
    }

    @Transaction
    suspend fun addSongToPlaylist(playlistId: Long, songUri: String) {
        val currentUris = getSongUrisForPlaylistSync(playlistId)
        if (!currentUris.contains(songUri)) {
            val nextPos = currentUris.size
            insertPlaylistSong(PlaylistSongCrossRef(playlistId, songUri, nextPos))
        }
    }
}
