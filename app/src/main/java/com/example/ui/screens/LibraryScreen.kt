package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.CatalogData
import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.DownloadedItemEntity
import com.example.data.model.MediaType
import com.example.data.model.Playlist
import com.example.data.model.TrackItem
import com.example.ui.components.AlbumCoverBox
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrackListItem
import com.example.ui.theme.AudiobookAmber
import com.example.ui.theme.HiFiGold
import com.example.ui.theme.OfflineCyan
import com.example.ui.theme.PodcastPurple
import com.example.ui.theme.SpotifyCard
import com.example.ui.theme.SpotifyCardElevated
import com.example.ui.theme.SpotifyDark
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SpotifyGreenBright
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite

@Composable
fun LibraryScreen(
    allTracks: List<TrackItem>,
    customPlaylists: List<CustomPlaylistEntity>,
    downloadedItems: List<DownloadedItemEntity>,
    downloadedTrackIds: List<String>,
    favoriteTrackIds: List<String>,
    currentTrackId: String?,
    isPlaying: Boolean,
    isOfflineMode: Boolean,
    onTrackClick: (TrackItem) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onFavoriteToggle: (TrackItem) -> Unit,
    onDownloadToggle: (TrackItem) -> Unit,
    onToggleOfflineMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("Tudo") }

    val downloadedTracks = allTracks.filter { downloadedTrackIds.contains(it.id) }
    val likedTracks = allTracks.filter { favoriteTrackIds.contains(it.id) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SpotifyDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Header Row
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sua Biblioteca",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                IconButton(
                    onClick = onCreatePlaylistClick,
                    modifier = Modifier.testTag("create_playlist_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Criar Playlist",
                        tint = TextWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sub-filter Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Tudo", "Playlists", "Baixados / Offline", "Curtidas").forEach { filter ->
                    FilterChipItem(
                        label = filter,
                        isSelected = (selectedFilter == filter),
                        onClick = { selectedFilter = filter }
                    )
                }
            }
        }

        // Offline Storage & Cache Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SpotifyCardElevated
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    OfflineCyan.copy(alpha = 0.2f),
                                    SpotifyCardElevated
                                )
                            )
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = OfflineCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Downloads Offline (${downloadedTracks.size} itens)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Text(
                                text = "Armazenamento local • Áudio Hi-Fi Lossless",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextGray
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isOfflineMode) OfflineCyan else Color.White.copy(alpha = 0.1f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onToggleOfflineMode(!isOfflineMode) }
                            .testTag("offline_toggle_banner")
                    ) {
                        Text(
                            text = if (isOfflineMode) "Modo Offline ON" else "Ativar Offline",
                            color = if (isOfflineMode) Color.Black else TextWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Special Tile: "Músicas Curtidas"
        if (selectedFilter == "Tudo" || selectedFilter == "Curtidas" || selectedFilter == "Playlists") {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            val likedPlaylist = Playlist(
                                id = "pl_liked",
                                name = "Músicas Curtidas",
                                description = "Todas as faixas que você favoritou",
                                coverEmoji = "💚",
                                gradientColor = 0xFF1DB954,
                                tracks = likedTracks
                            )
                            onPlaylistClick(likedPlaylist)
                        }
                        .testTag("liked_songs_playlist_tile"),
                    color = SpotifyCard
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF450AF5), Color(0xFF8E8EE5), Color(0xFF1DB954))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = TextWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Músicas Curtidas",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Playlist • ${likedTracks.size} músicas",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextGray
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Disponível",
                            tint = SpotifyGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Custom User Playlists
        if (selectedFilter == "Tudo" || selectedFilter == "Playlists") {
            if (customPlaylists.isNotEmpty()) {
                item {
                    Text(
                        text = "Suas Playlists Personalizadas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(customPlaylists) { cp ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val pl = Playlist(
                                    id = cp.id,
                                    name = cp.name,
                                    description = cp.description,
                                    coverEmoji = cp.emoji,
                                    gradientColor = cp.colorHex,
                                    tracks = allTracks.take(4) // default populate
                                )
                                onPlaylistClick(pl)
                            }
                            .testTag("custom_playlist_${cp.id}"),
                        color = SpotifyCard
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(cp.colorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = cp.emoji, fontSize = 26.sp)
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cp.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Playlist • Criada por você",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextGray
                                )
                            }
                        }
                    }
                }
            }

            // System Playlists
            item {
                Text(
                    text = "Playlists em Destaque",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(CatalogData.INITIAL_PLAYLISTS) { pl ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onPlaylistClick(pl) }
                        .testTag("library_playlist_${pl.id}"),
                    color = SpotifyCard
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(pl.gradientColor)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = pl.coverEmoji, fontSize = 26.sp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pl.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "SoundPulse • ${pl.tracks.size} faixas",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextGray
                            )
                        }
                    }
                }
            }
        }

        // Offline Downloaded Tracks List
        if (selectedFilter == "Tudo" || selectedFilter == "Baixados / Offline") {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Faixas Baixadas (Modo Offline)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SpotifyGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (downloadedTracks.isEmpty()) {
                item {
                    Text(
                        text = "Nenhuma música baixada ainda. Toque no ícone de download em qualquer faixa para ouvir sem conexão!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(downloadedTracks) { track ->
                    val isCurrent = (track.id == currentTrackId)
                    val isFav = favoriteTrackIds.contains(track.id)

                    TrackListItem(
                        track = track,
                        isPlaying = isPlaying,
                        isCurrentTrack = isCurrent,
                        isFavorite = isFav,
                        isDownloaded = true,
                        onTrackClick = { onTrackClick(track) },
                        onFavoriteToggle = { onFavoriteToggle(track) },
                        onDownloadToggle = { onDownloadToggle(track) }
                    )
                }
            }
        }
    }
}
