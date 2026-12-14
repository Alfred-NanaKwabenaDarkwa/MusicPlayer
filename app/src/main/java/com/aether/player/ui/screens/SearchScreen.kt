package com.aether.player.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.player.data.model.Album
import com.aether.player.data.model.Artist
import com.aether.player.data.model.Playlist
import com.aether.player.data.model.Song
import com.aether.player.data.repository.MusicRepository
import com.aether.player.ui.components.GlassCard
import com.aether.player.ui.components.GlassChip
import com.aether.player.ui.components.LibraryItemRow
import com.aether.player.ui.theme.LocalThemePalette

enum class SearchCategory {
    ALL,
    SONGS,
    ARTISTS,
    ALBUMS,
    PLAYLISTS
}

@Composable
fun SearchScreen(
    songs: List<Song>,
    repository: MusicRepository,
    onBackClick: () -> Unit,
    onTrackSelect: (Song, List<Song>) -> Unit,
    onArtistSelect: (Artist) -> Unit,
    onAlbumSelect: (Album) -> Unit,
    onPlaylistSelect: (Playlist) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onEditDetails: (Song) -> Unit,
    favoriteUris: Set<String>
) {
    val palette = LocalThemePalette.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(SearchCategory.ALL) }

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val filteredSongs = remember(query, songs) {
        if (query.isBlank()) emptyList()
        else {
            val q = query.lowercase().trim()
            songs.filter { it.title.lowercase().contains(q) || it.artist.lowercase().contains(q) || it.album.lowercase().contains(q) }
        }
    }

    val filteredArtists = remember(query, songs) {
        if (query.isBlank()) emptyList()
        else {
            val q = query.lowercase().trim()
            repository.getArtists(songs).filter { it.name.lowercase().contains(q) }
        }
    }

    val filteredAlbums = remember(query, songs) {
        if (query.isBlank()) emptyList()
        else {
            val q = query.lowercase().trim()
            repository.getAlbums(songs).filter { it.name.lowercase().contains(q) || it.artist.lowercase().contains(q) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundBrush)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Search Input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.textPrimary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search songs, artists, albums...", color = palette.textSecondary) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accentColor)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear", tint = palette.textSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.surfaceColor,
                        unfocusedContainerColor = palette.surfaceColor,
                        focusedBorderColor = palette.accentColor,
                        unfocusedBorderColor = palette.borderColor,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    }),
                    modifier = Modifier.weight(1f)
                )
            }

            if (query.isNotBlank()) {
                // Category Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    items(SearchCategory.values()) { category ->
                        GlassChip(
                            text = category.name.lowercase().replaceFirstChar { it.uppercase() },
                            isSelected = category == selectedCategory,
                            onClick = { selectedCategory = category }
                        )
                    }
                }
            }

            if (query.isBlank()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.textSecondary.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Search your offline library",
                            color = palette.textSecondary,
                            fontSize = 16.sp
                        )
                    }
                }
            } else if (filteredSongs.isEmpty() && filteredArtists.isEmpty() && filteredAlbums.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No results found for \"$query\"",
                        color = palette.textSecondary,
                        fontSize = 16.sp
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if ((selectedCategory == SearchCategory.ALL || selectedCategory == SearchCategory.ARTISTS) && filteredArtists.isNotEmpty()) {
                        item {
                            Text("Artists", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        items(filteredArtists, key = { "art_${it.name}" }) { artist ->
                            GlassCard(
                                modifier = Modifier.fillMaxWidth().height(64.dp),
                                onClick = { onArtistSelect(artist) },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = palette.accentColor)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(artist.name, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if ((selectedCategory == SearchCategory.ALL || selectedCategory == SearchCategory.ALBUMS) && filteredAlbums.isNotEmpty()) {
                        item {
                            Text("Albums", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        items(filteredAlbums, key = { "alb_${it.name}" }) { album ->
                            GlassCard(
                                modifier = Modifier.fillMaxWidth().height(64.dp),
                                onClick = { onAlbumSelect(album) },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(album.name, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(album.artist, color = palette.textSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    if ((selectedCategory == SearchCategory.ALL || selectedCategory == SearchCategory.SONGS) && filteredSongs.isNotEmpty()) {
                        item {
                            Text("Songs", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        items(filteredSongs, key = { "sng_${it.id}" }) { song ->
                            LibraryItemRow(
                                item = song,
                                onClick = { onTrackSelect(song, filteredSongs) },
                                isFavorite = favoriteUris.contains(song.uri),
                                onToggleFavorite = { onToggleFavorite(song) },
                                onAddToPlaylist = { onAddToPlaylist(song) },
                                onPlayNext = { onPlayNext(song) },
                                onEditDetails = { onEditDetails(song) }
                            )
                        }
                    }
                }
            }
        }
    }
}
