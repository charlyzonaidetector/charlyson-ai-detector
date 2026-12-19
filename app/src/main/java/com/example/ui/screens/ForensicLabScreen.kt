package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AfricanForensicCatalog
import com.example.data.ForensicLabCatalog
import com.example.forensic.ForensicPdfReportGenerator
import com.example.model.AppLanguage
import com.example.model.MediaScanType
import com.example.model.ScanRecord
import com.example.ui.components.CharlyzonBrandedHeader
import com.example.ui.components.ForensicLabBackground
import com.example.ui.components.ForensicScanningRadar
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
import com.example.viewmodel.ScanUiState
import com.example.viewmodel.StreamState

enum class ForensicLabTab(val label: String, val tag: String) {
    CASE_FILES("Case Files", "lab_tab_case_files"),
    EVIDENCE("Evidence", "lab_tab_evidence"),
    AI_DETECTOR("AI Detector", "lab_tab_ai_detector"),
    LEARN("Learn", "lab_tab_learn"),
    DAILY_CASE("Daily Case", "lab_tab_daily_case")
}

@Composable
fun ForensicLabScreen(
    historyState: StreamState<List<ScanRecord>>,
    scanState: ScanUiState,
    selectedLanguage: AppLanguage,
    isSignedIn: Boolean,
    isSpeaking: Boolean,
    scanSoundEnabled: Boolean,
    dailyCaseSolvedToday: Boolean,
    dailyCaseStreak: Int,
    onToggleScanSound: () -> Unit,
    onPickMediaUri: (Uri, MediaScanType) -> Unit,
    onSubmitTextOrLink: (String, MediaScanType) -> Unit,
    onSpeakText: (String, AppLanguage) -> Unit,
    onStopSpeak: () -> Unit,
    onMarkDailyCaseSolved: () -> Unit,
    onOpenOfflineChecklist: () -> Unit,
    onOpenAccountSync: () -> Unit,
    onOpenHelperChat: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf(ForensicLabTab.CASE_FILES) }
    var textDialogType by remember { mutableStateOf<MediaScanType?>(null) }
    var textDraft by remember { mutableStateOf("") }
    var expandedLessonId by remember { mutableStateOf(ForensicLabCatalog.lessons.first().id) }

    val caseFiles = (historyState as? StreamState.Success)?.data.orEmpty()
    val todayCase = remember { ForensicLabCatalog.todayDailyCase() }
    val todayCaseLabel = remember { ForensicLabCatalog.todayCaseNumberLabel() }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            activeTab = ForensicLabTab.EVIDENCE
            onPickMediaUri(uri, MediaScanType.PHOTO)
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            activeTab = ForensicLabTab.EVIDENCE
            onPickMediaUri(uri, MediaScanType.VIDEO)
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            activeTab = ForensicLabTab.EVIDENCE
            onPickMediaUri(uri, MediaScanType.AUDIO)
        }
    }

    ForensicLabBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("forensic_lab_screen"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                CharlyzonBrandedHeader(
                    title = "FORENSIC LAB",
                    subtitle = "Case Files • Evidence • AI % • PDF • Learn • Daily Case",
                    onBack = onBack,
                    backTestTag = "forensic_lab_back_button"
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForensicLabTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { activeTab = tab },
                            modifier = Modifier.testTag(tab.tag),
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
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

            when (activeTab) {
                ForensicLabTab.CASE_FILES -> {
                    item {
                        CaseFilesSummaryBanner(
                            caseCount = caseFiles.size,
                            onNewEvidenceCheck = { activeTab = ForensicLabTab.EVIDENCE }
                        )
                    }
                    if (caseFiles.isEmpty()) {
                        item {
                            EmptyCaseFilesCard(
                                onStartEvidenceCheck = { activeTab = ForensicLabTab.EVIDENCE }
                            )
                        }
                    } else {
                        itemsIndexed(caseFiles, key = { _, rec -> rec.id }) { index, record ->
                            val caseNumber = caseFiles.size - index
                            DetectiveCaseFileCard(
                                record = record,
                                caseNumber = caseNumber,
                                onSharePdf = {
                                    ForensicPdfReportGenerator.generateAndShareFromRecord(
                                        context = context,
                                        record = record,
                                        caseIndex = caseNumber
                                    )
                                },
                                onSpeak = {
                                    val lang = AppLanguage.fromCode(record.language)
                                    val aiPct = record.aiProbability.toInt().coerceIn(0, 100)
                                    val humanPct = (100 - aiPct).coerceIn(0, 100)
                                    val msg = if (record.mediaType.equals("PHONE_NUMBER", ignoreCase = true)) {
                                        record.reasons.firstOrNull().orEmpty()
                                    } else {
                                        "Case $caseNumber. $aiPct percent AI, $humanPct percent Human. ${record.reasons.firstOrNull().orEmpty()}"
                                    }
                                    onSpeakText(msg, lang)
                                },
                                onScanAgain = { activeTab = ForensicLabTab.EVIDENCE }
                            )
                        }
                    }
                }

                ForensicLabTab.EVIDENCE -> {
                    item {
                        EvidenceCheckerCard(
                            onCheckPhoto = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onCheckVideo = {
                                videoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            onCheckVoice = {
                                audioPicker.launch(arrayOf("audio/*"))
                            },
                            onCheckText = {
                                textDraft = ""
                                textDialogType = MediaScanType.TEXT
                            },
                            onCheckLink = {
                                textDraft = ""
                                textDialogType = MediaScanType.LINK
                            }
                        )
                    }

                    item {
                        when (scanState) {
                            is ScanUiState.Checking -> {
                                ForensicScanningRadar(
                                    label = scanState.label,
                                    checkingText = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "checking"),
                                    privacyText = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "privacy"),
                                    scanSoundEnabled = scanSoundEnabled,
                                    onToggleScanSound = onToggleScanSound
                                )
                            }
                            is ScanUiState.ResultReady -> {
                                AiSplitResultPanel(
                                    result = scanState.result,
                                    isSpeaking = isSpeaking,
                                    onSpeakToggle = {
                                        if (isSpeaking) onStopSpeak()
                                        else onSpeakText(scanState.result.spokenSummary, scanState.result.language)
                                    },
                                    onGeneratePdf = {
                                        ForensicPdfReportGenerator.generateAndShareFromResult(
                                            context = context,
                                            result = scanState.result
                                        )
                                    },
                                    onScanAgain = {
                                        textDraft = ""
                                        textDialogType = MediaScanType.TEXT
                                    }
                                )
                            }
                            is ScanUiState.Error -> {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                                    border = BorderStroke(1.dp, NeonCyan),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = scanState.message,
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                            is ScanUiState.LimitReached -> {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                                    border = BorderStroke(1.5.dp, NeonCyan),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "5 FREE checks completed! Return to the Detect screen to upgrade to PRO with M-Pesa or Payoneer.",
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                            ScanUiState.Idle -> Unit
                        }
                    }
                }

                ForensicLabTab.AI_DETECTOR -> {
                    item {
                        val readyResult = (scanState as? ScanUiState.ResultReady)?.result
                        val latestRecord = caseFiles.firstOrNull()
                        AiDetectorLabPanel(
                            latestResult = readyResult,
                            latestRecord = latestRecord,
                            onRunCheck = { activeTab = ForensicLabTab.EVIDENCE },
                            onSharePdf = {
                                when {
                                    readyResult != null -> ForensicPdfReportGenerator.generateAndShareFromResult(
                                        context = context,
                                        result = readyResult
                                    )
                                    latestRecord != null -> ForensicPdfReportGenerator.generateAndShareFromRecord(
                                        context = context,
                                        record = latestRecord,
                                        caseIndex = caseFiles.size
                                    )
                                    else -> Toast.makeText(
                                        context,
                                        "Check a photo, video, or text first to make a PDF report.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }
                }

                ForensicLabTab.LEARN -> {
                    itemsIndexed(ForensicLabCatalog.lessons, key = { _, l -> l.id }) { _, lesson ->
                        ForensicLessonCard(
                            lesson = lesson,
                            expanded = expandedLessonId == lesson.id,
                            onToggle = {
                                expandedLessonId = if (expandedLessonId == lesson.id) "" else lesson.id
                            },
                            onReadAloud = {
                                val speech = "${lesson.title}. ${lesson.summary} ${lesson.points.joinToString(" ")} Takeaway: ${lesson.keyTakeaway}"
                                onSpeakText(speech, selectedLanguage)
                            }
                        )
                    }
                }

                ForensicLabTab.DAILY_CASE -> {
                    item {
                        DailyCaseMysteryCard(
                            dailyCase = todayCase,
                            caseNumberLabel = todayCaseLabel,
                            solvedToday = dailyCaseSolvedToday,
                            streak = dailyCaseStreak,
                            onSolvedCorrectly = {
                                onMarkDailyCaseSolved()
                                Toast.makeText(context, "Case Solved! Great detective work!", Toast.LENGTH_SHORT).show()
                            },
                            onReadExplanation = { text ->
                                onSpeakText(text, selectedLanguage)
                            }
                        )
                    }
                }
            }

            // Shared quick lab shortcuts matching the main Charlyzon app
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                    border = BorderStroke(1.dp, LabBorderBlue),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MORE LAB TOOLS",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenOfflineChecklist,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, NeonCyan),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.CloudOff, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Offline 36", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onOpenAccountSync,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, NeonGreen),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = DeepGreenContainer,
                                    contentColor = NeonGreen
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSignedIn) "Synced" else "Cloud Sync", maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenHelperChat,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, LabBorderBlue),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = LabElevatedSurface,
                                contentColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Forum, contentDescription = null, tint = NeonGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ASK CHARLYZON AI", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    val activeTextType = textDialogType
    if (activeTextType != null) {
        AlertDialog(
            onDismissRequest = { textDialogType = null },
            containerColor = LabCardSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = if (activeTextType == MediaScanType.LINK) "Check Link or URL" else "Check Text / SMS",
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = textDraft,
                    onValueChange = { textDraft = it },
                    placeholder = {
                        Text(if (activeTextType == MediaScanType.LINK) "Paste any website link or URL..." else "Paste suspicious message or phone number...")
                    },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lab_evidence_text_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val submitted = textDraft
                        textDialogType = null
                        activeTab = ForensicLabTab.EVIDENCE
                        onSubmitTextOrLink(submitted, activeTextType)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = DeepSpaceNavy
                    ),
                    modifier = Modifier.testTag("lab_evidence_scan_button")
                ) {
                    Text("CHECK NOW", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { textDialogType = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
