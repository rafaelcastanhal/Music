package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SpotifyGreen,
    onPrimary = Color.Black,
    primaryContainer = SpotifyGreen.copy(alpha = 0.2f),
    onPrimaryContainer = SpotifyGreenBright,
    secondary = SpotifyGreenBright,
    onSecondary = Color.Black,
    secondaryContainer = SpotifyCardElevated,
    onSecondaryContainer = TextWhite,
    tertiary = LosslessBlue,
    onTertiary = Color.Black,
    background = SpotifyDark,
    onBackground = TextWhite,
    surface = SpotifyBlack,
    onSurface = TextWhite,
    surfaceVariant = SpotifyCard,
    onSurfaceVariant = TextGray,
    outline = SpotifyCardBorder,
    outlineVariant = SpotifyCardBorder.copy(alpha = 0.5f)
)

@Composable
fun SoundPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = SoundPulseTypography,
        content = content
    )
}
