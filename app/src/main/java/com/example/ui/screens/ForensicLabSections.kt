package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.example.data.DailyForensicCase
import com.example.data.ForensicLesson
import com.example.model.ForensicAnalysisResult
import com.example.model.ForensicVerdict
import com.example.model.MediaScanType
import com.example.model.ScanRecord
import com.example.ui.components.ResultActionGrid
import com.example.ui.components.confidenceLevelLabel
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.formatForensicResultForCopy
import com.example.ui.components.shortRealOrFakeVerdict
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralContainer
import com.example.ui.theme.CharlyzonGold
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepGreenContainer
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.LabBorderBlue
import com.example.ui.theme.LabCardSurface
import com.example.ui.theme.LabElevatedSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun AiHumanSplitMeter(
    aiPercent: Int,
    modifier: Modifier = Modifier
) {
    val safeAi = aiPercent.coerceIn(0, 100)
    val safeHuman = 100 - safeAi
    val aiColor = when {
        safeAi >= 60 -> AlertCoral
        safeAi >= 35 -> WarningAmber
        else -> NeonCyan
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$safeAi% AI, $safeHuman% Human",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = if (safeAi >= 50) AlertCoralContainer else DeepGreenContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (safeAi >= 50) "LIKELY AI" else "LIKELY HUMAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (safeAi >= 50) AlertCoral else NeonGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(NeonGreen)
        ) {
            if (safeAi > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(safeAi.toFloat().coerceAtLeast(1f))
                        .background(aiColor)
                )
            }
            if (safeHuman > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(safeHuman.toFloat().coerceAtLeast(1f))
                        .background(NeonGreen)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("AI: $safeAi%", style = MaterialTheme.typography.labelSmall, color = aiColor)
            Text("Human: $safeHuman%", style = MaterialTheme.typography.labelSmall, color = NeonGreen)
        }
    }
}

@Composable
internal fun CaseFilesSummaryBanner(
    caseCount: Int,
    onNewEvidenceCheck: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.FolderCopy, contentDescription = null, tint = NeonCyan)
                Column {
                    Text(
                        text = "CASE FILES ($caseCount)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Every saved check becomes a detective file",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Button(
                onClick = onNewEvidenceCheck,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = DeepSpaceNavy
                ),
                modifier = Modifier.height(48.dp)
            ) {
                Text("NEW CASE", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun EmptyCaseFilesCard(onStartEvidenceCheck: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.dp, LabBorderBlue),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.FolderCopy, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(36.dp))
            Text(
                text = "No Case Files Yet",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Check any photo, video, voice note, or text to save it here like a detective case file. (Turn Save History ON in Settings to keep files.)",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Button(
                onClick = onStartEvidenceCheck,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("OPEN EVIDENCE CHECKER", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun DetectiveCaseFileCard(
    record: ScanRecord,
    caseNumber: Int,
    onSharePdf: () -> Unit,
    onSpeak: () -> Unit,
    onScanAgain: () -> Unit = {}
) {
    val context = LocalContext.current
    val accent = when (record.verdict) {
        "REAL" -> NeonGreen
        "SUSPICIOUS" -> WarningAmber
        else -> AlertCoral
    }
    val isPhone = record.mediaType.equals("PHONE_NUMBER", ignoreCase = true)
    val confPct = record.confidenceScore.toInt().coerceIn(0, 100)
    val confLevel = confidenceLevelLabel(confPct)
    val verdictLine = shortRealOrFakeVerdict(record.verdict, isPhone)
    val dateText = remember(record.createdAt) {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(record.createdAt?.toDate() ?: Date())
    }
    val copySummary = remember(record, caseNumber) {
        buildString {
            appendLine("CHARLYZON AI SUPER DETECTOR — CASE #${caseNumber.toString().padStart(3, '0')}")
            appendLine(verdictLine)
            if (!isPhone) {
                val ai = record.aiProbability.toInt().coerceIn(0, 100)
                appendLine("Score: $ai% AI / Fake, ${100 - ai}% Real / Human")
            }
            appendLine("Confidence: $confLevel ($confPct%)")
            appendLine("Checked: ${record.inputLabel}")
            record.reasons.take(3).forEachIndexed { idx, r -> appendLine("${idx + 1}. $r") }
        }
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("case_file_card_$caseNumber")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = DeepCyanContainer,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CharlyzonGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "CASE #${caseNumber.toString().padStart(3, '0')} • $verdictLine",
                        style = MaterialTheme.typography.labelMedium,
                        color = CharlyzonGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(dateText, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Text(
                text = record.inputLabel.ifBlank { "Checked Evidence" },
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "CONFIDENCE: $confLevel ($confPct%)",
                style = MaterialTheme.typography.labelMedium,
                color = CharlyzonGold,
                fontWeight = FontWeight.Bold
            )
            if (!isPhone) {
                AiHumanSplitMeter(aiPercent = record.aiProbability.toInt())
            } else {
                Text(
                    text = "Phone Format Check Only — Owner Unverified",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarningAmber,
                    fontWeight = FontWeight.Bold
                )
            }
            record.reasons.take(3).forEachIndexed { idx, reason ->
                Text("${idx + 1}. $reason", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            if (record.contentHash.isNotBlank()) {
                Text(
                    text = "SHA-256: ${record.contentHash.take(20)}…",
                    style = MaterialTheme.typography.labelSmall,
                    color = CharlyzonGold
                )
            }
            OutlinedButton(
                onClick = onSpeak,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CharlyzonGold.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CharlyzonGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak case")
                Spacer(modifier = Modifier.width(6.dp))
                Text("SPEAK CASE RESULT", fontWeight = FontWeight.Bold)
            }
            ResultActionGrid(
                onCopyResult = { copyTextToClipboard(context, "Charlyzon Case #$caseNumber", copySummary, "Case copied!") },
                onSaveAsPdf = onSharePdf,
                onShare = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, copySummary)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Case Result"))
                },
                onScanAgain = onScanAgain,
                tagPrefix = "case_$caseNumber"
            )
        }
    }
}

@Composable
internal fun EvidenceCheckerCard(
    onCheckPhoto: () -> Unit,
    onCheckVideo: () -> Unit,
    onCheckVoice: () -> Unit,
    onCheckText: () -> Unit,
    onCheckLink: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.5.dp, NeonGreen.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "EVIDENCE CHECKER",
                style = MaterialTheme.typography.labelLarge,
                color = NeonGreen,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Pick any photo, video, voice note, text, or link to check if it is REAL or FAKE. Results save to Case Files when Save History is ON.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            Button(
                onClick = onCheckPhoto,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("lab_check_photo_button")
            ) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CHECK PHOTO EVIDENCE", fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCheckVideo,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, NeonCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("lab_check_video_button")
                ) {
                    Icon(Icons.Default.VideoFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("VIDEO", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onCheckVoice,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, NeonGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("lab_check_voice_button")
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("VOICE", fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCheckText,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NeonGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("lab_check_text_button")
                ) {
                    Icon(Icons.Default.Sms, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("TEXT / SMS", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onCheckLink,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NeonCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("lab_check_link_button")
                ) {
                    Icon(Icons.Default.Link, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("LINK / URL", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun AiSplitResultPanel(
    result: ForensicAnalysisResult,
    isSpeaking: Boolean,
    onSpeakToggle: () -> Unit,
    onGeneratePdf: () -> Unit,
    onScanAgain: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPhone = result.mediaType == MediaScanType.PHONE_NUMBER
    val confLevel = confidenceLevelLabel(result.confidenceScore)
    val verdictLine = shortRealOrFakeVerdict(result.verdict.wireValue, isPhone)
    val accent = when (result.verdict) {
        ForensicVerdict.REAL -> NeonGreen
        ForensicVerdict.SUSPICIOUS -> WarningAmber
        else -> AlertCoral
    }
    val copyBody = remember(result) { formatForensicResultForCopy(result) }
    Card(
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.5.dp, accent),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lab_result_panel")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = verdictLine,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = "CONFIDENCE: $confLevel (${result.confidenceScore}%)",
                    style = MaterialTheme.typography.labelMedium,
                    color = CharlyzonGold,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = result.headline,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (!isPhone) {
                AiHumanSplitMeter(aiPercent = result.aiProbability)
            }
            Text(
                text = "TOP 3 REASONS WHY",
                style = MaterialTheme.typography.labelLarge,
                color = CharlyzonGold,
                fontWeight = FontWeight.Bold
            )
            result.reasons.take(3).forEachIndexed { idx, reason ->
                Text("${idx + 1}. $reason", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
            Button(
                onClick = onSpeakToggle,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSpeaking) WarningAmber else CharlyzonGold,
                    contentColor = DeepSpaceNavy
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("lab_result_speak_button")
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Speak result"
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isSpeaking) "STOP VOICE" else "SPEAK RESULT", fontWeight = FontWeight.Bold)
            }
            ResultActionGrid(
                onCopyResult = { copyTextToClipboard(context, "Charlyzon Forensic Result", copyBody, "Result copied!") },
                onSaveAsPdf = onGeneratePdf,
                onShare = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, copyBody)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Forensic Result"))
                },
                onScanAgain = onScanAgain,
                tagPrefix = "lab_result"
            )
        }
    }
}

@Composable
internal fun AiDetectorLabPanel(
    latestResult: ForensicAnalysisResult?,
    latestRecord: ScanRecord?,
    onRunCheck: () -> Unit,
    onSharePdf: () -> Unit
) {
    val hasLive = latestResult != null || latestRecord != null
    val aiPct = when {
        latestResult != null -> latestResult.aiProbability
        latestRecord != null -> latestRecord.aiProbability.toInt()
        else -> 80
    }.coerceIn(0, 100)
    val label = when {
        latestResult != null -> "Latest Check: ${latestResult.inputLabel}"
        latestRecord != null -> "Latest Case File: ${latestRecord.inputLabel}"
        else -> "Example Preview: 80% AI, 20% Human (Run a real check below)"
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_detector_lab_panel")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonCyan)
                Text(
                    text = "AI DETECTOR (% AI vs % HUMAN)",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Surface(
                color = LabElevatedSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LabBorderBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    AiHumanSplitMeter(aiPercent = aiPct)
                }
            }
            Text(
                text = if (hasLive) {
                    "Tap PDF Report to share this exact ${aiPct}% AI, ${100 - aiPct}% Human result with your teacher or police."
                } else {
                    "Check any photo, video, voice note, or text in Evidence Checker to see its real AI vs Human score."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )
            Button(
                onClick = onRunCheck,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = DeepSpaceNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("CHECK NEW EVIDENCE", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onSharePdf,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, NeonCyan),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("forensic_ai_pdf_report_button")
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("MAKE PDF REPORT (TEACHER / POLICE)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun ForensicLessonCard(
    lesson: ForensicLesson,
    expanded: Boolean,
    onToggle: () -> Unit,
    onReadAloud: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.dp, if (expanded) NeonCyan else LabBorderBlue),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag(lesson.id)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = NeonCyan)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = NeonCyan
                )
            }
            Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = LabBorderBlue)
                    lesson.points.forEach { point ->
                        Text("• $point", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    Surface(
                        color = DeepGreenContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Takeaway: ${lesson.keyTakeaway}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGreen,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = onReadAloud,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, NeonCyan),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("READ LESSON ALOUD", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun DailyCaseMysteryCard(
    dailyCase: DailyForensicCase,
    caseNumberLabel: String,
    solvedToday: Boolean,
    streak: Int,
    onSolvedCorrectly: () -> Unit,
    onReadExplanation: (String) -> Unit
) {
    var selectedOption by remember(dailyCase.id) { mutableIntStateOf(-1) }
    val isCorrect = selectedOption == dailyCase.correctOptionIndex || solvedToday

    Card(
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.5.dp, if (isCorrect) NeonGreen else WarningAmber),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_case_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = WarningAmberContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$caseNumberLabel • ${dailyCase.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarningAmber,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Streak: $streak",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = NeonCyan)
                Text(
                    text = dailyCase.caseTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(dailyCase.scenario, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Surface(
                color = LabElevatedSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LabBorderBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("CLUES FOUND", style = MaterialTheme.typography.labelMedium, color = NeonCyan, fontWeight = FontWeight.Bold)
                    dailyCase.clues.forEach { clue ->
                        Text("• $clue", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
            Text(
                text = "SOLVE THE MYSTERY:",
                style = MaterialTheme.typography.labelLarge,
                color = NeonGreen,
                fontWeight = FontWeight.Bold
            )
            dailyCase.options.forEachIndexed { idx, optionText ->
                val picked = selectedOption == idx
                val rightAnswer = idx == dailyCase.correctOptionIndex
                val borderColor = when {
                    isCorrect && rightAnswer -> NeonGreen
                    picked && !rightAnswer -> AlertCoral
                    else -> LabBorderBlue
                }
                val bgColor = when {
                    isCorrect && rightAnswer -> DeepGreenContainer
                    picked && !rightAnswer -> AlertCoralContainer
                    else -> LabElevatedSurface
                }
                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isCorrect) {
                            selectedOption = idx
                            if (idx == dailyCase.correctOptionIndex && !solvedToday) {
                                onSolvedCorrectly()
                            }
                        }
                        .testTag("daily_case_option_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = ('A' + idx).toString() + ".",
                            color = if (isCorrect && rightAnswer) NeonGreen else NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCorrect && rightAnswer) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = NeonGreen)
                        }
                    }
                }
            }
            if (isCorrect) {
                Surface(
                    color = DeepGreenContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, NeonGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "CASE SOLVED! Come back tomorrow for a new mystery.",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(dailyCase.explanation, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        OutlinedButton(
                            onClick = { onReadExplanation("Case solved! ${dailyCase.explanation}") },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, NeonCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("READ EXPLANATION")
                        }
                    }
                }
            } else if (selectedOption >= 0) {
                Text(
                    text = "Not quite — look closely at the clues and try another answer!",
                    style = MaterialTheme.typography.bodySmall,
                    color = AlertCoral,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
