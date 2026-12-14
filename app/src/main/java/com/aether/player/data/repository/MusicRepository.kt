package com.aether.player.data.repository

import android.content.Context
import com.aether.player.data.LocalMediaScanner
import com.aether.player.data.local.db.AppDatabase
import com.aether.player.data.local.db.entities.PlaylistEntity
import com.aether.player.data.local.db.entities.SongMetadataOverrideEntity
import com.aether.player.data.model.Album
import com.aether.player.data.model.Artist
import com.aether.player.data.model.Folder
import com.aether.player.data.model.Playlist
import com.aether.player.data.model.Song
import com.aether.player.data.model.SortBy
import com.aether.player.data.model.SortOrder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

class MusicRepository(context: Context) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val mediaScanner = LocalMediaScanner(context)
    private val db = AppDatabase.getDatabase(context)
    private val playlistDao = db.playlistDao()
    private val statsDao = db.playbackStatsDao()
    private val favoriteDao = db.favoriteDao()
    private val metadataDao = db.songMetadataDao()

    private val _rawSongs = MutableStateFlow<List<Song>>(emptyList())
    private val metadataOverrides = metadataDao.getAllOverrides()

    val allSongs: StateFlow<List<Song>> = combine(_rawSongs, metadataOverrides) { rawList, overrides ->
        val overrideMap = overrides.associateBy { it.songUri }
        rawList.map { song ->
            val override = overrideMap[song.uri]
            if (override != null) {
                song.copy(
                    title = override.title.ifBlank { song.title },
                    artist = override.artist.ifBlank { song.artist },
                    album = override.album.ifBlank { song.album },
                    genre = override.genre.ifBlank { song.genre }
                )
            } else {
                song
            }
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    suspend fun scanLocalMedia() = withContext(Dispatchers.IO) {
        _isScanning.value = true
        try {
            val songs = mediaScanner.getLocalAudioFiles()
            _rawSongs.value = songs
        } finally {
            _isScanning.value = false
        }
    }

    // Smart Collections
    val favoriteUris: Flow<List<String>> = favoriteDao.getAllFavorites()

    val favoriteSongs: Flow<List<Song>> = combine(allSongs, favoriteUris) { songs, favs ->
        val set = favs.toSet()
        songs.filter { set.contains(it.uri) }
    }

    val recentlyPlayedStats = statsDao.getRecentlyPlayed(50)
    val mostPlayedStats = statsDao.getMostPlayed(50)

    val recentlyPlayedSongs: Flow<List<Song>> = combine(allSongs, recentlyPlayedStats) { songs, stats ->
        val songMap = songs.associateBy { it.uri }
        stats.mapNotNull { songMap[it.songUri] }
    }

    val mostPlayedSongs: Flow<List<Song>> = combine(allSongs, mostPlayedStats) { songs, stats ->
        val songMap = songs.associateBy { it.uri }
        stats.mapNotNull { songMap[it.songUri] }
    }

    val recentlyAddedSongs: Flow<List<Song>> = allSongs.map { songs ->
        songs.sortedByDescending { it.dateAdded }
    }

    val playlists: Flow<List<Playlist>> = combine(
        allSongs,
        playlistDao.getAllPlaylists(),
        playlistDao.getAllCrossRefs()
    ) { songs, entities, crossRefs ->
        val songMap = songs.associateBy { it.uri }
        val refsByPlaylist = crossRefs.groupBy { it.playlistId }
        entities.map { entity ->
            val refs = refsByPlaylist[entity.id]?.sortedBy { it.position } ?: emptyList()
            val playlistSongs = refs.mapNotNull { songMap[it.songUri] }
            Playlist(
                id = entity.id,
                name = entity.name,
                createdAt = entity.createdAt,
                songs = playlistSongs
            )
        }
    }

    // Playlists Operations
    suspend fun createPlaylist(name: String): Long = withContext(Dispatchers.IO) {
        playlistDao.insertPlaylist(PlaylistEntity(name = name))
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) = withContext(Dispatchers.IO) {
        playlistDao.renamePlaylist(playlistId, newName)
    }

    suspend fun deletePlaylist(playlistId: Long) = withContext(Dispatchers.IO) {
        playlistDao.deletePlaylist(playlistId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songUri: String) = withContext(Dispatchers.IO) {
        playlistDao.addSongToPlaylist(playlistId, songUri)
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songUri: String) = withContext(Dispatchers.IO) {
        playlistDao.removeSongFromPlaylist(playlistId, songUri)
    }

    suspend fun setPlaylistSongs(playlistId: Long, songUris: List<String>) = withContext(Dispatchers.IO) {
        playlistDao.setPlaylistSongs(playlistId, songUris)
    }

    // Favorites Operations
    fun isFavorite(songUri: String): Flow<Boolean> = favoriteDao.isFavorite(songUri)

    suspend fun toggleFavorite(songUri: String) = withContext(Dispatchers.IO) {
        favoriteDao.toggleFavorite(songUri)
    }

    // Edit Song Metadata Operation
    suspend fun updateSongMetadata(songUri: String, title: String, artist: String, album: String, genre: String) = withContext(Dispatchers.IO) {
        metadataDao.insertOrUpdateOverride(
            SongMetadataOverrideEntity(
                songUri = songUri,
                title = title.trim(),
                artist = artist.trim(),
                album = album.trim(),
                genre = genre.trim()
            )
        )
    }

    // Stats Operations
    suspend fun logPlay(songUri: String) = withContext(Dispatchers.IO) {
        statsDao.logPlay(songUri)
    }

    // Grouping Helpers
    fun getAlbums(songs: List<Song> = allSongs.value): List<Album> {
        return songs.groupBy { it.album }
            .map { (albumName, albumSongs) ->
                val first = albumSongs.first()
                Album(
                    id = first.albumId,
                    name = albumName,
                    artist = first.artist,
                    songs = albumSongs
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    fun getArtists(songs: List<Song> = allSongs.value): List<Artist> {
        return songs.groupBy { it.artist }
            .map { (artistName, artistSongs) ->
                val artistAlbums = artistSongs.groupBy { it.album }
                    .map { (albumName, albumSongs) ->
                        val first = albumSongs.first()
                        Album(
                            id = first.albumId,
                            name = albumName,
                            artist = artistName,
                            songs = albumSongs
                        )
                    }
                Artist(
                    name = artistName,
                    albums = artistAlbums,
                    songs = artistSongs
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    fun getFolders(songs: List<Song> = allSongs.value): List<Folder> {
        return songs.groupBy { it.folderPath }
            .map { (folderName, folderSongs) ->
                Folder(
                    name = folderName,
                    path = folderName,
                    songs = folderSongs
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    fun getGenres(songs: List<Song> = allSongs.value): Map<String, List<Song>> {
        return songs.groupBy { it.genre }
    }

    // Sorting Helper
    fun sortSongs(songs: List<Song>, sortBy: SortBy, sortOrder: SortOrder): List<Song> {
        val comparator = when (sortBy) {
            SortBy.TITLE -> compareBy<Song> { it.title.lowercase() }
            SortBy.ARTIST -> compareBy<Song> { it.artist.lowercase() }
            SortBy.ALBUM -> compareBy<Song> { it.album.lowercase() }
            SortBy.DURATION -> compareBy<Song> { it.duration }
            SortBy.DATE_ADDED -> compareBy<Song> { it.dateAdded }
            SortBy.LAST_PLAYED -> compareBy<Song> { it.title.lowercase() }
            SortBy.PLAY_COUNT -> compareBy<Song> { it.title.lowercase() }
        }

        return if (sortOrder == SortOrder.ASCENDING) {
            songs.sortedWith(comparator)
        } else {
            songs.sortedWith(comparator.reversed())
        }
    }
}
