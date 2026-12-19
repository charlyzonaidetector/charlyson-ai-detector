package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.forensic.ForensicPdfReportGenerator
import com.example.model.AppLanguage
import com.example.model.HumanReviewTicket
import com.example.model.ScanRecord
import com.example.ui.components.CharlyzonBrandedHeader
import com.example.ui.components.ForensicLabBackground
import com.example.ui.components.ResultActionGrid
import com.example.ui.components.confidenceLevelLabel
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.shortRealOrFakeVerdict
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CharlyzonGold
import com.example.ui.theme.LabBorderBlue
import com.example.ui.theme.LabCardSurface
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.StreamState

@Composable
fun HistoryScreen(
    historyState: StreamState<List<ScanRecord>>,
    humanReviewsState: StreamState<List<HumanReviewTicket>>,
    onSpeakText: (String, AppLanguage) -> Unit,
    onScanAgain: () -> Unit = {}
) {
    val context = LocalContext.current

    ForensicLabBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                CharlyzonBrandedHeader(
                    title = "FORENSIC SCAN HISTORY",
                    subtitle = "Save History ON/OFF & Delete anytime in Settings"
                )
            }

            when (historyState) {
                is StreamState.Loading -> {
                    item {
                        CircularProgressIndicator(color = CharlyzonGold)
                    }
                }
                is StreamState.Error -> {
                    item {
                        Text(historyState.message, style = MaterialTheme.typography.bodyMedium, color = AlertCoral)
                    }
                }
                is StreamState.Success -> {
                    val items = historyState.data
                    if (items.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                                border = BorderStroke(1.dp, LabBorderBlue),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = CharlyzonGold)
                                    Text(
                                        text = "Your checked photos, videos, voice notes, text, links, and numbers will appear here.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(items, key = { _, rec -> rec.id }) { idx, record ->
                            val caseNumber = items.size - idx
                            val isPhone = record.mediaType.equals("PHONE_NUMBER", ignoreCase = true)
                            val verdictColor = when (record.verdict) {
                                "REAL" -> NeonGreen
                                "SUSPICIOUS" -> WarningAmber
                                else -> AlertCoral
                            }
                            val verdictLine = shortRealOrFakeVerdict(record.verdict, isPhone)
                            val confPct = record.confidenceScore.toInt().coerceIn(0, 100)
                            val confLevel = confidenceLevelLabel(confPct)
                            val lang = AppLanguage.fromCode(record.language)
                            val copySummary = remember(record, caseNumber) {
                                buildString {
                                    appendLine("CHARLYZON AI SUPER DETECTOR")
                                    appendLine("$verdictLine • ${record.aiProbability}% AI/Fake")
                                    appendLine("Confidence: $confLevel ($confPct%)")
                                    appendLine("Checked: ${record.inputLabel}")
                                    record.reasons.take(3).forEachIndexed { rIdx, r -> appendLine("${rIdx + 1}. $r") }
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                                border = BorderStroke(1.5.dp, verdictColor.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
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
                                            color = verdictColor.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, verdictColor.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = "$verdictLine • ${record.aiProbability}%",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = verdictColor,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = "CONFIDENCE: $confLevel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CharlyzonGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(record.inputLabel, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${record.mediaType} • $confPct% Confidence",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CharlyzonGold
                                    )
                                    record.reasons.take(3).forEachIndexed { rIdx, reason ->
                                        Text("${rIdx + 1}. $reason", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                    if (record.humanReviewRequested) {
                                        Text(
                                            text = "Human Forensic Review Requested",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarningAmber
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val prefix = if (record.verdict == "REAL") lang.realVoicePrefix else lang.fakeVoicePrefix
                                            val msg = "$prefix ${record.reasons.firstOrNull().orEmpty()}"
                                            onSpeakText(msg, lang)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, CharlyzonGold.copy(alpha = 0.65f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CharlyzonGold),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak history verdict")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("SPEAK RESULT", fontWeight = FontWeight.Bold)
                                    }
                                    ResultActionGrid(
                                        onCopyResult = { copyTextToClipboard(context, "Charlyzon History Result", copySummary, "Result copied!") },
                                        onSaveAsPdf = {
                                            ForensicPdfReportGenerator.generateAndShareFromRecord(
                                                context = context,
                                                record = record,
                                                caseIndex = caseNumber
                                            )
                                        },
                                        onShare = {
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                putExtra(Intent.EXTRA_TEXT, copySummary)
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Forensic Result"))
                                        },
                                        onScanAgain = onScanAgain,
                                        tagPrefix = "history_${record.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (humanReviewsState is StreamState.Success && humanReviewsState.data.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "HUMAN REVIEW TICKETS",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarningAmber
                    )
                }
                items(humanReviewsState.data, key = { it.id }) { ticket ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Status: ${ticket.status}", style = MaterialTheme.typography.labelMedium, color = WarningAmber)
                            Text(ticket.reason, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
