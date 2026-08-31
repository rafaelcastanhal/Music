package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LyricLine
import com.example.ui.theme.LiveLyricsPink
import com.example.ui.theme.SpotifyCard
import com.example.ui.theme.SpotifyCardElevated
import com.example.ui.theme.SpotifyDark
import com.example.ui.theme.SpotifyGreenBright
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun SynchronizedLyricsView(
    lyrics: List<LyricLine>,
    activeLineIndex: Int,
    currentPositionMs: Long,
    onSeekToLyric: (Long) -> Unit,
    modifier: Modifier = Modifier,
    isFullScreen: Boolean = false,
    onCloseFullScreen: (() -> Unit)? = null
) {
    val listState = rememberLazyListState()

    // Smooth auto-scroll to the current singing line
    LaunchedEffect(activeLineIndex) {
        if (lyrics.isNotEmpty() && activeLineIndex in lyrics.indices) {
            val targetScrollIndex = (activeLineIndex - 2).coerceAtLeast(0)
            listState.animateScrollToItem(targetScrollIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isFullScreen) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF2C103A),
                            SpotifyDark,
                            SpotifyDark
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            SpotifyCardElevated,
                            SpotifyCard
                        )
                    )
                }
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = LiveLyricsPink.copy(alpha = 0.2f),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = LiveLyricsPink,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Letras em Tempo Real",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                }

                if (isFullScreen && onCloseFullScreen != null) {
                    IconButton(
                        onClick = onCloseFullScreen,
                        modifier = Modifier.testTag("close_lyrics_fullscreen")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar Letras",
                            tint = TextWhite
                        )
                    }
                }
            }

            if (lyrics.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Letras instrumentais para esta faixa.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextGray
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(lyrics) { index, lyric ->
                        val isActive = (index == activeLineIndex)
                        val isPassed = (index < activeLineIndex)

                        val textColor by animateColorAsState(
                            targetValue = when {
                                isActive -> TextWhite
                                isPassed -> TextGray.copy(alpha = 0.8f)
                                else -> TextMuted.copy(alpha = 0.5f)
                            },
                            animationSpec = tween(300),
                            label = "lyric_color"
                        )

                        val fontSize = if (isActive) 22.sp else 18.sp
                        val fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                        val scaleAlpha by animateFloatAsState(
                            targetValue = if (isActive) 1.0f else 0.6f,
                            animationSpec = tween(250),
                            label = "lyric_alpha"
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSeekToLyric(lyric.timeMs) }
                                .padding(vertical = 4.dp)
                                .testTag("lyric_line_$index")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isActive) {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = null,
                                        tint = SpotifyGreenBright,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .padding(end = 6.dp)
                                    )
                                }
                                Text(
                                    text = lyric.text,
                                    color = textColor,
                                    fontSize = fontSize,
                                    fontWeight = fontWeight,
                                    lineHeight = 28.sp,
                                    modifier = Modifier.alpha(scaleAlpha)
                                )
                            }

                            if (lyric.translation != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = lyric.translation,
                                    color = TextGray.copy(alpha = 0.7f),
                                    fontSize = 13.sp,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
