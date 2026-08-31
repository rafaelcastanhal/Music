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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.data.model.Playlist
import com.example.data.model.TrackItem
import com.example.ui.components.PlayingEqualizerIndicator
import com.example.ui.components.formatMillis
import com.example.ui.theme.SpotifyCard
import com.example.ui.theme.SpotifyDark
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SpotifyGreenBright
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist,
    currentTrackId: String?,
    isPlaying: Boolean,
    downloadedTrackIds: List<String>,
    favoriteTrackIds: List<String>,
    onBackClick: () -> Unit,
    onTrackClick: (TrackItem, List<TrackItem>) -> Unit,
    onPlayAllClick: () -> Unit,
    onShuffleAllClick: () -> Unit,
    onFavoriteToggle: (TrackItem) -> Unit,
    onDownloadToggle: (TrackItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDownloadedOffline by remember { mutableStateOf(false) }

    val totalDurationMs = playlist.tracks.sumOf { it.durationMs }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SpotifyDark)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        // Hero Header with Gradient Cover
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(playlist.gradientColor).copy(alpha = 0.85f),
                                SpotifyDark
                            )
                        )
                    )
            ) {
                // Back Button
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopStart)
                        .testTag("playlist_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = TextWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Center Info
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(playlist.gradientColor)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = playlist.coverEmoji, fontSize = 54.sp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = playlist.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${playlist.tracks.size} músicas • ${formatMillis(totalDurationMs)} de reprodução",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }
        }

        // Action Buttons Row (Download Switch, Shuffle & Play Hero)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Offline download toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        isDownloadedOffline = !isDownloadedOffline
                        if (isDownloadedOffline) {
                            playlist.tracks.forEach { onDownloadToggle(it) }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isDownloadedOffline) Icons.Default.CheckCircle else Icons.Default.Download,
                        contentDescription = "Download Offline",
                        tint = if (isDownloadedOffline) SpotifyGreen else TextGray,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDownloadedOffline) "Baixada Offline" else "Baixar Playlist",
                        color = if (isDownloadedOffline) SpotifyGreenBright else TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(
                        onClick = onShuffleAllClick,
                        modifier = Modifier.size(40.dp).testTag("playlist_shuffle_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = "Ordem Aleatória",
                            tint = SpotifyGreenBright,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // Large Hero Play Button
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(SpotifyGreen)
                            .clickable(onClick = onPlayAllClick)
                            .testTag("playlist_hero_play_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying && playlist.tracks.any { it.id == currentTrackId }) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Reproduzir",
                            tint = Color.Black,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        // Tracks List
        itemsIndexed(playlist.tracks) { index, track ->
            val isCurrent = (track.id == currentTrackId)
            val isFav = favoriteTrackIds.contains(track.id)
            val isDl = downloadedTrackIds.contains(track.id)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTrackClick(track, playlist.tracks) }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("playlist_track_row_${track.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isCurrent && isPlaying) {
                    PlayingEqualizerIndicator(modifier = Modifier.width(24.dp))
                } else {
                    Text(
                        text = "${index + 1}",
                        color = if (isCurrent) SpotifyGreenBright else TextGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.width(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        color = if (isCurrent) SpotifyGreenBright else TextWhite,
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

                if (isDl) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Offline",
                        tint = SpotifyGreen,
                        modifier = Modifier.size(16.dp).padding(end = 6.dp)
                    )
                }

                IconButton(
                    onClick = { onFavoriteToggle(track) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favoritar",
                        tint = if (isFav) SpotifyGreenBright else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
