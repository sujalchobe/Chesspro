package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.NeumorphicButton
import com.example.ui.components.NeumorphicToggle
import com.example.ui.components.NeumorphicWell
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GlassSpecularBottom
import com.example.ui.theme.GlassSpecularTop
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OnboardingScreen(
    onAcceptAndEnter: () -> Unit
) {
    var acknowledged by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Frosted Glass Framed Hero Banner
            val heroShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(heroShape)
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(listOf(GlassSpecularTop, GlassSpecularBottom)),
                        shape = heroShape
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_chess_arena_1796237118484),
                    contentDescription = "A.C.A.S Mobile Obsidian Chess Tactical Arena",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.58f),
                                    ObsidianBg.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(EmeraldPrimary.copy(alpha = 0.22f))
                            .border(1.dp, EmeraldBright.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 11.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "LOCAL ON-DEVICE CHESS SUITE",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Multi-Engine UCI • LFM3-1.7B Coach • Offline Neural Voice",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Two Frosted Glass Capability Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCapabilityBadge(
                    icon = Icons.Filled.Memory,
                    title = "Multi-Engine",
                    subtitle = "Stockfish, Fairy & Maia",
                    tint = EmeraldBright,
                    modifier = Modifier.weight(1f)
                )
                GlassCapabilityBadge(
                    icon = Icons.Filled.RecordVoiceOver,
                    title = "LFM3 + Voice",
                    subtitle = "Local Coach & Sherpa TTS",
                    tint = TacticalCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            // Fair Play Policy Frosted Glass Card
            GlassCard(
                cornerRadius = 24.dp,
                accentGlow = TacticalAmber,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Fair Play Policy",
                        tint = TacticalAmber,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.onboarding_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TacticalAmber
                    )
                }
                Text(
                    text = stringResource(R.string.onboarding_fair_play_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }

            // Open-Source Attribution Frosted Glass Card
            GlassCard(
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Gavel,
                        contentDescription = "Open Source Licenses",
                        tint = TacticalCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Open-Source Licenses & Attribution",
                        style = MaterialTheme.typography.titleSmall,
                        color = TacticalCyan
                    )
                }
                Text(
                    text = stringResource(R.string.onboarding_licenses_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            // Recessed Neumorphic Consent Well + Tactile Toggle
            NeumorphicWell(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { acknowledged = !acknowledged }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NeumorphicToggle(
                        checked = acknowledged,
                        onCheckedChange = { acknowledged = it },
                        modifier = Modifier.testTag("fair_play_checkbox")
                    )
                    Text(
                        text = stringResource(R.string.onboarding_confirm_checkbox),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Tactile Neumorphic Primary CTA
            NeumorphicButton(
                onClick = onAcceptAndEnter,
                enabled = acknowledged,
                isPrimary = true,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("accept_fair_play_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = if (acknowledged) EmeraldOnPrimary else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.onboarding_enter_arena),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (acknowledged) EmeraldOnPrimary else TextMuted
                )
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun GlassCapabilityBadge(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(14.dp),
        modifier = modifier
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}
