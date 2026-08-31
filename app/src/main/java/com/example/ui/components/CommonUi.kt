package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioQuality
import com.example.data.model.MediaType
import com.example.data.model.TrackItem
import com.example.ui.theme.HiFiGold
import com.example.ui.theme.LosslessBlue
import com.example.ui.theme.PodcastPurple
import com.example.ui.theme.AudiobookAmber
import com.example.ui.theme.SpotifyCard
import com.example.ui.theme.SpotifyCardElevated
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SpotifyGreenBright
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun AlbumCoverBox(
    gradientStart: Long,
    gradientEnd: Long,
    emoji: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
    emojiSize: Int = 24
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(gradientStart), Color(gradientEnd))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle vinyl ring overlay
        Box(
            modifier = Modifier
                .size(if (emojiSize > 40) 120.dp else 36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        )
        Text(
            text = emoji,
            fontSize = emojiSize.sp
        )
    }
}

@Composable
fun QualityBadge(
    quality: AudioQuality,
    modifier: Modifier = Modifier
) {
    val (bg, textColor) = when (quality) {
        AudioQuality.ULTRA_HD -> HiFiGold.copy(alpha = 0.25f) to HiFiGold
        AudioQuality.HIFI_FLAC -> LosslessBlue.copy(alpha = 0.25f) to LosslessBlue
        AudioQuality.HIGH_320K -> SpotifyGreen.copy(alpha = 0.2f) to SpotifyGreenBright
        AudioQuality.STANDARD_128K -> Color.White.copy(alpha = 0.1f) to TextGray
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = bg
    ) {
        Text(
            text = quality.badgeText,
            color = textColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun PlayingEqualizerIndicator(
    modifier: Modifier = Modifier,
    color: Color = SpotifyGreenBright
) {
    val transition = rememberInfiniteTransition(label = "eq_anim")
    val bar1Height by transition.animateFloat(
        initialValue = 4f, targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(350), RepeatMode.Reverse),
        label = "bar1"
    )
    val bar2Height by transition.animateFloat(
        initialValue = 14f, targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "bar2"
    )
    val bar3Height by transition.animateFloat(
        initialValue = 8f, targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(290), RepeatMode.Reverse),
        label = "bar3"
    )

    Row(
        modifier = modifier.height(18.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Box(modifier = Modifier.width(3.dp).height(bar1Height.dp).clip(RoundedCornerShape(1.dp)).background(color))
        Box(modifier = Modifier.width(3.dp).height(bar2Height.dp).clip(RoundedCornerShape(1.dp)).background(color))
        Box(modifier = Modifier.width(3.dp).height(bar3Height.dp).clip(RoundedCornerShape(1.dp)).background(color))
    }
}

@Composable
fun TrackListItem(
    track: TrackItem,
    isPlaying: Boolean,
    isCurrentTrack: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    onTrackClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onDownloadToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onTrackClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("track_item_${track.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumCoverBox(
            gradientStart = track.coverGradientStart,
            gradientEnd = track.coverGradientEnd,
            emoji = track.coverEmoji,
            modifier = Modifier.size(50.dp),
            emojiSize = 22
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrentTrack) SpotifyGreenBright else TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isDownloaded) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Baixado Offline",
                        tint = SpotifyGreen,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }

                if (track.mediaType == MediaType.PODCAST) {
                    Text(
                        text = "PODCAST • ",
                        color = PodcastPurple,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else if (track.mediaType == MediaType.AUDIOBOOK) {
                    Text(
                        text = "AUDIOLIVRO • ",
                        color = AudiobookAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (isCurrentTrack && isPlaying) {
            PlayingEqualizerIndicator(modifier = Modifier.padding(end = 8.dp))
        }

        IconButton(
            onClick = onFavoriteToggle,
            modifier = Modifier.size(36.dp).testTag("fav_button_${track.id}")
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Curtir",
                tint = if (isFavorite) SpotifyGreenBright else TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        IconButton(
            onClick = onDownloadToggle,
            modifier = Modifier.size(36.dp).testTag("dl_button_${track.id}")
        ) {
            Icon(
                imageVector = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                contentDescription = "Download Offline",
                tint = if (isDownloaded) SpotifyGreen else TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextWhite
        )
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextGray
            )
        }
    }
}

fun formatMillis(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSec / 60
    val seconds = totalSec % 60
    return String.format("%d:%02d", minutes, seconds)
}
