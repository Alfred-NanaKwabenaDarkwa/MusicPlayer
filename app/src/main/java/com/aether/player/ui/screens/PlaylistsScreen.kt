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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.player.data.model.Playlist
import com.aether.player.data.model.Song
import com.aether.player.ui.components.GlassCard
import com.aether.player.ui.theme.LocalThemePalette
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun PlaylistsScreen(
    userPlaylists: List<Playlist>,
    favorites: List<Song>,
    recentlyPlayed: List<Song>,
    mostPlayed: List<Song>,
    recentlyAdded: List<Song>,
    onCreatePlaylist: () -> Unit,
    onPlaylistSelect: (Playlist) -> Unit,
    onSmartCollectionSelect: (String, List<Song>) -> Unit,
    hazeState: HazeState
) {
    val palette = LocalThemePalette.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.backgroundBrush)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = hazeState),
            contentPadding = PaddingValues(top = 90.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Smart Playlists Section
            item {
                Text(
                    text = "Smart Collections",
                    color = palette.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmartPlaylistCard(
                        title = "Favorites",
                        songCount = favorites.size,
                        icon = Icons.Rounded.Favorite,
                        iconTint = Color(0xFFEC4899),
                        onClick = { onSmartCollectionSelect("Favorites", favorites) }
                    )

                    SmartPlaylistCard(
                        title = "Recently Played",
                        songCount = recentlyPlayed.size,
                        icon = Icons.Rounded.History,
                        iconTint = Color(0xFF38BDF8),
                        onClick = { onSmartCollectionSelect("Recently Played", recentlyPlayed) }
                    )

                    SmartPlaylistCard(
                        title = "Most Played",
                        songCount = mostPlayed.size,
                        icon = Icons.Rounded.TrendingUp,
                        iconTint = Color(0xFF10B981),
                        onClick = { onSmartCollectionSelect("Most Played", mostPlayed) }
                    )

                    SmartPlaylistCard(
                        title = "Recently Added",
                        songCount = recentlyAdded.size,
                        icon = Icons.Rounded.MusicNote,
                        iconTint = Color(0xFFF97316),
                        onClick = { onSmartCollectionSelect("Recently Added", recentlyAdded) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // User Playlists Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Playlists",
                        color = palette.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = onCreatePlaylist,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create", color = Color.White)
                    }
                }
            }

            if (userPlaylists.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No custom playlists yet",
                                color = palette.textSecondary,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            } else {
                items(userPlaylists, key = { it.id }) { playlist ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp),
                        onClick = { onPlaylistSelect(playlist) },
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
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.accentColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlaylistPlay,
                                    contentDescription = null,
                                    tint = palette.accentColor
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = playlist.name,
                                    color = palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${playlist.songs.size} Songs",
                                    color = palette.textSecondary,
                                    fontSize = 13.sp
                                )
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
                    text = "Playlists",
                    color = palette.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = onCreatePlaylist) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New Playlist",
                        tint = palette.accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SmartPlaylistCard(
    title: String,
    songCount: Int,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    val palette = LocalThemePalette.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        onClick = onClick,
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
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = palette.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$songCount Tracks",
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
