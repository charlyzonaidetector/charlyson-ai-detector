package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.ui.components.CharlyzonBrandedHeader
import com.example.ui.components.ForensicLabBackground
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepGreenContainer
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.LabBorderBlue
import com.example.ui.theme.LabCardSurface
import com.example.ui.theme.LabElevatedSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private const val TOTAL_TUTORIAL_SECONDS = 30

@Composable
fun TutorialScreen(
    selectedLanguage: AppLanguage,
    onSkip: () -> Unit,
    onGotIt: () -> Unit
) {
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(elapsedSeconds) {
        if (elapsedSeconds < TOTAL_TUTORIAL_SECONDS) {
            delay(1_000L)
            elapsedSeconds += 1
        }
    }

    val activeStep = when {
        elapsedSeconds < 10 -> 0
        elapsedSeconds < 20 -> 1
        else -> 2
    }

    val pulseTransition = rememberInfiniteTransition(label = "tutorial_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val subtitleHint = when (selectedLanguage) {
        AppLanguage.SW -> "Mafunzo ya sekunde 30 • Hatua 3 rahisi"
        AppLanguage.SHENG -> "Tutorial ya 30 sec • Steps 3 tu!"
        AppLanguage.FR -> "Tutoriel vidéo de 30 secondes • 3 étapes faciles"
        AppLanguage.ES -> "Guía rápida de 30 segundos • 3 pasos fáciles"
        AppLanguage.AR -> "دليل 30 ثانية • 3 خطوات سهلة"
        AppLanguage.HI -> "30 सेकंड गाइड • सिर्फ़ 3 आसान चरण"
        AppLanguage.ZH -> "30秒快速教程 • 只需3个简单步骤"
        AppLanguage.PT -> "Guia de 30 segundos • 3 passos fáceis"
        AppLanguage.SIMPLE -> "30 second guide • Just 3 easy steps"
        AppLanguage.HA -> "Koyarwa na sakan 30 • Matakai 3 masu sauki"
        AppLanguage.AM -> "የ30 ሰከንድ መመሪያ • 3 ቀላል ደረጃዎች"
        AppLanguage.EN, AppLanguage.OTHER -> "30-Second Interactive Video Guide • 3 Simple Steps"
    }

    ForensicLabBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .testTag("tutorial_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header matching Forensic Lab
            CharlyzonBrandedHeader(
                title = "QUICK 30s TUTORIAL",
                subtitle = subtitleHint,
                modifier = Modifier.widthIn(max = 580.dp),
                trailingContent = {
                    IconButton(
                        onClick = { elapsedSeconds = 0 },
                        modifier = Modifier.testTag("tutorial_replay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = "Replay tutorial",
                            tint = NeonCyan
                        )
                    }
                }
            )

            // Video Player Viewport Card (30 sec interactive tutorial)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
                colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Simulated Video Stage
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(DeepSpaceNavy, LabElevatedSurface, DeepSpaceNavy)
                                )
                            )
                            .border(1.dp, NeonGreen.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(targetState = activeStep, label = "tutorial_stage") { step ->
                            when (step) {
                                0 -> Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = DeepCyanContainer,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "STEP 1 OF 3 (0s – 10s)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonCyan,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                    Surface(
                                        color = NeonCyan,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .scale(pulseScale)
                                            .height(54.dp)
                                            .fillMaxWidth(0.85f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Default.Radar, contentDescription = null, tint = DeepSpaceNavy)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "1. Tap CHECK",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = DeepSpaceNavy,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Tap the big neon CHECK button on your screen.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                1 -> Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = DeepGreenContainer,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "STEP 2 OF 3 (10s – 20s)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonGreen,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                    Surface(
                                        color = LabCardSurface,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.5.dp, NeonGreen),
                                        modifier = Modifier
                                            .scale(pulseScale)
                                            .fillMaxWidth(0.85f)
                                            .padding(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Default.Image, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(30.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "2. Pick Photo",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Choose any photo, video, voice note, M-Pesa shot, or PDF from Gallery, WhatsApp, or Downloads.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                else -> Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = AlertCoralContainer,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "STEP 3 OF 3 (20s – 30s)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AlertCoral,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                    Surface(
                                        color = LabCardSurface,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.5.dp, NeonCyan),
                                        modifier = Modifier
                                            .scale(pulseScale)
                                            .fillMaxWidth(0.88f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Shield, contentDescription = null, tint = NeonCyan)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "3. See REAL or AI",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = "92% AI",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = AlertCoral,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Know the truth in 5 seconds, listen in Swahili/Sheng/English, or share on WhatsApp!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // 30s Timeline Progress
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "1. Tap CHECK • 2. Pick Photo • 3. See REAL or AI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCyan
                                )
                            }
                            Text(
                                text = String.format("00:%02d / 00:30", elapsedSeconds),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (elapsedSeconds.toFloat() / TOTAL_TUTORIAL_SECONDS).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = NeonGreen,
                            trackColor = LabElevatedSurface
                        )
                    }

                    // Interactive Step List (Tap any step to jump in the 30s tutorial)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TutorialStepPill(
                            title = "1. Tap CHECK",
                            subtitle = "Open the detector check menu on Home",
                            active = activeStep == 0,
                            onClick = { elapsedSeconds = 0 }
                        )
                        TutorialStepPill(
                            title = "2. Pick Photo",
                            subtitle = "Select Photo, Video, Voice, M-Pesa Screenshot or PDF",
                            active = activeStep == 1,
                            onClick = { elapsedSeconds = 10 }
                        )
                        TutorialStepPill(
                            title = "3. See REAL or AI",
                            subtitle = "View % score, 36 African Forensic Signs & Scam Alerts",
                            active = activeStep == 2,
                            onClick = { elapsedSeconds = 20 }
                        )
                    }
                }
            }

            // Bottom Action Buttons: SKIP and GOT IT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onSkip,
                    border = BorderStroke(1.dp, NeonCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("tutorial_skip_button")
                ) {
                    Text(
                        text = "SKIP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onGotIt,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = DeepSpaceNavy
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("tutorial_got_it_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GOT IT",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorialStepPill(
    title: String,
    subtitle: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (active) DeepCyanContainer else LabElevatedSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (active) NeonCyan else LabBorderBlue),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (active) NeonGreen else TextMuted,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}
