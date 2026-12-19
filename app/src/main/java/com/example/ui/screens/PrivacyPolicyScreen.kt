package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AfricanForensicCatalog
import com.example.data.PolicyTranslations
import com.example.model.AppLanguage
import com.example.ui.components.CharlyzonBrandedHeader
import com.example.ui.components.CharlyzonShieldBadge
import com.example.ui.components.ForensicLabBackground
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.theme.AlertCoral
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

private data class PolicySectionItem(
    val number: Int,
    val title: String,
    val body: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun PrivacyPolicyScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val policyCopy = remember(selectedLanguage) { PolicyTranslations.forLanguage(selectedLanguage) }
    var showTermsDialog by remember { mutableStateOf(false) }

    val englishSections = remember {
        listOf(
            PolicySectionItem(
                number = 1,
                title = "We Respect Your Privacy",
                body = "We respect your privacy.",
                icon = Icons.Default.VerifiedUser,
                accent = NeonGreen
            ),
            PolicySectionItem(
                number = 2,
                title = "What We Check",
                body = "If YOU choose to pick a photo, video, or audio from your phone to check if it is AI or real, we will read ONLY that file you picked. We do NOT read your other photos, videos, or gallery without your permission.",
                icon = Icons.Default.PermMedia,
                accent = NeonCyan
            ),
            PolicySectionItem(
                number = 3,
                title = "Scan History",
                body = "If you turn ON Save History, we save your past scans to your account so you can see them later. If you turn it OFF, we delete them. You can delete history anytime in Settings.",
                icon = Icons.Default.History,
                accent = NeonGreen
            ),
            PolicySectionItem(
                number = 4,
                title = "Text",
                body = "Text you paste is checked and not shared with others.",
                icon = Icons.Default.Description,
                accent = NeonCyan
            ),
            PolicySectionItem(
                number = 5,
                title = "Phone Number",
                body = "M-Pesa number only used to confirm payment. We do NOT sell it.",
                icon = Icons.Default.Phone,
                accent = NeonGreen
            ),
            PolicySectionItem(
                number = 6,
                title = "Do Not Copy",
                body = "This app is owned by Charlyzon. If you copy or republish this app without permission, you will face legal action and your copy will be reported to Google Play.",
                icon = Icons.Default.Gavel,
                accent = AlertCoral
            ),
            PolicySectionItem(
                number = 7,
                title = "Agreement",
                body = "By using this app, you agree to this policy.",
                icon = Icons.Default.CheckCircle,
                accent = WarningAmber
            )
        )
    }

    val useStructuredEnglish = selectedLanguage == AppLanguage.EN ||
        selectedLanguage == AppLanguage.SIMPLE ||
        selectedLanguage == AppLanguage.OTHER

    ForensicLabBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("privacy_policy_page"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                CharlyzonBrandedHeader(
                    title = policyCopy.privacyPolicyLink.uppercase(),
                    subtitle = "Last Updated: 19 December 2026",
                    onBack = onBack,
                    backTestTag = "privacy_policy_back_button",
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    LanguageSelectorRow(
                        selectedLanguage = selectedLanguage,
                        onSelectLanguage = onSelectLanguage
                    )
                }
            }

            if (useStructuredEnglish) {
                items(englishSections.size) { index ->
                    val section = englishSections[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .testTag("privacy_policy_section_${section.number}"),
                        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                        border = BorderStroke(1.dp, section.accent.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                color = section.accent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, section.accent.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    imageVector = section.icon,
                                    contentDescription = section.title,
                                    tint = section.accent,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(22.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${section.number}. ${section.title.uppercase()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = section.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = section.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .testTag("privacy_policy_localized_card"),
                        colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = policyCopy.privacyPolicyFull,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    colors = CardDefaults.cardColors(containerColor = LabElevatedSurface),
                    border = BorderStroke(1.dp, LabBorderBlue),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "SUPPORT & OWNER",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Owner: Charlyzon (${AfricanForensicCatalog.OWNER_NAME})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Email: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        HorizontalDivider(color = LabBorderBlue)
                        Button(
                            onClick = {
                                val mailUri = Uri.parse(
                                    "mailto:${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}" +
                                        "?subject=${Uri.encode("Privacy Policy Question — CHARLYZON SUPER AI DETECTOR")}"
                                )
                                val intent = Intent(Intent.ACTION_SENDTO, mailUri)
                                try {
                                    context.startActivity(Intent.createChooser(intent, "Contact Support"))
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(
                                        context,
                                        "Support Email: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}",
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
                                .testTag("privacy_policy_contact_button")
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Contact Privacy Support", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showTermsDialog = true },
                            border = BorderStroke(1.dp, NeonCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("privacy_policy_terms_button")
                        ) {
                            Text(policyCopy.termsOfUseLink, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Surface(
                    color = DeepGreenContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    Text(
                        text = "Tip: You can turn Save History ON or OFF, or delete all scan history anytime in Settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = LabCardSurface,
            titleContentColor = NeonCyan,
            textContentColor = TextPrimary,
            title = {
                Text(
                    text = policyCopy.termsOfUseLink,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = policyCopy.termsOfUseFull,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showTermsDialog = false },
                    modifier = Modifier.testTag("privacy_terms_close_button")
                ) {
                    Text(policyCopy.closeLabel, color = NeonGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
