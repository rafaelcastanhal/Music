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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubscriptionPlan
import com.example.ui.theme.HiFiGold
import com.example.ui.theme.LosslessBlue
import com.example.ui.theme.SpotifyCard
import com.example.ui.theme.SpotifyCardElevated
import com.example.ui.theme.SpotifyDark
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SpotifyGreenBright
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite

@Composable
fun PremiumScreen(
    isPremium: Boolean,
    plans: List<SubscriptionPlan>,
    onTogglePremium: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPlanId by remember { mutableStateOf(plans.firstOrNull()?.id ?: "plan_individual") }
    var showSubscribedToast by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SpotifyDark)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header
        item {
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SpotifyCardElevated
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF7928CA).copy(alpha = 0.6f),
                                    Color(0xFF1E3A8A).copy(alpha = 0.5f),
                                    SpotifyCardElevated
                                )
                            )
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(HiFiGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = HiFiGold,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isPremium) "Você é SoundPulse Premium" else "SoundPulse Premium Hi-Fi",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isPremium)
                            "Aproveite áudio Hi-Fi Lossless 24-bit, zero anúncios e downloads offline em todos os seus aparelhos."
                        else
                            "Experimente 1 mês grátis de áudio de estúdio master sem anúncios e com downloads ilimitados.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Demo Switch Toggle
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SpotifyCard
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Simular Status Premium:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Switch(
                                checked = isPremium,
                                onCheckedChange = { onTogglePremium(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = SpotifyGreen
                                ),
                                modifier = Modifier.testTag("premium_toggle_switch")
                            )
                        }
                    }
                }
            }
        }

        // Plan Cards
        item {
            Text(
                text = "Escolha o seu plano",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
        }

        items(plans) { plan ->
            val isSelected = (plan.id == selectedPlanId)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { selectedPlanId = plan.id }
                    .testTag("plan_card_${plan.id}"),
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) SpotifyGreen.copy(alpha = 0.15f) else SpotifyCard
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = plan.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) SpotifyGreenBright else TextWhite
                            )
                            Text(
                                text = plan.priceFormatted,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = HiFiGold
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selecionado",
                                tint = SpotifyGreenBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = plan.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        plan.features.forEach { feat ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = SpotifyGreenBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = feat,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextWhite
                                )
                            }
                        }
                    }

                    if (isSelected) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                onTogglePremium(true)
                                showSubscribedToast = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SpotifyGreen,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("subscribe_now_btn")
                        ) {
                            Text(
                                text = if (isPremium) "Plano Ativo" else "Experimentar 1 Mês Grátis",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Feature Comparison Table
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Comparativo: Grátis vs. Premium",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SpotifyCard
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ComparisonRow("Qualidade de Áudio", "128 kbps Padrão", "FLAC 24-bit 96kHz Hi-Fi")
                    ComparisonRow("Reprodução sem Anúncios", "Não (Intervalos)", "Sim (100% Livre)")
                    ComparisonRow("Download & Modo Offline", "Limitado", "Ilimitado")
                    ComparisonRow("Letras Sincronizadas", "Básicas", "Karaokê Hi-Res em Tempo Real")
                    ComparisonRow("Integração Smart Devices", "Básica", "Spotify Connect Lossless")
                }
            }
        }
    }
}

@Composable
fun ComparisonRow(
    feature: String,
    freeValue: String,
    premiumValue: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = feature,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextWhite
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Grátis: $freeValue", color = TextGray, fontSize = 12.sp)
            Text(text = "Premium: $premiumValue", color = SpotifyGreenBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
