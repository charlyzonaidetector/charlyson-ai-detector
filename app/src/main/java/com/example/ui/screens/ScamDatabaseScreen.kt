package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AfricanForensicCatalog
import com.example.model.CommunityWarning
import com.example.model.ScamCategory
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
import com.example.viewmodel.StreamState

@Composable
fun ScamDatabaseScreen(
    communityWarningsState: StreamState<List<CommunityWarning>>,
    onConfirmCommunityWarning: (CommunityWarning) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf("All") }
    var selectedCategory by remember { mutableStateOf<ScamCategory?>(null) }

    val regions = listOf(
        "All", "Kenya", "Nigeria", "Ghana", "South Africa",
        "Tanzania & Uganda", "Ethiopia", "USA, UK, India & Global"
    )

    val filteredScams = remember(searchQuery, selectedRegion, selectedCategory) {
        AfricanForensicCatalog.globalScamDatabase.filter { entry ->
            val matchesRegion = selectedRegion == "All" || entry.region.contains(selectedRegion, ignoreCase = true)
            val matchesCat = selectedCategory == null || entry.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                entry.title.contains(q, ignoreCase = true) ||
                entry.region.contains(q, ignoreCase = true) ||
                entry.exampleHook.contains(q, ignoreCase = true) ||
                entry.redFlags.any { it.contains(q, ignoreCase = true) }
            matchesRegion && matchesCat && matchesQuery
        }
    }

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
                    title = "AFRICA + WORLD SCAM RADAR",
                    subtitle = "Kenya, Nigeria, Ghana, SA, TZ, UG, ET, USA, UK, India & Global"
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan) },
                    placeholder = { Text("Search Fake M-Pesa, Jobs, Loans, Pastors...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scam_db_search")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    regions.forEach { region ->
                        val selected = selectedRegion == region
                        FilterChip(
                            selected = selected,
                            onClick = { selectedRegion = region },
                            label = { Text(region) },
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

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Scams") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepGreenContainer,
                            selectedLabelColor = NeonGreen,
                            containerColor = LabCardSurface,
                            labelColor = TextSecondary
                        )
                    )
                    ScamCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepGreenContainer,
                                selectedLabelColor = NeonGreen,
                                containerColor = LabCardSurface,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }

            // Live Community Warnings from Firestore
            item {
                Text(
                    text = "LIVE COMMUNITY WARNINGS (WORLDWIDE)",
                    style = MaterialTheme.typography.labelLarge,
                    color = WarningAmber
                )
            }

            when (communityWarningsState) {
                is StreamState.Loading -> {
                    item {
                        Text(
                            text = "Loading live community scam reports...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                is StreamState.Error -> {
                    item {
                        Text(
                            text = communityWarningsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AlertCoral
                        )
                    }
                }
                is StreamState.Success -> {
                    val alerts = communityWarningsState.data
                    if (alerts.isEmpty()) {
                        item {
                            Surface(
                                color = LabCardSurface,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, LabBorderBlue),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No community reports posted yet. When users report a FAKE file or scam, it appears here immediately to protect everyone.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    } else {
                        items(alerts, key = { it.id }) { warning ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = AlertCoralContainer.copy(alpha = 0.5f)),
                                border = BorderStroke(1.dp, AlertCoral),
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
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = AlertCoral, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = "${warning.country} • ${warning.scamCategory.replace("_", " ")}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = WarningAmber
                                            )
                                        }
                                        Surface(
                                            color = AlertCoral,
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Text(
                                                text = "${warning.reportCount} REPORTS",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    if (warning.reportCount >= AfricanForensicCatalog.COMMUNITY_WARNING_THRESHOLD) {
                                        Text(
                                            text = "WARNING: This photo already reported as FAKE by community",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = AlertCoral
                                        )
                                    }
                                    Text(warning.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(warning.summary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    OutlinedButton(
                                        onClick = { onConfirmCommunityWarning(warning) },
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.5.dp, WarningAmber),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningAmber),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("+1 I Also Received This Scam")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "AFRICA & GLOBAL SCAM ENCYCLOPEDIA (${filteredScams.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan
                )
            }

            items(filteredScams, key = { it.id }) { scam ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = LabCardSurface),
                    border = BorderStroke(1.dp, LabBorderBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = scam.region.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan
                            )
                            Text(
                                text = scam.category.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber
                            )
                        }
                        Text(scam.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Surface(
                            color = LabElevatedSurface,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Example hook: \"${scam.exampleHook}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        scam.redFlags.forEach { flag ->
                            Text("• $flag", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                        Text(
                            text = "Protection: ${scam.protectionTip}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGreen
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
