package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.AfricanForensicCatalog
import com.example.data.PolicyTranslations
import com.example.model.AppLanguage
import com.example.ui.components.CharlyzonBrandedHeader
import com.example.ui.components.CharlyzonShieldBadge
import com.example.ui.components.ForensicLabBackground
import com.example.ui.components.LanguageSelectorRow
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

private enum class PolicyDocType { PRIVACY, TERMS }

@Composable
fun PolicyConsentScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onAcceptAndContinue: () -> Unit
) {
    val copy = PolicyTranslations.forLanguage(selectedLanguage)

    var acceptedPrivacy by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }
    var confirmedAge13 by remember { mutableStateOf(false) }
    var openDocDialog by remember { mutableStateOf<PolicyDocType?>(null) }

    val allAccepted = acceptedPrivacy && acceptedTerms && confirmedAge13

    ForensicLabBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("policy_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            CharlyzonBrandedHeader(
                title = "PRIVACY & SAFETY",
                subtitle = "Read & Accept to start your 5 FREE checks",
                modifier = Modifier.widthIn(max = 580.dp)
            )

            LanguageSelectorRow(
                selectedLanguage = selectedLanguage,
                onSelectLanguage = onSelectLanguage
            )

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
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    LabElevatedSurface.copy(alpha = 0.9f),
                                    LabCardSurface
                                )
                            )
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = copy.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        color = DeepGreenContainer.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = "Privacy Guarantee",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = copy.privacyPolicyLink.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 240.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = copy.privacyPolicyFull,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.testTag("policy_popup_full_text")
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = LabBorderBlue)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PolicyCheckboxRow(
                            checked = acceptedPrivacy,
                            label = copy.checkboxPrivacy,
                            testTag = "policy_checkbox_privacy",
                            onToggle = { acceptedPrivacy = !acceptedPrivacy }
                        )
                        PolicyCheckboxRow(
                            checked = acceptedTerms,
                            label = copy.checkboxTerms,
                            testTag = "policy_checkbox_terms",
                            onToggle = { acceptedTerms = !acceptedTerms }
                        )
                        PolicyCheckboxRow(
                            checked = confirmedAge13,
                            label = copy.checkboxAge13,
                            testTag = "policy_checkbox_age",
                            onToggle = { confirmedAge13 = !confirmedAge13 }
                        )
                    }

                    if (!allAccepted) {
                        Text(
                            text = copy.tickAllHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = onAcceptAndContinue,
                        enabled = allAccepted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("policy_accept_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = DeepSpaceNavy,
                            disabledContainerColor = LabElevatedSurface,
                            disabledContentColor = TextMuted
                        )
                    ) {
                        Text(
                            text = copy.acceptButton,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Bottom Links: Privacy Policy, Terms of Use
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { openDocDialog = PolicyDocType.PRIVACY },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("policy_link_privacy")
                ) {
                    Text(
                        text = copy.privacyPolicyLink,
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan,
                        textDecoration = TextDecoration.Underline
                    )
                }

                Text(
                    text = "•",
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                TextButton(
                    onClick = { openDocDialog = PolicyDocType.TERMS },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("policy_link_terms")
                ) {
                    Text(
                        text = copy.termsOfUseLink,
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }

            Text(
                text = "Owner: ${AfricanForensicCatalog.OWNER_NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }

    val activeDoc = openDocDialog
    if (activeDoc != null) {
        AlertDialog(
            onDismissRequest = { openDocDialog = null },
            containerColor = LabCardSurface,
            title = {
                Text(
                    text = if (activeDoc == PolicyDocType.PRIVACY) copy.privacyPolicyLink else copy.termsOfUseLink,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = if (activeDoc == PolicyDocType.PRIVACY) copy.privacyPolicyFull else copy.termsOfUseFull,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { openDocDialog = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(copy.closeLabel, color = NeonGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PolicyCheckboxRow(
    checked: Boolean,
    label: String,
    testTag: String,
    onToggle: () -> Unit
) {
    Surface(
        color = if (checked) DeepGreenContainer.copy(alpha = 0.65f) else LabElevatedSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) NeonGreen else LabBorderBlue
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null, // Handled cleanly by the 52.dp minimum row clickable
                colors = CheckboxDefaults.colors(
                    checkedColor = NeonGreen,
                    uncheckedColor = NeonCyan,
                    checkmarkColor = DeepSpaceNavy
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
