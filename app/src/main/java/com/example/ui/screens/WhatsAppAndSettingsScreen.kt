package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WorkspacePremium
import com.example.BuildConfig
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AfricanForensicCatalog
import com.example.data.PolicyTranslations
import com.example.model.AppLanguage
import com.example.model.PaymentMode
import com.example.model.UserProfile
import com.example.ui.components.CharlyzonBrandedHeader
import com.example.ui.components.ForensicLabBackground
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.ShareThisAppButton
import com.example.ui.theme.AlertCoral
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
import com.example.viewmodel.BotReplyState

@Composable
fun WhatsAppAndSettingsScreen(
    userProfile: UserProfile?,
    isSignedIn: Boolean,
    currentUserEmail: String? = null,
    selectedLanguage: AppLanguage,
    selectedRegion: String,
    selectedPaymentMode: PaymentMode = PaymentMode.M_PESA,
    isProUnlocked: Boolean = false,
    botReplyState: BotReplyState,
    onSelectPaymentMode: (PaymentMode) -> Unit = {},
    onStartPayoneerCheckout: () -> Unit = {},
    onTestBotAutoReply: (String, AppLanguage) -> Unit,
    onSaveProfileSettings: (String, String, Boolean) -> Unit,
    onUpdateAccountEmail: (String, (Boolean, String) -> Unit) -> Unit = { _, cb ->
        cb(false, "Sign in first to update your account email.")
    },
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onReplayTutorial: () -> Unit = {},
    saveHistoryEnabled: Boolean = true,
    onToggleSaveHistory: (Boolean) -> Unit = {},
    onDeleteAllHistory: ((Boolean, String) -> Unit) -> Unit = { it(true, "Scan history deleted.") },
    onOpenPrivacyPolicy: () -> Unit = {}
) {
    val context = LocalContext.current
    var botInputDraft by remember {
        mutableStateOf("UJ89X12 Confirmed. Ksh 12,000 sent to your M-Pesa. Tap http://safaricom-gift.xyz to claim!")
    }
    var botLang by remember(selectedLanguage) { mutableStateOf(selectedLanguage) }

    var regionDraft by remember(userProfile, selectedRegion) {
        mutableStateOf(userProfile?.region ?: selectedRegion)
    }
    var testUnlimitedDraft by remember(userProfile) {
        mutableStateOf(userProfile?.testUnlimitedEnabled ?: false)
    }
    var mpesaRefDraft by remember { mutableStateOf("") }
    var mpesaNotice by remember { mutableStateOf<String?>(null) }
    var showMpesaPayDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showDeleteHistoryDialog by remember { mutableStateOf(false) }
    var isDeletingHistory by remember { mutableStateOf(false) }
    val policyCopy = remember(selectedLanguage) { PolicyTranslations.forLanguage(selectedLanguage) }
    var payoneerNotice by remember { mutableStateOf<String?>(null) }
    var newEmailDraft by remember { mutableStateOf("") }
    var isUpdatingEmail by remember { mutableStateOf(false) }
    var emailStatusMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val configuredMpesaPhone = remember { BuildConfig.MPESA_PHONE.trim() }
    val isMpesaPhoneConfigured = remember(configuredMpesaPhone) {
        configuredMpesaPhone.isNotBlank() &&
            !configuredMpesaPhone.equals("YOUR_MPESA_PHONE", ignoreCase = true) &&
            configuredMpesaPhone.count { it.isDigit() } >= 9
    }
    val effectivePaymentMode = if (AfricanForensicCatalog.SHOW_PAYONEER_PAYMENT) {
        selectedPaymentMode
    } else {
        PaymentMode.M_PESA
    }

    ForensicLabBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                CharlyzonBrandedHeader(
                    title = "SETTINGS, BOT & SUPPORT",
                    subtitle = "Forward messages, privacy, region & support"
                )
            }

            // Prominent Privacy Policy Page entry at the top of Settings
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                    border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Policy,
                                contentDescription = "Privacy Policy",
                                tint = NeonCyan
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = policyCopy.privacyPolicyLink.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Last Updated: 19 December 2026 • Charlyzon Super AI Detector",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Text(
                            text = "Read how we protect your picked photos/videos/audio, Save History toggle, pasted text, M-Pesa number & copyright rules.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Button(
                            onClick = onOpenPrivacyPolicy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = DeepSpaceNavy
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_open_privacy_page_button")
                        ) {
                            Icon(Icons.Default.Policy, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Privacy Policy", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Forwarding Auto-Reply Tester & Official Support Email
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "FORWARDING & AUTO-REPLY ASSISTANT",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonGreen
                        )
                        Text(
                            text = "Forward any photo, video, voice note, PDF, or suspicious SMS directly from WhatsApp or SMS using Android Share -> Charlyzon AI Detector, or email our support team below.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )

                        Surface(
                            color = DeepCyanContainer.copy(alpha = 0.7f),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Email: ${AfricanForensicCatalog.APP_EMAIL}",
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonCyan,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("settings_email_text")
                            )
                        }

                        Button(
                            onClick = {
                                val mailUri = Uri.parse(
                                    "mailto:${AfricanForensicCatalog.APP_EMAIL}" +
                                        "?subject=${Uri.encode("CHARLYZON AI SUPER DETECTOR — Support Inquiry")}" +
                                        "&body=${Uri.encode("Hello CHARLYZON AI Support,\n\n")}"
                                )
                                val intent = Intent(Intent.ACTION_SENDTO, mailUri)
                                try {
                                    context.startActivity(Intent.createChooser(intent, "Contact CHARLYZON AI"))
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(
                                        context,
                                        "Email: ${AfricanForensicCatalog.APP_EMAIL}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_contact_us_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = DeepSpaceNavy)
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("CONTACT US")
                        }

                        ShareThisAppButton(tag = "settings_share_this_app_button")

                        Text(
                            text = "Test Auto-Reply (All World Languages):",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )

                        LanguageSelectorRow(
                            selectedLanguage = botLang,
                            onSelectLanguage = { botLang = it }
                        )

                        OutlinedTextField(
                            value = botInputDraft,
                            onValueChange = { botInputDraft = it },
                            label = { Text("Simulated Forwarded WhatsApp Message") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("whatsapp_bot_input")
                        )

                        OutlinedButton(
                            onClick = { onTestBotAutoReply(botInputDraft, botLang) },
                            border = BorderStroke(1.dp, NeonCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("test_whatsapp_bot_button")
                        ) {
                            Text("Generate Live WhatsApp Auto-Reply")
                        }

                        when (botReplyState) {
                            is BotReplyState.Generating -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.height(20.dp).width(20.dp), color = NeonGreen)
                                    Text("Bot analyzing forward...", color = TextSecondary)
                                }
                            }
                            is BotReplyState.Ready -> {
                                Surface(
                                    color = DeepGreenContainer,
                                    shape = MaterialTheme.shapes.small,
                                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = botReplyState.reply,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is BotReplyState.Error -> {
                                Text(botReplyState.message, color = AlertCoral, style = MaterialTheme.typography.bodyMedium)
                            }
                            BotReplyState.Idle -> Unit
                        }
                    }
                }
            }

            // Plans & Mode of Payment (M-Pesa & Payoneer)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = WarningAmber)
                            Text(
                                text = "PLANS & MODE OF PAYMENT",
                                style = MaterialTheme.typography.labelLarge,
                                color = WarningAmber
                            )
                        }
                        if (isProUnlocked) {
                            Surface(
                                color = DeepGreenContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, NeonGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pro_active_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen)
                                    Column {
                                        Text(
                                            text = "Payment Successful! Welcome to PRO!",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NeonGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Unlimited AI Detector checks unlocked.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = if (AfricanForensicCatalog.SHOW_PAYONEER_PAYMENT) {
                                "• Free Plan: 5 FREE attempts per day\n• PRO Unlimited: Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} per month — Choose M-Pesa (Kenya & East Africa) or Payoneer Card Checkout (Global)\n• Test Mode below keeps unlimited checks unlocked for testing with no payment."
                            } else {
                                "• Free Plan: 5 FREE attempts per day\n• PRO Unlimited: Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} per month — Pay with M-Pesa\n• Test Mode below keeps unlimited checks unlocked for testing with no payment."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (AfricanForensicCatalog.SHOW_PAYONEER_PAYMENT) {
                            Text(
                                text = "SELECT MODE OF PAYMENT",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        PaymentModeOptionCard(
                            mode = PaymentMode.M_PESA,
                            selected = effectivePaymentMode == PaymentMode.M_PESA,
                            icon = Icons.Default.AccountBalanceWallet,
                            accentColor = NeonGreen,
                            tag = "payment_mode_mpesa",
                            onSelect = { onSelectPaymentMode(PaymentMode.M_PESA) }
                        )

                        AnimatedVisibility(visible = effectivePaymentMode == PaymentMode.M_PESA) {
                            Surface(
                                color = DeepGreenContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "M-PESA — KSH ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} / MONTH",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "1. Tap Pay with M-Pesa to copy the owner's M-Pesa number and open the M-Pesa dialer (*334#).\n2. Send Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} for PRO Unlimited.\n3. Optionally submit your M-Pesa confirmation code below so we can verify and activate PRO.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                    Button(
                                        onClick = {
                                            if (isMpesaPhoneConfigured) {
                                                mpesaNotice = null
                                                copyMpesaPhone(context, configuredMpesaPhone)
                                                showMpesaPayDialog = true
                                            } else {
                                                mpesaNotice =
                                                    "Save your M-Pesa phone number in Secrets as MPESA_PHONE in AI Studio so users can send Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} directly to your number."
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonGreen,
                                            contentColor = DeepSpaceNavy
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("pay_with_mpesa_button")
                                    ) {
                                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Pay with M-Pesa — Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (mpesaNotice != null) {
                                        Surface(
                                            color = DeepSpaceNavy.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.65f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = mpesaNotice.orEmpty(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = WarningAmber,
                                                modifier = Modifier
                                                    .padding(10.dp)
                                                    .testTag("mpesa_setup_notice")
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = mpesaRefDraft,
                                        onValueChange = { mpesaRefDraft = it },
                                        label = { Text("M-Pesa Code / Reference (Optional)") },
                                        placeholder = { Text("e.g. UA94K8L2P") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("mpesa_reference_input")
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val codeText = mpesaRefDraft.trim().ifBlank { "(Sent Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} via M-Pesa — confirming)" }
                                            val body = buildString {
                                                appendLine("CHARLYZON AI SUPER DETECTOR — M-PESA PAYMENT CONFIRMATION")
                                                appendLine()
                                                appendLine("Plan: PRO Unlimited — Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} / month")
                                                appendLine("Payment Mode: M-Pesa")
                                                appendLine("Region: $regionDraft")
                                                appendLine("Account: ${userProfile?.displayName ?: "Guest User"}")
                                                appendLine("M-Pesa Code / Note: $codeText")
                                            }
                                            launchPaymentEmail(
                                                context = context,
                                                subject = "CHARLYZON Pro Payment — M-Pesa Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY}",
                                                body = body
                                            )
                                        },
                                        border = BorderStroke(1.dp, NeonGreen),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = NeonGreen
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("submit_mpesa_payment_button")
                                    ) {
                                        Icon(Icons.Default.Email, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Submit M-Pesa Code",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        if (AfricanForensicCatalog.SHOW_PAYONEER_PAYMENT) {
                            PaymentModeOptionCard(
                                mode = PaymentMode.PAYONEER,
                                selected = effectivePaymentMode == PaymentMode.PAYONEER,
                                icon = Icons.Default.Public,
                                accentColor = NeonCyan,
                                tag = "payment_mode_payoneer",
                                onSelect = { onSelectPaymentMode(PaymentMode.PAYONEER) }
                            )

                            AnimatedVisibility(visible = effectivePaymentMode == PaymentMode.PAYONEER) {
                                Surface(
                                    color = DeepCyanContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "PAYONEER CARD CHECKOUT — KSH ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} / MONTH",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Just pay with your card — no Payoneer account or email typing needed. After payment finishes, return to the app via the Payoneer redirect to unlock PRO unlimited checks.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary
                                        )
                                        Button(
                                            onClick = {
                                                payoneerNotice = null
                                                val configuredUrl = BuildConfig.PAYONEER_PAYMENT_URL.trim()
                                                if (configuredUrl.startsWith("https://", ignoreCase = true)) {
                                                    onStartPayoneerCheckout()
                                                    try {
                                                        val browserIntent = Intent(
                                                            Intent.ACTION_VIEW,
                                                            Uri.parse(configuredUrl)
                                                        )
                                                        context.startActivity(browserIntent)
                                                    } catch (_: ActivityNotFoundException) {
                                                        payoneerNotice = "No browser app found to open Payoneer checkout."
                                                    }
                                                } else {
                                                    payoneerNotice =
                                                        "Set your Payoneer Payment Request URL as PAYONEER_PAYMENT_URL in Secrets to open live card checkout directly (merchant: ${AfricanForensicCatalog.PAYONEER_MERCHANT_EMAIL}). Return URL: ${AfricanForensicCatalog.PAYONEER_RETURN_SUCCESS_URL}"
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = NeonCyan,
                                                contentColor = DeepSpaceNavy
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp)
                                                .testTag("pay_with_payoneer_button")
                                        ) {
                                            Icon(Icons.Default.CreditCard, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Pay with Payoneer",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        if (payoneerNotice != null) {
                                            Surface(
                                                color = DeepSpaceNavy.copy(alpha = 0.85f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.65f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = payoneerNotice.orEmpty(),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = WarningAmber,
                                                        modifier = Modifier.testTag("payoneer_setup_notice")
                                                    )
                                                    OutlinedButton(
                                                        onClick = {
                                                            val body = buildString {
                                                                appendLine("CHARLYZON AI SUPER DETECTOR — PAYONEER CARD CHECKOUT")
                                                                appendLine()
                                                                appendLine("Plan: PRO Unlimited — Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} / month")
                                                                appendLine("Payoneer Merchant: ${AfricanForensicCatalog.PAYONEER_MERCHANT_EMAIL}")
                                                                appendLine("Region: $regionDraft")
                                                                appendLine("Account: ${userProfile?.displayName ?: "Guest User"}")
                                                                appendLine("Please send the Payoneer card payment link for PRO Unlimited.")
                                                            }
                                                            launchPayoneerMerchantEmail(
                                                                context = context,
                                                                subject = "CHARLYZON PRO Card Payment — Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY}/month",
                                                                body = body
                                                            )
                                                        },
                                                        border = BorderStroke(1.dp, NeonCyan),
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp)
                                                            .testTag("request_payoneer_card_link_button")
                                                    ) {
                                                        Icon(Icons.Default.Email, contentDescription = null)
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("Request Card Link")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Free Test Mode (Unlimited)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Switch(
                                checked = testUnlimitedDraft,
                                onCheckedChange = { testUnlimitedDraft = it },
                                modifier = Modifier.testTag("free_test_mode_switch"),
                                colors = SwitchDefaults.colors(checkedThumbColor = DeepSpaceNavy, checkedTrackColor = NeonGreen)
                            )
                        }
                    }
                }
            }

            // Region & Privacy Settings
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                    border = BorderStroke(1.dp, LabBorderBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = NeonCyan)
                            Text("ACCOUNT, REGION & PRIVACY", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                        }
                        OutlinedTextField(
                            value = regionDraft,
                            onValueChange = { regionDraft = it },
                            label = { Text("Country / Region (for local scam alerts)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSaveProfileSettings(regionDraft, "", testUnlimitedDraft) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_profile_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceNavy)
                        ) {
                            Text("Save Profile & Test Mode")
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = LabElevatedSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LabBorderBlue),
                            modifier = Modifier.fillMaxWidth()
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
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = "Save History",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (saveHistoryEnabled) {
                                                "ON — Past scans are saved to your account so you can see them later."
                                            } else {
                                                "OFF — History is deleted and new scans are not saved."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (saveHistoryEnabled) NeonGreen else TextSecondary
                                        )
                                    }
                                    Switch(
                                        checked = saveHistoryEnabled,
                                        onCheckedChange = { enabled -> onToggleSaveHistory(enabled) },
                                        modifier = Modifier.testTag("save_history_switch"),
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = DeepSpaceNavy,
                                            checkedTrackColor = NeonGreen
                                        )
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showDeleteHistoryDialog = true },
                                    enabled = !isDeletingHistory,
                                    border = BorderStroke(1.dp, AlertCoral),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertCoral),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("delete_history_button")
                                ) {
                                    if (isDeletingHistory) {
                                        CircularProgressIndicator(
                                            color = AlertCoral,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Deleting History...")
                                    } else {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Delete History", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (isSignedIn) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "CHANGE ACCOUNT EMAIL",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Current: ${currentUserEmail.orEmpty().ifBlank { "Signed-in account" }}. A verification link is sent to the new address before the change takes effect.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            OutlinedTextField(
                                value = newEmailDraft,
                                onValueChange = {
                                    newEmailDraft = it
                                    emailStatusMessage = null
                                },
                                label = { Text("New Account Email") },
                                placeholder = { Text("name@example.com") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("new_account_email_input")
                            )
                            OutlinedButton(
                                onClick = {
                                    isUpdatingEmail = true
                                    emailStatusMessage = null
                                    onUpdateAccountEmail(newEmailDraft) { ok, msg ->
                                        isUpdatingEmail = false
                                        emailStatusMessage = ok to msg
                                        if (ok) newEmailDraft = ""
                                    }
                                },
                                enabled = !isUpdatingEmail && newEmailDraft.isNotBlank(),
                                border = BorderStroke(1.dp, NeonGreen),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("update_account_email_button")
                            ) {
                                if (isUpdatingEmail) {
                                    CircularProgressIndicator(
                                        color = NeonGreen,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sending Verification Link...")
                                } else {
                                    Icon(Icons.Default.Email, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Send Email Change Verification")
                                }
                            }
                            emailStatusMessage?.let { (ok, msg) ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (ok) NeonGreen else AlertCoral,
                                    modifier = Modifier.testTag("account_email_status_text")
                                )
                            }
                        }
                    }
                }
            }

            // Core Team & Cloud Sync / Sign Out
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                    border = BorderStroke(1.dp, LabBorderBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = NeonCyan)
                            Text("CHARLYZON FORENSIC TEAM", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                        }
                        Text("• Owner & Founder: ${AfricanForensicCatalog.OWNER_NAME}", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                        Text("• Lead AI & Mobile Developer: Charlyzon Engineering", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        Text("• Forensic UI/UX Designer: Charlyzon Lab Design", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        Text("• QA & Community Safety Tester: East Africa & Global Panel", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenPrivacyPolicy,
                                border = BorderStroke(1.dp, NeonCyan),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_privacy_policy_button")
                            ) {
                                Text(policyCopy.privacyPolicyLink, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showTermsDialog = true },
                                border = BorderStroke(1.dp, LabBorderBlue),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_terms_button")
                            ) {
                                Text(policyCopy.termsOfUseLink, maxLines = 1)
                            }
                        }

                        OutlinedButton(
                            onClick = onReplayTutorial,
                            border = BorderStroke(1.dp, NeonGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("replay_tutorial_button")
                        ) {
                            Text("Watch 30s Tutorial Again")
                        }
                        if (isSignedIn) {
                            OutlinedButton(
                                onClick = onSignOut,
                                border = BorderStroke(1.dp, AlertCoral),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertCoral),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign Out")
                            }
                        } else {
                            Button(
                                onClick = onSignInWithGoogle,
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceNavy),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("settings_google_sign_in_button")
                            ) {
                                Text("Sign in with Google for Cloud Sync & Alerts")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showPrivacyDialog || showTermsDialog) {
        val isPrivacy = showPrivacyDialog
        AlertDialog(
            onDismissRequest = {
                showPrivacyDialog = false
                showTermsDialog = false
            },
            containerColor = LabCardSurface,
            titleContentColor = NeonCyan,
            textContentColor = TextPrimary,
            title = {
                Text(
                    text = if (isPrivacy) policyCopy.privacyPolicyLink else policyCopy.termsOfUseLink,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = if (isPrivacy) policyCopy.privacyPolicyFull else policyCopy.termsOfUseFull,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.testTag(
                            if (isPrivacy) "settings_privacy_policy_text" else "settings_terms_text"
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPrivacyDialog = false
                        showTermsDialog = false
                    },
                    modifier = Modifier.testTag("settings_policy_close_button")
                ) {
                    Text(policyCopy.closeLabel, color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showDeleteHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteHistoryDialog = false },
            containerColor = LabCardSurface,
            titleContentColor = AlertCoral,
            textContentColor = TextPrimary,
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = AlertCoral
                )
            },
            title = {
                Text(
                    text = "Delete All Scan History?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will permanently delete all your saved past scans from your account and this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteHistoryDialog = false
                        isDeletingHistory = true
                        onDeleteAllHistory { _, message ->
                            isDeletingHistory = false
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("confirm_delete_history_button")
                ) {
                    Text("Delete", color = AlertCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteHistoryDialog = false },
                    modifier = Modifier.testTag("cancel_delete_history_button")
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showMpesaPayDialog && isMpesaPhoneConfigured) {
        AlertDialog(
            onDismissRequest = { showMpesaPayDialog = false },
            containerColor = LabCardSurface,
            titleContentColor = NeonGreen,
            textContentColor = TextPrimary,
            icon = {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = NeonGreen
                )
            },
            title = {
                Text(
                    text = "Send Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} via M-Pesa",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "The M-Pesa number has been copied to your clipboard. Open M-Pesa (*334#) and choose Send Money.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Surface(
                        color = DeepGreenContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "AMOUNT: Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY} / month",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "SEND TO: $configuredMpesaPhone",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("mpesa_recipient_number_text")
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { copyMpesaPhone(context, configuredMpesaPhone) },
                        border = BorderStroke(1.dp, NeonGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mpesa_copy_number_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copy Number", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val ussdUri = Uri.parse("tel:${Uri.encode("*334#")}")
                            val dialIntent = Intent(Intent.ACTION_DIAL, ussdUri)
                            try {
                                context.startActivity(dialIntent)
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(
                                    context,
                                    "Dial *334# in your Phone app to open M-Pesa.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = DeepSpaceNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mpesa_open_dialer_button")
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open M-Pesa (*334#)", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showMpesaPayDialog = false },
                    modifier = Modifier.testTag("mpesa_dialog_close_button")
                ) {
                    Text("Done", color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PaymentModeOptionCard(
    mode: PaymentMode,
    selected: Boolean,
    icon: ImageVector,
    accentColor: Color,
    tag: String,
    onSelect: () -> Unit
) {
    Surface(
        color = if (selected) accentColor.copy(alpha = 0.12f) else LabElevatedSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentColor else LabBorderBlue
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = mode.title,
                tint = if (selected) accentColor else TextSecondary,
                modifier = Modifier.size(26.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) accentColor else TextSecondary
                )
            }
            Icon(
                imageVector = if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (selected) "Selected" else "Select ${mode.title}",
                tint = if (selected) accentColor else TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private fun launchPaymentEmail(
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
        context.startActivity(Intent.createChooser(intent, "Send Payment Request"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "Email: ${AfricanForensicCatalog.APP_EMAIL}",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun copyMpesaPhone(
    context: Context,
    phoneNumber: String
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("M-Pesa Number", phoneNumber))
    Toast.makeText(
        context,
        "M-Pesa number copied: $phoneNumber",
        Toast.LENGTH_SHORT
    ).show()
}

private fun launchPayoneerMerchantEmail(
    context: Context,
    subject: String,
    body: String
) {
    val mailUri = Uri.parse(
        "mailto:${AfricanForensicCatalog.PAYONEER_MERCHANT_EMAIL}" +
            "?subject=${Uri.encode(subject)}" +
            "&body=${Uri.encode(body)}"
    )
    val intent = Intent(Intent.ACTION_SENDTO, mailUri)
    try {
        context.startActivity(Intent.createChooser(intent, "Request Payoneer Card Link"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "Payoneer merchant email: ${AfricanForensicCatalog.PAYONEER_MERCHANT_EMAIL}",
            Toast.LENGTH_LONG
        ).show()
    }
}
