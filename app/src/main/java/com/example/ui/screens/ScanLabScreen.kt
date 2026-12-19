package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AfricanForensicCatalog
import com.example.model.AppLanguage
import com.example.model.ForensicVerdict
import com.example.model.MediaScanType
import com.example.model.PaymentMode
import com.example.model.UserProfile
import com.example.forensic.ForensicPdfReportGenerator
import com.example.forensic.RobotScanSoundPlayer
import com.example.ui.components.CharlyzonShieldBadge
import com.example.ui.components.ForensicLabBackground
import com.example.ui.components.ForensicScanningRadar
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.ScanSoundToggleChip
import com.example.ui.components.ShareThisAppButton
import com.example.ui.components.SocialShareChannel
import com.example.ui.components.VerdictResultCard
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
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.viewmodel.FREE_DAILY_CHECK_LIMIT
import com.example.viewmodel.ScanUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScanLabScreen(
    userProfile: UserProfile?,
    isSignedIn: Boolean,
    selectedLanguage: AppLanguage,
    selectedRegion: String,
    scanState: ScanUiState,
    isSpeaking: Boolean,
    remainingFreeChecks: Int,
    mediaAccessGranted: Boolean,
    isOnline: Boolean,
    pendingOfflineSyncCount: Int,
    selectedPaymentMode: PaymentMode = PaymentMode.M_PESA,
    isProUnlocked: Boolean = false,
    onSelectLanguage: (AppLanguage) -> Unit,
    onPickMediaUri: (android.net.Uri, MediaScanType) -> Unit,
    onPickAnyFileUri: (android.net.Uri) -> Unit,
    onAllowAllMedia: () -> Unit,
    onSubmitTextOrLink: (String, MediaScanType) -> Unit,
    onSpeakText: (String, AppLanguage) -> Unit,
    onStopSpeak: () -> Unit,
    onReportWrongAndHumanReview: (String) -> Unit,
    onReportToCommunity: (String, String) -> Unit,
    onResetScan: () -> Unit,
    onOpenAccountSync: () -> Unit,
    onOpenPaymentModes: () -> Unit = {},
    onSelectMpesaPayment: () -> Unit = onOpenPaymentModes,
    onSelectPayoneerPayment: () -> Unit = onOpenPaymentModes,
    onOpenHelperChat: () -> Unit,
    onOpenOfflineChecklist: () -> Unit,
    showFreeAttemptsDialog: Boolean = false,
    onShowFreeAttemptsDialog: () -> Unit = {},
    onDismissFreeAttemptsDialog: () -> Unit = {},
    scanSoundEnabled: Boolean = true,
    onToggleScanSound: () -> Unit = {},
    onOpenForensicLab: () -> Unit = {}
) {
    val context = LocalContext.current
    val scanSoundPlayer = remember { RobotScanSoundPlayer() }
    val isScanningNow = scanState is ScanUiState.Checking

    DisposableEffect(isScanningNow, scanSoundEnabled) {
        if (isScanningNow && scanSoundEnabled) {
            scanSoundPlayer.startLooping()
        } else {
            scanSoundPlayer.stop()
        }
        onDispose {
            scanSoundPlayer.stop()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            scanSoundPlayer.release()
        }
    }

    var activePhotoTarget by remember { mutableStateOf(MediaScanType.PHOTO) }
    var textInputDialogType by remember { mutableStateOf<MediaScanType?>(null) }
    var textDraft by remember { mutableStateOf("") }
    var showBigCheckChooser by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewReasonDraft by remember { mutableStateOf("") }
    var showCommunityDialog by remember { mutableStateOf(false) }
    var communityTitleDraft by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickMediaUri(uri, activePhotoTarget)
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickMediaUri(uri, MediaScanType.VIDEO)
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onPickMediaUri(uri, MediaScanType.AUDIO)
        }
    }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onPickMediaUri(uri, MediaScanType.DOCUMENT)
        }
    }

    val anyFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onPickAnyFileUri(uri)
        }
    }

    val launchAnyFileChooser = {
        anyFilePicker.launch(
            arrayOf("image/*", "video/*", "audio/*", "application/pdf", "text/plain")
        )
    }

    ForensicLabBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Offline Mode Banner when Wi-Fi / Internet is unavailable
            if (!isOnline || pendingOfflineSyncCount > 0) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = WarningAmberContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, WarningAmber),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenOfflineChecklist)
                            .testTag("offline_mode_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.CloudOff, contentDescription = "Offline Mode", tint = WarningAmber)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (!isOnline) {
                                        "Offline Mode - Checking with Signs"
                                    } else {
                                        "$pendingOfflineSyncCount offline scan(s) ready to sync"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WarningAmber,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "No Wi-Fi needed: 36 Signs Checklist active. Results save locally & send when online.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 1. TOP: CHARLYZON AI SUPER DETECTOR LOGO (Shield with Glowing Eye) + SLOGAN
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    if (!isProUnlocked && remainingFreeChecks <= 0) {
                                        onShowFreeAttemptsDialog()
                                    } else if (isProUnlocked) {
                                        Toast.makeText(context, "PRO Unlimited active!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "$remainingFreeChecks free check(s) left today.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                color = if (!isProUnlocked && remainingFreeChecks <= 0) WarningAmberContainer else DeepGreenContainer,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (!isProUnlocked && remainingFreeChecks <= 0) WarningAmber else NeonGreen.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("top_plan_payment_badge")
                            ) {
                                Text(
                                    text = when {
                                        isProUnlocked -> "PRO UNLIMITED ACTIVE"
                                        userProfile?.testUnlimitedEnabled == true -> "FREE TEST MODE"
                                        remainingFreeChecks > 0 -> "$remainingFreeChecks/$FREE_DAILY_CHECK_LIMIT FREE CHECKS"
                                        else -> "0/$FREE_DAILY_CHECK_LIMIT FREE • GO PRO"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (!isProUnlocked && remainingFreeChecks <= 0) WarningAmber else NeonGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }

                            Surface(
                                onClick = onOpenForensicLab,
                                color = if (isSignedIn) DeepCyanContainer else LabElevatedSurface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.75f)),
                                modifier = Modifier.testTag("top_sync_badge")
                            ) {
                                Text(
                                    text = "FORENSIC LAB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        CharlyzonShieldBadge(size = 86.dp)

                        Text(
                            text = "CHARLYZON AI SUPER DETECTOR",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "slogan"),
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonGreen,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SCAN MELODY SOUNDTRACK",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            ScanSoundToggleChip(
                                enabled = scanSoundEnabled,
                                onToggle = onToggleScanSound,
                                testTag = "home_sound_toggle_button"
                            )
                        }

                        LanguageSelectorRow(
                            selectedLanguage = selectedLanguage,
                            onSelectLanguage = onSelectLanguage
                        )
                    }
                }
            }

            // Pro Bar: NEVER shown right after Privacy Policy or during the 5 free checks.
            // Shown ONLY after all 5 free checks are finished and user tries a 6th check.
            if (!isProUnlocked && (scanState is ScanUiState.LimitReached || showFreeAttemptsDialog)) {
                item {
                    ProUpgradeBarCard(
                        onPayMpesa = onSelectMpesaPayment,
                        onPayPayoneer = onSelectPayoneerPayment,
                        tag = "detect_pro_upgrade_bar"
                    )
                }
            }

            // 2. BIG BUTTON: CHECK PHOTO / VIDEO / VOICE / DOCUMENT
            item {
                Button(
                    onClick = { showBigCheckChooser = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .testTag("big_check_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = DeepSpaceNavy
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Radar,
                        contentDescription = "Check media",
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "CHECK PHOTO / VIDEO / VOICE / DOCUMENT",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onOpenHelperChat,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("ask_charlyzon_ai_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, NeonGreen),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DeepGreenContainer,
                        contentColor = NeonGreen
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Forum,
                        contentDescription = "Ask Charlyzon AI",
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "ASK CHARLYZON AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 3. MIDDLE: SCIENTIFIC UPLOAD BOX
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("middle_upload_box"),
                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                    border = BorderStroke(1.5.dp, NeonGreen.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(DeepSpaceNavy.copy(alpha = 0.7f))
                                .border(
                                    width = 1.5.dp,
                                    color = NeonCyan.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    activePhotoTarget = MediaScanType.PHOTO
                                    imagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .padding(vertical = 18.dp, horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = "Upload box",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "UPLOAD BOX — TAP TO SCAN FILE",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "privacy"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonGreen,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            maxItemsInEachRow = 3,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UploadMiniButton(
                                label = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "photo"),
                                icon = Icons.Default.Image,
                                accent = NeonCyan,
                                tag = "btn_scan_photo",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    activePhotoTarget = MediaScanType.PHOTO
                                    imagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                            UploadMiniButton(
                                label = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "video"),
                                icon = Icons.Default.VideoFile,
                                accent = NeonCyan,
                                tag = "btn_scan_video",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    videoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                }
                            )
                            UploadMiniButton(
                                label = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "voice"),
                                icon = Icons.Default.AudioFile,
                                accent = NeonGreen,
                                tag = "btn_scan_voice",
                                modifier = Modifier.weight(1f),
                                onClick = { audioPicker.launch(arrayOf("audio/*")) }
                            )
                            UploadMiniButton(
                                label = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "doc"),
                                icon = Icons.Default.Description,
                                accent = WarningAmber,
                                tag = "btn_scan_doc",
                                modifier = Modifier.weight(1f),
                                onClick = { documentPicker.launch(arrayOf("application/pdf", "image/*", "text/plain")) }
                            )
                            UploadMiniButton(
                                label = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "mpesa"),
                                icon = Icons.Default.AccountBalanceWallet,
                                accent = NeonGreen,
                                tag = "btn_scan_mpesa",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    activePhotoTarget = MediaScanType.MPESA_SCREENSHOT
                                    imagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                            UploadMiniButton(
                                label = AfricanForensicCatalog.localizedActionLabel(selectedLanguage, "link"),
                                icon = Icons.Default.Link,
                                accent = NeonCyan,
                                tag = "btn_scan_link",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    textDraft = ""
                                    textInputDialogType = MediaScanType.LINK
                                }
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                if (!mediaAccessGranted) onAllowAllMedia()
                                launchAnyFileChooser()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_scan_any_file"),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.75f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pick Any File (Gallery, WhatsApp, Downloads)")
                        }

                        OutlinedButton(
                            onClick = {
                                textDraft = ""
                                textInputDialogType = MediaScanType.TEXT
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_scan_text"),
                            border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen)
                        ) {
                            Icon(Icons.Default.Sms, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Paste Text / SMS / Any World Phone Number")
                        }
                    }
                }
            }

            // 4. BOTTOM: RESULT BOX (REAL or AI + %)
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
                        val result = scanState.result
                        val exactSocialText = if (result.mediaType == MediaScanType.PHONE_NUMBER) {
                            "I checked with CHARLYZON AI SUPER DETECTOR - ${result.safetyAdvice}"
                        } else {
                            val verdictText = when (result.verdict) {
                                ForensicVerdict.REAL -> "${100 - result.aiProbability}% REAL"
                                ForensicVerdict.SCAM_ALERT -> "${result.aiProbability}% KNOWN SCAM"
                                else -> "${result.aiProbability}% AI FAKE"
                            }
                            "I checked with CHARLYZON AI SUPER DETECTOR - This is $verdictText! Check yours on CHARLYZON AI SUPER DETECTOR."
                        }

                        VerdictResultCard(
                            result = result,
                            isSpeaking = isSpeaking,
                            reportedWrong = scanState.reportedWrong,
                            reportedToCommunity = scanState.reportedToCommunity,
                            onSpeakToggle = {
                                if (isSpeaking) onStopSpeak()
                                else onSpeakText(result.spokenSummary, result.language)
                            },
                            onShareToFriend = {
                                val shareBody = buildString {
                                    appendLine(exactSocialText)
                                    appendLine()
                                    appendLine("Checked: ${result.inputLabel}")
                                    result.reasons.take(3).forEach { appendLine("- $it") }
                                    appendLine("Advice: ${result.safetyAdvice}")
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, shareBody)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Forensic Result"))
                            },
                            onShareSocial = { channel ->
                                launchSocialShare(context, channel, exactSocialText)
                            },
                            onReportToCommunity = {
                                communityTitleDraft = result.headline
                                showCommunityDialog = true
                            },
                            onReportWrongHumanReview = {
                                reviewReasonDraft = ""
                                showReviewDialog = true
                            },
                            onScanAnother = onResetScan,
                            onGeneratePdfReport = {
                                ForensicPdfReportGenerator.generateAndShareFromResult(context, result)
                            }
                        )
                    }

                    is ScanUiState.LimitReached -> {
                        ProUpgradeBarCard(
                            onPayMpesa = onSelectMpesaPayment,
                            onPayPayoneer = onSelectPayoneerPayment,
                            tag = "bottom_result_box"
                        )
                    }

                    is ScanUiState.Error -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = AlertCoralContainer),
                            border = BorderStroke(1.dp, AlertCoral),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bottom_result_box")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("FORENSIC RESULT BOX — ERROR", style = MaterialTheme.typography.labelLarge, color = AlertCoral)
                                Text(scanState.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                OutlinedButton(
                                    onClick = onResetScan,
                                    border = BorderStroke(1.dp, NeonCyan),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Reset Scanner")
                                }
                            }
                        }
                    }

                    ScanUiState.Idle -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                            border = BorderStroke(1.5.dp, LabBorderBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bottom_result_box")
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Shield, contentDescription = null, tint = NeonCyan)
                                        Text(
                                            text = "RESULT BOX: REAL OR AI + %",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NeonCyan
                                        )
                                    }
                                    Surface(
                                        color = LabElevatedSurface,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "STANDBY",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonGreen,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = DeepSpaceNavy,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                                        modifier = Modifier.size(76.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "-- %",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = NeonCyan,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Waiting for Upload",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Result will show REAL or AI (e.g. 92% AI), exact reasons (hands, eyes, M-Pesa font, voice breath), EXIF/C2PA/SynthID & voice readout.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Big Button Quick Picker Dialog
    if (showBigCheckChooser) {
        AlertDialog(
            onDismissRequest = { showBigCheckChooser = false },
            containerColor = LabCardSurface,
            title = { Text("Choose What To Check", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChooserRow("Check Photo / M-Pesa Screenshot", Icons.Default.Image) {
                        showBigCheckChooser = false
                        activePhotoTarget = MediaScanType.PHOTO
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    ChooserRow("Check Video (Deepfake Detector)", Icons.Default.VideoFile) {
                        showBigCheckChooser = false
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    }
                    ChooserRow("Check Voice Note / Audio", Icons.Default.AudioFile) {
                        showBigCheckChooser = false
                        audioPicker.launch(arrayOf("audio/*"))
                    }
                    ChooserRow("Check Document / PDF / ID / Certificate", Icons.Default.Description) {
                        showBigCheckChooser = false
                        documentPicker.launch(arrayOf("application/pdf", "image/*", "text/plain"))
                    }
                    ChooserRow("Check Link / URL, SMS or World Phone Number", Icons.Default.Link) {
                        showBigCheckChooser = false
                        textDraft = ""
                        textInputDialogType = MediaScanType.LINK
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBigCheckChooser = false }) {
                    Text("Close", color = NeonCyan)
                }
            }
        )
    }

    // Paste Link or Text Dialog
    val activeType = textInputDialogType
    if (activeType != null) {
        AlertDialog(
            onDismissRequest = { textInputDialogType = null },
            containerColor = LabCardSurface,
            title = {
                Text(
                    text = if (activeType == MediaScanType.LINK) {
                        "Check Link, SMS or Phone Number"
                    } else {
                        "Paste Text, SMS or Any Country Phone Number"
                    },
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (activeType == MediaScanType.LINK) {
                            "Paste any link, promo URL, or phone number from any country worldwide to inspect scam risk & phone format."
                        } else {
                            "Paste any SMS, WhatsApp message, job/loan offer, or phone number from ANY country in the world."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = textDraft,
                        onValueChange = { textDraft = it },
                        placeholder = {
                            Text(if (activeType == MediaScanType.LINK) "Paste website link or world phone number..." else "Paste SMS, news, or +254 / +44 / +1 / +91...")
                        },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("text_link_input_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val submitted = textDraft
                        textInputDialogType = null
                        onSubmitTextOrLink(submitted, activeType)
                    },
                    modifier = Modifier.testTag("submit_text_link_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceNavy)
                ) {
                    Text("Scan Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { textInputDialogType = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            containerColor = LabCardSurface,
            title = { Text("Report Wrong Verdict / Human Review", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Send this hard case to our human forensic team (without storing your private photo).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = reviewReasonDraft,
                        onValueChange = { reviewReasonDraft = it },
                        label = { Text("Why does this result look wrong?") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val reason = reviewReasonDraft.ifBlank { "Needs human forensic specialist verification" }
                        val currentResult = (scanState as? ScanUiState.ResultReady)?.result
                        showReviewDialog = false
                        onReportWrongAndHumanReview(reason)
                        val reportBody = buildString {
                            appendLine("CHARLYZON AI SUPER DETECTOR — WRONG VERDICT / HUMAN REVIEW REPORT")
                            appendLine()
                            if (currentResult != null) {
                                appendLine("Checked Item: ${currentResult.inputLabel}")
                                appendLine("Media Type: ${currentResult.mediaType.label}")
                                appendLine("Verdict Shown: ${currentResult.aiProbability}% ${currentResult.verdict.name}")
                                appendLine("File Hash: ${currentResult.contentHash}")
                            }
                            appendLine("User Reason:")
                            appendLine(reason)
                        }
                        launchSupportEmail(
                            context = context,
                            subject = "CHARLYZON AI Report: ${currentResult?.headline ?: "Verdict Review"}",
                            body = reportBody
                        )
                    },
                    modifier = Modifier.testTag("submit_report_review_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceNavy)
                ) {
                    Text("Submit Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showCommunityDialog) {
        AlertDialog(
            onDismissRequest = { showCommunityDialog = false },
            containerColor = LabCardSurface,
            title = { Text("Warn All Community Users", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Flagging this hash warns everyone in $selectedRegion and worldwide when they check the same scam file.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = communityTitleDraft,
                        onValueChange = { communityTitleDraft = it },
                        label = { Text("Short Scam Alert Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCommunityDialog = false
                        onReportToCommunity(selectedRegion, communityTitleDraft)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningAmber, contentColor = DeepSpaceNavy)
                ) {
                    Text("Post Alert")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCommunityDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showFreeAttemptsDialog && !isProUnlocked) {
        AlertDialog(
            onDismissRequest = onDismissFreeAttemptsDialog,
            containerColor = LabCardSurface,
            icon = {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = WarningAmber
                )
            },
            title = {
                Text(
                    text = "5 Free Checks Finished — Go PRO",
                    color = WarningAmber,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("free_attempts_dialog_title")
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "You have used all $FREE_DAILY_CHECK_LIMIT FREE checks. Upgrade to PRO for only Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} per month for unlimited checks.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Button(
                        onClick = onSelectMpesaPayment,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = DeepSpaceNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("dialog_pay_mpesa_button")
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pay with M-Pesa — Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onSelectPayoneerPayment,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = DeepSpaceNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("dialog_pay_payoneer_button")
                    ) {
                        Icon(Icons.Default.CreditCard, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pay with Payoneer — Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onDismissFreeAttemptsDialog,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("dialog_close_pro_button")
                ) {
                    Text(
                        text = "Close",
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }
}

@Composable
private fun ProUpgradeBarCard(
    onPayMpesa: () -> Unit,
    onPayPayoneer: () -> Unit,
    tag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
        border = BorderStroke(1.5.dp, WarningAmber),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = "PRO Upgrade",
                    tint = WarningAmber
                )
                Text(
                    text = "GO PRO — KSH ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} / MONTH",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarningAmber,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Your 5 FREE checks are finished. Choose M-Pesa or Payoneer to unlock unlimited checks:",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            Button(
                onClick = onPayMpesa,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = DeepSpaceNavy
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pro_bar_mpesa_button")
            ) {
                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pay with M-Pesa — Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY}",
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = onPayPayoneer,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = DeepSpaceNavy
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pro_bar_payoneer_button")
            ) {
                Icon(Icons.Default.CreditCard, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pay with Payoneer — Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY}",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun UploadMiniButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = LabElevatedSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ChooserRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        color = LabElevatedSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, LabBorderBlue),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = NeonCyan)
            Text(title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
    }
}

private fun launchSocialShare(
    context: Context,
    channel: SocialShareChannel,
    message: String
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Charlyzon Result", message))

    val candidatePackages = when (channel) {
        SocialShareChannel.WHATSAPP -> listOf("com.whatsapp", "com.whatsapp.w4b")
        SocialShareChannel.TIKTOK -> listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")
        SocialShareChannel.FACEBOOK -> listOf("com.facebook.katana", "com.facebook.lite")
    }

    for (pkg in candidatePackages) {
        val targeted = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            setPackage(pkg)
        }
        try {
            context.startActivity(targeted)
            return
        } catch (_: ActivityNotFoundException) {
            // Try next package or graceful fallback
        }
    }

    Toast.makeText(context, "Result copied to clipboard — pick an app to share", Toast.LENGTH_SHORT).show()
    val fallback = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(Intent.createChooser(fallback, "Share Warning"))
}

private fun launchSupportEmail(
    context: Context,
    subject: String,
    body: String
) {
    val mailUri = Uri.parse(
        "mailto:${AfricanForensicCatalog.APP_EMAIL}" +
            "?subject=${Uri.encode(subject)}" +
            "&body=${Uri.encode(body)}"
    )
    val intent = Intent(Intent.ACTION_SENDTO, mailUri)
    try {
        context.startActivity(Intent.createChooser(intent, "Contact CHARLYZON AI"))
    } catch (_: ActivityNotFoundException) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Support Email", AfricanForensicCatalog.APP_EMAIL))
        Toast.makeText(
            context,
            "No email app found. Open Settings for support email.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
