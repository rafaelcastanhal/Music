package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WifiOff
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
import com.example.data.model.MediaType
import com.example.data.model.Playlist
import com.example.data.model.TrackItem
import com.example.engine.RecommendationSection
import com.example.engine.TasteProfile
import com.example.ui.components.AlbumCoverBox
import com.example.ui.components.QualityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.HiFiGold
import com.example.ui.theme.LosslessBlue
import com.example.ui.theme.OfflineCyan
import com.example.ui.theme.SpotifyCard
import com.example.ui.theme.SpotifyCardElevated
import com.example.ui.theme.SpotifyDark
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SpotifyGreenBright
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite
import java.util.Calendar

@Composable
fun HomeScreen(
    tracks: List<TrackItem>,
    currentTrackId: String?,
    isPlaying: Boolean,
    isOfflineMode: Boolean,
    downloadedTrackIds: List<String>,
    favoriteTrackIds: List<String>,
    recommendationSections: List<RecommendationSection>,
    tasteProfile: TasteProfile,
    onTrackClick: (TrackItem) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onOpenSettings: () -> Unit,
    onToggleOfflineMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryFilter by remember { mutableStateOf<MediaType?>(null) }

    val filteredTracks = if (selectedCategoryFilter != null) {
        tracks.filter { it.mediaType == selectedCategoryFilter }
    } else {
        tracks
    }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Bom dia"
            in 12..17 -> "Boa tarde"
            else -> "Boa noite"
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SpotifyDark),
        contentPadding = PaddingValues(bottom = 110.dp)
    ) {
        // Top Bar & Greeting
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Offline Mode Switch Indicator
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isOfflineMode) OfflineCyan.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onToggleOfflineMode(!isOfflineMode) }
                                .testTag("offline_mode_toggle_header")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WifiOff,
                                    contentDescription = "Modo Offline",
                                    tint = if (isOfflineMode) OfflineCyan else TextGray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isOfflineMode) "Offline Ativo" else "Online",
                                    color = if (isOfflineMode) OfflineCyan else TextWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("home_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configurações",
                                tint = TextWhite
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Filter Chips (Tudo, Músicas, Podcasts, Audiolivros)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipItem(
                        label = "Tudo",
                        isSelected = (selectedCategoryFilter == null),
                        onClick = { selectedCategoryFilter = null }
                    )
                    FilterChipItem(
                        label = "Músicas",
                        isSelected = (selectedCategoryFilter == MediaType.MUSIC),
                        onClick = { selectedCategoryFilter = MediaType.MUSIC }
                    )
                    FilterChipItem(
                        label = "Podcasts",
                        isSelected = (selectedCategoryFilter == MediaType.PODCAST),
                        onClick = { selectedCategoryFilter = MediaType.PODCAST }
                    )
                    FilterChipItem(
                        label = "Audiolivros",
                        isSelected = (selectedCategoryFilter == MediaType.AUDIOBOOK),
                        onClick = { selectedCategoryFilter = MediaType.AUDIOBOOK }
                    )
                }
            }
        }

        // Quick Pick Grid (6 Spotify-like tiles: 2 columns x 3 rows)
        item {
            val quickItems = filteredTracks.take(6)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (i in quickItems.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val item1 = quickItems[i]
                        QuickPlayTile(
                            track = item1,
                            isPlaying = isPlaying && currentTrackId == item1.id,
                            onClick = { onTrackClick(item1) },
                            modifier = Modifier.weight(1f)
                        )

                        if (i + 1 < quickItems.size) {
                            val item2 = quickItems[i + 1]
                            QuickPlayTile(
                                track = item2,
                                isPlaying = isPlaying && currentTrackId == item2.id,
                                onClick = { onTrackClick(item2) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Taste Profile & Hi-Fi Smart Recommendation Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(14.dp),
                color = SpotifyCardElevated
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF1E3A8A).copy(alpha = 0.35f),
                                    SpotifyCardElevated
                                )
                            )
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(LosslessBlue.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = null,
                            tint = LosslessBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "SEU PERFIL DE ESCUTA",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = LosslessBlue,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• FLAC 24-bit",
                                fontSize = 10.sp,
                                color = HiFiGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Gênero favorito: ${tasteProfile.dominantGenre}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "Artista mais ouvido: ${tasteProfile.topArtist}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextGray
                        )
                    }
                }
            }
        }

        // Daily Mixes & Featured Playlists
        item {
            SectionHeader(
                title = "Mixes Diários para Você",
                subtitle = "Playlists dinâmicas feitas com base no seu gosto"
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
            ) {
                items(CatalogData.INITIAL_PLAYLISTS) { playlist ->
                    PlaylistCard(
                        playlist = playlist,
                        onClick = { onPlaylistClick(playlist) }
                    )
                }
            }
        }

        // Dynamic Recommendation Sections from Engine
        items(recommendationSections) { section ->
            SectionHeader(
                title = "${section.iconEmoji} ${section.title}",
                subtitle = section.subtitle
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
            ) {
                items(section.tracks) { track ->
                    TrackCard(
                        track = track,
                        isPlaying = isPlaying && currentTrackId == track.id,
                        onClick = { onTrackClick(track) }
                    )
                }
            }
        }
    }
}

@Composable
fun FilterChipItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) SpotifyGreen else SpotifyCardElevated,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.Black else TextWhite,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun QuickPlayTile(
    track: TrackItem,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .testTag("quick_tile_${track.id}"),
        color = SpotifyCardElevated
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumCoverBox(
                gradientStart = track.coverGradientStart,
                gradientEnd = track.coverGradientEnd,
                emoji = track.coverEmoji,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp)),
                emojiSize = 22
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isPlaying) SpotifyGreenBright else TextWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(SpotifyGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(10.dp))
            }
        }
    }
}

@Composable
fun TrackCard(
    track: TrackItem,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(148.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag("track_card_${track.id}")
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(track.coverGradientStart),
                            Color(track.coverGradientEnd)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = track.coverEmoji, fontSize = 48.sp)

            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SpotifyGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = track.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isPlaying) SpotifyGreenBright else TextWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = track.artist,
            style = MaterialTheme.typography.bodyMedium,
            color = TextGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PlaylistCard(
    playlist: Playlist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(148.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag("playlist_card_${playlist.id}")
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(playlist.gradientColor)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = playlist.coverEmoji, fontSize = 48.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = playlist.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = playlist.description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextGray,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
