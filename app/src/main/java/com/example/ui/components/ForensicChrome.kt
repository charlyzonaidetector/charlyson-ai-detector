package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AfricanForensicCatalog
import com.example.model.AppLanguage
import com.example.model.ForensicAnalysisResult
import com.example.model.ForensicVerdict
import com.example.model.MediaScanType
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepGreenContainer
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.LabBorderBlue
import com.example.ui.theme.LabCardSurface
import com.example.ui.theme.LabElevatedSurface
import com.example.ui.theme.LabNavySurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.CharlyzonGold
import com.example.ui.theme.CharlyzonGoldBright
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

fun confidenceLevelLabel(scorePercent: Int): String = when {
    scorePercent >= 85 -> "HIGH"
    scorePercent >= 60 -> "MEDIUM"
    else -> "LOW"
}

fun shortRealOrFakeVerdict(verdictWire: String, isPhoneFormatOnly: Boolean): String = when {
    isPhoneFormatOnly -> "FORMAT ONLY"
    verdictWire.equals("REAL", ignoreCase = true) -> "VERDICT: REAL"
    else -> "VERDICT: FAKE"
}

fun copyTextToClipboard(context: Context, label: String, text: String, toastMessage: String = "Result copied!") {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
}

fun formatForensicResultForCopy(result: ForensicAnalysisResult): String = buildString {
    val isPhone = result.mediaType == MediaScanType.PHONE_NUMBER
    val verdictLine = shortRealOrFakeVerdict(result.verdict.wireValue, isPhone)
    val confLevel = confidenceLevelLabel(result.confidenceScore)
    appendLine("CHARLYZON AI SUPER DETECTOR")
    appendLine(verdictLine)
    if (!isPhone) {
        val ai = result.aiProbability.coerceIn(0, 100)
        appendLine("Score: $ai% AI / Fake, ${100 - ai}% Real / Human")
    }
    appendLine("Confidence: $confLevel (${result.confidenceScore}%)")
    appendLine("Checked: ${result.mediaType.label} — ${result.inputLabel}")
    appendLine("Top 3 Reasons:")
    result.reasons.take(3).forEachIndexed { i, r -> appendLine("${i + 1}. $r") }
    appendLine("Advice: ${result.safetyAdvice}")
}

@Composable
fun ResultActionGrid(
    onCopyResult: () -> Unit,
    onSaveAsPdf: () -> Unit,
    onShare: () -> Unit,
    onScanAgain: () -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "result"
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCopyResult,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, CharlyzonGold),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = LabElevatedSurface,
                    contentColor = CharlyzonGold
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_copy_button")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy result", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("COPY RESULT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Button(
                onClick = onSaveAsPdf,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CharlyzonGold,
                    contentColor = DeepSpaceNavy
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_pdf_button")
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = "Save as PDF", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("SAVE AS PDF", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onShare,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, NeonGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = DeepGreenContainer.copy(alpha = 0.7f),
                    contentColor = NeonGreen
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_share_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = "Share result", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("SHARE", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            OutlinedButton(
                onClick = onScanAgain,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, LabBorderBlue),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = LabElevatedSurface,
                    contentColor = TextPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_scan_again_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Scan again", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("SCAN AGAIN", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
fun ForensicLabBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepSpaceNavy, LabNavySurface, DeepSpaceNavy)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridStep = 48.dp.toPx()
            val gridColor = LabBorderBlue.copy(alpha = 0.14f)
            var x = 0f
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += gridStep
            }
            var y = 0f
            while (y < size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += gridStep
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCyan.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.width * 0.6f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.width * 0.6f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonGreen.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.82f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.15f, size.height * 0.82f),
                radius = size.width * 0.55f
            )
        }
        content()
    }
}

@Composable
fun CharlyzonShieldBadge(
    size: Dp = 76.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(CharlyzonGoldBright, CharlyzonGold, LabBorderBlue)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.charlyzon_shield_icon_1797515255094),
            contentDescription = "Charlyzon Shield Logo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun CharlyzonBrandedHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backTestTag: String = "branded_header_back_button",
    trailingContent: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LabElevatedSurface.copy(alpha = 0.85f),
                            LabCardSurface
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag(backTestTag)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = NeonCyan
                    )
                }
            }
            CharlyzonShieldBadge(size = 54.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "CHARLYZON AI SUPER DETECTOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonGreen
                )
            }
            trailingContent?.invoke()
        }
    }
}

@Composable
fun LanguageSelectorRow(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppLanguage.entries.forEach { lang ->
            val selected = lang == selectedLanguage
            FilterChip(
                selected = selected,
                onClick = { onSelectLanguage(lang) },
                modifier = Modifier.testTag("lang_chip_${lang.code.lowercase()}"),
                label = {
                    Text(
                        text = lang.resolvedDisplayLanguage(),
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DeepCyanContainer,
                    selectedLabelColor = NeonCyan,
                    containerColor = LabCardSurface,
                    labelColor = TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = LabBorderBlue,
                    selectedBorderColor = NeonCyan
                )
            )
        }
    }
}

@Composable
fun ScanSoundToggleChip(
    enabled: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onToggle,
        color = if (enabled) DeepCyanContainer else LabElevatedSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) NeonCyan.copy(alpha = 0.7f) else LabBorderBlue
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (enabled) {
                    Icons.AutoMirrored.Filled.VolumeUp
                } else {
                    Icons.AutoMirrored.Filled.VolumeOff
                },
                contentDescription = if (enabled) "Scan sound on — tap to mute" else "Scan sound muted — tap to turn on",
                tint = if (enabled) NeonCyan else TextMuted,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (enabled) "Sound ON" else "Sound OFF",
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) NeonCyan else TextSecondary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ForensicScanningRadar(
    label: String,
    checkingText: String,
    privacyText: String,
    scanSoundEnabled: Boolean = true,
    onToggleScanSound: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "radar")
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LabElevatedSurface.copy(alpha = 0.85f),
                            LabCardSurface
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "CHARLYZON AI SUPER DETECTOR",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (scanSoundEnabled) "MELODY • ON" else "MELODY • OFF",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (scanSoundEnabled) NeonGreen else TextMuted,
                    fontWeight = FontWeight.Bold
                )
                ScanSoundToggleChip(
                    enabled = scanSoundEnabled,
                    onToggle = onToggleScanSound,
                    testTag = "radar_sound_toggle_button"
                )
            }
            Box(
                modifier = Modifier.size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f - 8.dp.toPx()
                    drawCircle(
                        color = NeonCyan.copy(alpha = 0.25f),
                        radius = radius,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = NeonGreen.copy(alpha = 0.2f * pulse),
                        radius = radius * 0.68f,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, NeonCyan, NeonGreen)
                        ),
                        startAngle = sweepAngle,
                        sweepAngle = 110f,
                        useCenter = false,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                CharlyzonShieldBadge(size = 72.dp)
            }

            Text(
                text = checkingText,
                style = MaterialTheme.typography.headlineMedium,
                color = NeonCyan
            )
            Text(
                text = "Analyzing: $label\n• 36 African Forensic Signs • C2PA & SynthID • EXIF & Scam DB",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Surface(
                color = DeepGreenContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = NeonGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = privacyText,
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonGreen
                    )
                }
            }
        }
    }
}

enum class SocialShareChannel { WHATSAPP, TIKTOK, FACEBOOK }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerdictResultCard(
    result: ForensicAnalysisResult,
    isSpeaking: Boolean,
    reportedWrong: Boolean,
    reportedToCommunity: Boolean,
    onSpeakToggle: () -> Unit,
    onShareToFriend: () -> Unit,
    onShareSocial: (SocialShareChannel) -> Unit,
    onReportToCommunity: () -> Unit,
    onReportWrongHumanReview: () -> Unit,
    onScanAnother: () -> Unit,
    onGeneratePdfReport: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lang = result.language
    val (accentColor, bgContainer, verdictIcon) = when (result.verdict) {
        ForensicVerdict.REAL -> Triple(NeonGreen, DeepGreenContainer, Icons.Default.CheckCircle)
        ForensicVerdict.AI_FAKE -> Triple(AlertCoral, AlertCoralContainer, Icons.Default.GppBad)
        ForensicVerdict.SCAM_ALERT -> Triple(AlertCoral, AlertCoralContainer, Icons.Default.Warning)
        ForensicVerdict.SUSPICIOUS -> Triple(WarningAmber, WarningAmberContainer, Icons.Default.Warning)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Community warning banner (Red alert when 10+ reports reached)
        if (result.communityWarningMatch != null) {
            val count = result.communityWarningMatch.reportCount
            val isConfirmedFake = count >= AfricanForensicCatalog.COMMUNITY_WARNING_THRESHOLD
            Surface(
                color = AlertCoralContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(if (isConfirmedFake) 2.dp else 1.5.dp, AlertCoral),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("community_warning_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Community alert", tint = AlertCoral)
                    Column {
                        Text(
                            text = if (isConfirmedFake) {
                                "WARNING: This photo already reported as FAKE by community"
                            } else {
                                "COMMUNITY ALERT: $count USERS FLAGGED THIS!"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = AlertCoral,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${count} report(s) in database • ${result.communityWarningMatch.country} • ${result.communityWarningMatch.title}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Known Scam Database Alert ("This is KNOWN SCAM")
        if (result.knownScamTitle != null || result.verdict == ForensicVerdict.SCAM_ALERT) {
            Surface(
                color = AlertCoralContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, AlertCoral),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("known_scam_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Public, contentDescription = "Known Scam", tint = AlertCoral)
                    Column {
                        Text(
                            text = "This is KNOWN SCAM",
                            style = MaterialTheme.typography.titleMedium,
                            color = AlertCoral,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = result.knownScamTitle ?: "Matches Africa + World Scam Database",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Offline Mode Indicator ("Offline Mode - Checking with Signs")
        if (result.isOfflineCheck) {
            Surface(
                color = WarningAmberContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WarningAmber),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("offline_result_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CloudOff, contentDescription = "Offline Mode", tint = WarningAmber)
                    Text(
                        text = "Offline Mode - Checking with Signs (Saved on phone — syncs automatically when online)",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarningAmber
                    )
                }
            }
        }

        // Main Verdict Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("verdict_result_card"),
            colors = CardDefaults.cardColors(containerColor = LabCardSurface),
            border = BorderStroke(1.5.dp, accentColor)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = bgContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = verdictIcon,
                                contentDescription = result.verdict.wireValue,
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            val isPhoneCheck = result.mediaType == MediaScanType.PHONE_NUMBER
                            Text(
                                text = shortRealOrFakeVerdict(result.verdict.wireValue, isPhoneCheck),
                                style = MaterialTheme.typography.labelLarge,
                                color = accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val confLevel = confidenceLevelLabel(result.confidenceScore)
                    Text(
                        text = if (result.mediaType == MediaScanType.PHONE_NUMBER) {
                            "OWNER UNVERIFIED"
                        } else {
                            "CONFIDENCE: $confLevel (${result.confidenceScore}%)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (result.mediaType == MediaScanType.PHONE_NUMBER) WarningAmber else CharlyzonGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Big Risk / Authenticity Readout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val isPhoneCheck = result.mediaType == MediaScanType.PHONE_NUMBER
                    Box(
                        modifier = Modifier.size(88.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = LabElevatedSurface,
                                style = Stroke(width = 8.dp.toPx())
                            )
                            drawArc(
                                color = accentColor,
                                startAngle = -90f,
                                sweepAngle = if (isPhoneCheck) 360f else (result.aiProbability / 100f) * 360f,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isPhoneCheck) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = "Global phone format check",
                                    tint = WarningAmber,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = "FORMAT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarningAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text(
                                    text = "${result.aiProbability}%",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (result.verdict == ForensicVerdict.REAL) "RISK" else "AI/FAKE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = result.headline,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${result.mediaType.label} • ${result.inputLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                // Exact AI % vs Human % Split Meter (non-phone checks)
                if (result.mediaType != MediaScanType.PHONE_NUMBER) {
                    val safeAi = result.aiProbability.coerceIn(0, 100)
                    val safeHuman = (100 - safeAi).coerceIn(0, 100)
                    val aiColor = when {
                        safeAi >= 60 -> AlertCoral
                        safeAi >= 35 -> WarningAmber
                        else -> NeonCyan
                    }
                    Surface(
                        color = LabElevatedSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LabBorderBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verdict_ai_human_split")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$safeAi% AI, $safeHuman% Human",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "AI DETECTOR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(DeepSpaceNavy)
                            ) {
                                if (safeAi > 0) {
                                    Box(
                                        modifier = Modifier
                                            .weight(safeAi.toFloat())
                                            .fillMaxSize()
                                            .background(aiColor)
                                    )
                                }
                                if (safeHuman > 0) {
                                    Box(
                                        modifier = Modifier
                                            .weight(safeHuman.toFloat())
                                            .fillMaxSize()
                                            .background(NeonGreen)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "AI: $safeAi%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = aiColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Human: $safeHuman%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Primary Voice Readout Button
                Button(
                    onClick = onSpeakToggle,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("speak_result_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSpeaking) WarningAmber else CharlyzonGold,
                        contentColor = DeepSpaceNavy
                    )
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Speak result"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSpeaking) "STOP VOICE" else AfricanForensicCatalog.localizedActionLabel(lang, "speak").uppercase(),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                // Required 4-Button Standard Action Grid: COPY RESULT, SAVE AS PDF, SHARE, SCAN AGAIN
                val localContext = LocalContext.current
                ResultActionGrid(
                    onCopyResult = {
                        copyTextToClipboard(
                            context = localContext,
                            label = "Charlyzon Forensic Result",
                            text = formatForensicResultForCopy(result),
                            toastMessage = "Result copied to clipboard!"
                        )
                    },
                    onSaveAsPdf = onGeneratePdfReport,
                    onShare = onShareToFriend,
                    onScanAgain = onScanAnother,
                    tagPrefix = "verdict"
                )

                HorizontalDivider(color = LabBorderBlue.copy(alpha = 0.6f))

                // Top 3 Reasons Why
                Text(
                    text = "TOP 3 REASONS WHY",
                    style = MaterialTheme.typography.labelLarge,
                    color = CharlyzonGold,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    result.reasons.take(3).forEachIndexed { idx, reason ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("${idx + 1}.", color = accentColor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Text(reason, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                // Safety Advice
                Surface(
                    color = LabElevatedSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "SAFE NEXT STEP",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = result.safetyAdvice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }

                // African Forensic Signs Matched
                if (result.africanSignsMatched.isNotEmpty()) {
                    Text(
                        text = "AFRICAN FORENSIC SIGNS TRIGGERED",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarningAmber
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        result.africanSignsMatched.forEach { sign ->
                            AssistChip(
                                onClick = {},
                                label = { Text(sign, style = MaterialTheme.typography.labelSmall) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = WarningAmberContainer,
                                    labelColor = WarningAmber
                                ),
                                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f))
                            )
                        }
                    }
                }

                // Technical Metadata & Watermarks (C2PA / SynthID / EXIF)
                Surface(
                    color = LabNavySurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LabBorderBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "METADATA & WATERMARK LAB (C2PA / SYNTHID / EXIF)",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                        Text(
                            text = result.watermarkStatus,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = result.metadataSummary,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }

                // Trust, Community Warning & Human Review Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReportToCommunity,
                        enabled = !reportedToCommunity,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("warn_community_button"),
                        border = BorderStroke(1.dp, if (reportedToCommunity) TextMuted else WarningAmber),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningAmber)
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (reportedToCommunity) "Warned All" else "Warn All Users",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onReportWrongHumanReview,
                        enabled = !reportedWrong,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("human_review_button"),
                        border = BorderStroke(1.dp, if (reportedWrong) TextMuted else NeonCyan),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)
                    ) {
                        Icon(Icons.Default.PersonSearch, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (reportedWrong) "Sent to Team" else AfricanForensicCatalog.localizedActionLabel(lang, "report"),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }

                // Privacy Guarantee + Scan Another
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = AfricanForensicCatalog.localizedActionLabel(lang, "privacy"),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "New Scan",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onScanAnother)
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("new_scan_button")
                    )
                }
            }
        }
    }
}
