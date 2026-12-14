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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.aether.player.data.model.Album
import com.aether.player.data.model.Artist
import com.aether.player.data.model.Folder
import com.aether.player.data.model.Playlist
import com.aether.player.data.model.Song
import com.aether.player.data.model.SortBy
import com.aether.player.data.model.SortOrder
import com.aether.player.data.repository.MusicRepository
import com.aether.player.ui.components.GlassCard
import com.aether.player.ui.components.GlassChip
import com.aether.player.ui.components.LibraryItemRow
import com.aether.player.ui.theme.LocalThemePalette
import com.aether.player.ui.viewmodel.LibraryTab
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun LibraryScreen(
    songs: List<Song>,
    selectedTab: LibraryTab,
    sortBy: SortBy,
    sortOrder: SortOrder,
    onTabSelected: (LibraryTab) -> Unit,
    onSortByChanged: (SortBy) -> Unit,
    onToggleSortOrder: () -> Unit,
    onTrackSelect: (Song, List<Song>) -> Unit,
    onArtistSelect: (Artist) -> Unit,
    onAlbumSelect: (Album) -> Unit,
    onPlaylistSelect: (Playlist) -> Unit,
    onFolderSelect: (Folder) -> Unit,
    onCreatePlaylist: () -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onEditDetails: (Song) -> Unit,
    favoriteUris: Set<String>,
    repository: MusicRepository,
    hazeState: HazeState
) {
    val palette = LocalThemePalette.current
    var showSortMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = hazeState)
                .padding(top = 80.dp)
        ) {
            // Horizontal tab bar chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                items(LibraryTab.values()) { tab ->
                    GlassChip(
                        text = tab.name.lowercase().replaceFirstChar { it.uppercase() },
                        isSelected = tab == selectedTab,
                        onClick = { onTabSelected(tab) }
                    )
                }
            }

            // Tab Content
            when (selectedTab) {
                LibraryTab.SONGS -> {
                    val sortedSongs = repository.sortSongs(songs, sortBy, sortOrder)
                    if (sortedSongs.isEmpty()) {
                        EmptyTabMessage("No songs found")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(sortedSongs, key = { it.id }) { song ->
                                LibraryItemRow(
                                    item = song,
                                    onClick = { onTrackSelect(song, sortedSongs) },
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

                LibraryTab.ARTISTS -> {
                    val artists = repository.getArtists(songs)
                    if (artists.isEmpty()) {
                        EmptyTabMessage("No artists found")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(artists, key = { it.name }) { artist ->
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(72.dp),
                                    onClick = { onArtistSelect(artist) },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(palette.accentColor.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Person,
                                                contentDescription = null,
                                                tint = palette.accentColor
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = artist.name,
                                                color = palette.textPrimary,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${artist.albums.size} Albums • ${artist.songs.size} Songs",
                                                color = palette.textSecondary,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                LibraryTab.ALBUMS -> {
                    val albums = repository.getAlbums(songs)
                    if (albums.isEmpty()) {
                        EmptyTabMessage("No albums found")
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(albums, key = { "alb_${it.id}_${it.name}" }) { album ->
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    onClick = { onAlbumSelect(album) },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp)
                                    ) {
                                        AsyncImage(
                                            model = album.artworkUri,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(130.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.Black.copy(alpha = 0.2f))
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = album.name,
                                            color = palette.textPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = album.artist,
                                            color = palette.textSecondary,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                LibraryTab.PLAYLISTS -> {
                    Text(
                        text = "Use Playlists tab or create a playlist below",
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                LibraryTab.FOLDERS -> {
                    val folders = repository.getFolders(songs)
                    if (folders.isEmpty()) {
                        EmptyTabMessage("No folders found")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(folders, key = { it.name }) { folder ->
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp),
                                    onClick = { onFolderSelect(folder) },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Folder,
                                            contentDescription = null,
                                            tint = palette.accentColor,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = folder.name,
                                                color = palette.textPrimary,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${folder.songs.size} tracks",
                                                color = palette.textSecondary,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                LibraryTab.GENRES -> {
                    val genres = repository.getGenres(songs)
                    if (genres.isEmpty()) {
                        EmptyTabMessage("No genres metadata found")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(genres.keys.toList()) { genreName ->
                                val genreSongs = genres[genreName] ?: emptyList()
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp),
                                    onClick = { },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Album,
                                            contentDescription = null,
                                            tint = palette.accentColor,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = genreName,
                                                color = palette.textPrimary,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${genreSongs.size} tracks",
                                                color = palette.textSecondary,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top App Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .hazeChild(state = hazeState, style = HazeMaterials.thin())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Library",
                    color = palette.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                if (selectedTab == LibraryTab.SONGS) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Sort,
                                    contentDescription = "Sort By",
                                    tint = palette.textPrimary
                                )
                            }

                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortBy.values().forEach { sort ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = sort.name.lowercase().replace('_', ' ')
                                                    .replaceFirstChar { it.uppercase() },
                                                fontWeight = if (sort == sortBy) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            onSortByChanged(sort)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(onClick = onToggleSortOrder) {
                            Icon(
                                imageVector = if (sortOrder == SortOrder.ASCENDING) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                contentDescription = "Toggle Order",
                                tint = palette.accentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyTabMessage(message: String) {
    val palette = LocalThemePalette.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = message, color = palette.textSecondary, fontSize = 16.sp)
    }
}
