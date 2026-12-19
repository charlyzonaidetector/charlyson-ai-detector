package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AfricanForensicCatalog
import com.example.model.SignCategory
import com.example.ui.components.CharlyzonBrandedHeader
import com.example.ui.components.ForensicLabBackground
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepGreenContainer
import com.example.ui.theme.LabBorderBlue
import com.example.ui.theme.LabCardSurface
import com.example.ui.theme.LabElevatedSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@Composable
fun OfflineChecklistScreen(
    showBackButton: Boolean = false,
    onBack: () -> Unit = {}
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    var selectedCategory by remember { mutableStateOf<SignCategory?>(null) }
    var swahiliMode by remember { mutableStateOf(false) }
    val checkedSigns = remember { mutableStateMapOf<String, Boolean>() }

    val filteredSigns = remember(selectedCategory) {
        if (selectedCategory == null) AfricanForensicCatalog.thirtySixSigns
        else AfricanForensicCatalog.thirtySixSigns.filter { it.category == selectedCategory }
    }

    val flaggedCount = checkedSigns.values.count { it }
    val riskScore = ((flaggedCount.toFloat() / 6f).coerceAtMost(1f) * 100).toInt()
    val (statusColor, statusBg, statusText) = when {
        flaggedCount == 0 -> Triple(NeonGreen, DeepGreenContainer, "Tick any suspicious signs you spot (Works 100% Offline)")
        flaggedCount <= 2 -> Triple(WarningAmber, WarningAmberContainer, "$flaggedCount Sign(s) Spotted • BE CAREFUL — Double check before trusting!")
        else -> Triple(AlertCoral, AlertCoralContainer, "$flaggedCount Signs Spotted ($riskScore% Risk) • LIKELY FAKE / SCAM!")
    }

    ForensicLabBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (showBackButton) Modifier.safeDrawingPadding() else Modifier)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                CharlyzonBrandedHeader(
                    title = "FORENSIC LAB • OFFLINE 36",
                    subtitle = "36 African Forensic Signs • Works Without Wi-Fi",
                    onBack = if (showBackButton) onBack else null,
                    backTestTag = "offline_back_button",
                    trailingContent = {
                        IconButton(
                            onClick = { checkedSigns.clear() },
                            modifier = Modifier.testTag("reset_offline_checklist")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset checklist",
                                tint = NeonCyan
                            )
                        }
                    }
                )
            }

            item {
                Surface(
                    color = statusBg,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, statusColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = statusText, style = MaterialTheme.typography.titleMedium, color = statusColor)
                        LinearProgressIndicator(
                            progress = { (flaggedCount / 6f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = statusColor,
                            trackColor = LabElevatedSurface
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = swahiliMode,
                        onClick = { swahiliMode = !swahiliMode },
                        modifier = Modifier.testTag("offline_swahili_toggle"),
                        label = { Text(if (swahiliMode) "Lugha: Kiswahili" else "English / Swahili") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepGreenContainer,
                            selectedLabelColor = NeonGreen,
                            containerColor = LabCardSurface,
                            labelColor = TextSecondary
                        )
                    )
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All 36") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCyanContainer,
                            selectedLabelColor = NeonCyan,
                            containerColor = LabCardSurface,
                            labelColor = TextSecondary
                        )
                    )
                    SignCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text("${cat.label} (${cat.countLabel})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepCyanContainer,
                                selectedLabelColor = NeonCyan,
                                containerColor = LabCardSurface,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }

            items(filteredSigns, key = { it.id }) { sign ->
                val isChecked = checkedSigns[sign.id] == true
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { checkedSigns[sign.id] = !isChecked }
                        .testTag("offline_sign_${sign.id.lowercase()}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChecked) AlertCoralContainer.copy(alpha = 0.55f) else LabCardSurface
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isChecked) AlertCoral else LabBorderBlue
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checkedSigns[sign.id] = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AlertCoral,
                                uncheckedColor = NeonCyan
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${sign.id} • ${sign.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (swahiliMode) sign.swahiliTip else sign.simpleTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
