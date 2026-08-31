package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SpatialAudio
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioEqualizerPreset
import com.example.data.model.AudioQuality
import com.example.ui.theme.HiFiGold
import com.example.ui.theme.LosslessBlue
import com.example.ui.theme.SpotifyCard
import com.example.ui.theme.SpotifyCardElevated
import com.example.ui.theme.SpotifyDark
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SpotifyGreenBright
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerModal(
    selectedQuality: AudioQuality,
    currentPreset: AudioEqualizerPreset,
    bassBoostLevel: Float,
    isSpatialAudio: Boolean,
    isPremiumUser: Boolean,
    onQualitySelected: (AudioQuality) -> Unit,
    onPresetSelected: (AudioEqualizerPreset) -> Unit,
    onBassBoostChange: (Float) -> Unit,
    onSpatialAudioToggle: () -> Unit,
    onOpenPremium: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SpotifyDark,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = HiFiGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Equalizador & Áudio Hi-Fi",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "Calibração acústica e fidelidade master",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextGray
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar", tint = TextWhite)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 1. Streaming Quality Selection
            Text(
                text = "QUALIDADE DE STREAMING & DOWNLOAD",
                style = MaterialTheme.typography.labelSmall,
                color = TextGray,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AudioQuality.values().forEach { quality ->
                    val isSelected = (quality == selectedQuality)
                    val isLocked = quality.isPremiumOnly && !isPremiumUser

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (isLocked) {
                                    onOpenPremium()
                                } else {
                                    onQualitySelected(quality)
                                }
                            }
                            .testTag("quality_option_${quality.name}"),
                        color = if (isSelected) SpotifyGreen.copy(alpha = 0.15f) else SpotifyCard,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = quality.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) SpotifyGreenBright else TextWhite
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    QualityBadge(quality = quality)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = quality.bitDepthRate,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextGray
                                )
                            }

                            if (isLocked) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Requer Premium",
                                        tint = HiFiGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "PREMIUM",
                                        color = HiFiGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Presets Carousel
            Text(
                text = "PRESETS DO EQUALIZADOR",
                style = MaterialTheme.typography.labelSmall,
                color = TextGray,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AudioEqualizerPreset.values()) { preset ->
                    val isPresetActive = (preset == currentPreset)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onPresetSelected(preset) }
                            .testTag("preset_${preset.name}"),
                        shape = RoundedCornerShape(20.dp),
                        color = if (isPresetActive) SpotifyGreen else SpotifyCard
                    ) {
                        Text(
                            text = preset.displayName,
                            color = if (isPresetActive) Color.Black else TextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Graphic Equalizer Visual Sliders (6-Band)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SpotifyCardElevated
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Curva de Frequência (6 Bandas)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val bandLabels = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz", "20kHz")
                    val currentBands = currentPreset.bands

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        bandLabels.forEachIndexed { index, label ->
                            val gainDb = currentBands.getOrElse(index) { 0f }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (gainDb >= 0) "+${gainDb.toInt()}dB" else "${gainDb.toInt()}dB",
                                    fontSize = 10.sp,
                                    color = if (gainDb != 0f) SpotifyGreenBright else TextMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                // Visual bar height based on dB (-6dB to +6dB)
                                val barHeightDp = (36 + (gainDb * 4)).coerceIn(12f, 64f)
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .height(barHeightDp.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (gainDb > 0) SpotifyGreen else if (gainDb < 0) LosslessBlue else TextGray.copy(alpha = 0.4f))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    color = TextGray
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Bass Boost Slider
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SpotifyCard
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reforço de Graves (Bass Boost)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "${(bassBoostLevel * 100).toInt()}%",
                            color = SpotifyGreenBright,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = bassBoostLevel,
                        onValueChange = onBassBoostChange,
                        colors = SliderDefaults.colors(
                            thumbColor = SpotifyGreenBright,
                            activeTrackColor = SpotifyGreen
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("bass_boost_slider")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. 3D Spatial Audio Switch
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SpotifyCard
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SpatialAudio,
                            contentDescription = null,
                            tint = LosslessBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Áudio Espacial 3D Imersivo",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Text(
                                text = "Rastreamento dinâmico de palco sonoro 360°",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextGray
                            )
                        }
                    }

                    Switch(
                        checked = isSpatialAudio,
                        onCheckedChange = { onSpatialAudioToggle() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = SpotifyGreen
                        ),
                        modifier = Modifier.testTag("spatial_audio_switch")
                    )
                }
            }
        }
    }
}
