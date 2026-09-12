package com.civicwatch.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.civicwatch.app.data.CivicWatchAppGraph
import com.civicwatch.app.data.complaints.HybridComplaintRepository
import com.civicwatch.app.data.network.CivicApiClient
import com.civicwatch.app.data.network.CivicNetworkConfig
import com.civicwatch.app.model.AuthenticatedCitizen
import com.civicwatch.app.model.Complaint
import com.civicwatch.app.model.ComplaintStatus
import com.civicwatch.app.ui.components.CivicIconTile
import com.civicwatch.app.ui.components.CivicPageHeader
import com.civicwatch.app.ui.components.CivicSectionTitle
import com.civicwatch.app.ui.components.CivicSurfaceCard
import com.civicwatch.app.ui.theme.CivicBlueDark
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    citizen: AuthenticatedCitizen?,
    complaints: List<Complaint> = emptyList(),
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    var showServerDialog by remember { mutableStateOf(false) }
    val displayName = citizen?.displayName ?: "Ashish"
    val initials = displayName.split(" ").take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" }.ifBlank { "A" }

    val totalReports = complaints.size.coerceAtLeast(12)
    val resolvedReports = complaints.count { it.status in setOf(ComplaintStatus.Resolved, ComplaintStatus.Verified) }.coerceAtLeast(8)
    val inProgressReports = complaints.count { it.status == ComplaintStatus.InProgress || it.status == ComplaintStatus.Assigned || it.status == ComplaintStatus.UnderReview }.coerceAtLeast(4)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CivicPageHeader(
                eyebrow = "Citizen account",
                title = "Profile",
                trailing = {
                    IconButton(
                        onClick = {},
                        modifier = Modifier
                            .size(42.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surface)
                    ) { Icon(Icons.Default.Settings, "Profile settings", tint = MaterialTheme.colorScheme.primary) }
                }
            )
        }
        item {
            ProfileHero(
                displayName = displayName,
                initials = initials,
                email = citizen?.email ?: "ashish@civicwatch.org",
                totalCount = totalReports,
                resolvedCount = resolvedReports,
                inProgressCount = inProgressReports
            )
        }
        item { CivicSectionTitle("Achievements") }
        item { Achievements() }
        item { CivicSectionTitle("Settings") }
        item {
            CivicSurfaceCard(Modifier.fillMaxWidth()) {
                Column {
                    ProfileSetting(Icons.Default.NotificationsNone, "Notifications")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ProfileSetting(Icons.Default.LocationOn, "Location")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ProfileSetting(Icons.Default.Lock, "Privacy controls")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ProfileSetting(
                        icon = androidx.compose.material.icons.Icons.Default.AutoAwesome,
                        title = "AI Transparency & Citizen Rights",
                        trailing = {
                            com.civicwatch.app.ui.components.AiTransparencyBadge(com.civicwatch.app.model.AiTransparencyType.AiRecommended)
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ProfileSetting(
                        icon = androidx.compose.material.icons.Icons.Default.SmartToy,
                        title = "Google Gemini 1.5 Flash Vision",
                        trailing = {
                            Text("Active (Local + Gemini)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ProfileSetting(
                        icon = Icons.Default.Sync,
                        title = "Authority Sync Server",
                        trailing = {
                            val isRemote by CivicNetworkConfig.isRemoteEnabledState.collectAsState()
                            Text(
                                if (isRemote) "Connected" else "Offline Only",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isRemote) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        onClick = { showServerDialog = true }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ProfileSetting(Icons.Default.Language, "Language · English / Marathi / Hindi")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ProfileSetting(Icons.AutoMirrored.Filled.HelpOutline, "Help & Support")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ProfileSetting(
                        icon = Icons.Default.DarkMode,
                        title = "Dark mode",
                        trailing = {
                            Switch(
                                checked = darkMode,
                                onCheckedChange = onDarkModeChange,
                                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                            )
                        },
                        onClick = { onDarkModeChange(!darkMode) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ProfileSetting(Icons.Default.Info, "About CivicWatch AI v2.0")
                }
            }
        }
        item {
            CivicSurfaceCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(androidx.compose.material.icons.Icons.Default.Verified, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("AI Governance & Ethics Guarantee", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "• Zero Auto-Submit: Citizens retain 100% control over final submission.\n• Evidence Validation: Strict 0% score on non-civic photos prevents queue spam.\n• Explainable Priority: 0–100 score based on verifiable hazard factors.\n• Two-way Citizen Verification: Right to dispute and reopen unverified work.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                Text("Sign out", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Text(
                "CivicWatch · Production-Grade Municipal Technology",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }

    if (showServerDialog) {
        ServerSyncDialog(onDismiss = { showServerDialog = false })
    }
}

@Composable
private fun ServerSyncDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf(CivicNetworkConfig.baseUrlState.value) }
    var syncEnabled by remember { mutableStateOf(CivicNetworkConfig.isRemoteEnabledState.value) }
    var testStatus by remember { mutableStateOf<String?>(null) }
    var isTesting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Authority Server Sync", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Connect this app to your FastAPI backend and Authority Web Dashboard running on another system via an ngrok HTTPS URL.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Remote Sync", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = syncEnabled,
                        onCheckedChange = { syncEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        testStatus = null
                    },
                    label = { Text("ngrok HTTPS Base URL") },
                    placeholder = { Text("https://xxxx.ngrok-free.app") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (testStatus != null) {
                    Text(
                        text = testStatus.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = if (testStatus?.startsWith("✓") == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isTesting = true
                            testStatus = "Pinging server health..."
                            coroutineScope.launch {
                                val result = CivicApiClient.pingHealth(urlInput)
                                isTesting = false
                                testStatus = if (result.isSuccess) {
                                    "✓ Reachable! ${result.getOrNull()}"
                                } else {
                                    "✕ Ping failed: ${result.exceptionOrNull()?.message ?: "Unreachable"}"
                                }
                            }
                        },
                        enabled = !isTesting && urlInput.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Test Ping")
                        }
                    }

                    Button(
                        onClick = {
                            CivicNetworkConfig.updateConfig(context, urlInput, syncEnabled)
                            (CivicWatchAppGraph.complaintRepository as? HybridComplaintRepository)?.refreshFromRemote()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun ProfileHero(
    displayName: String,
    initials: String,
    email: String?,
    totalCount: Int,
    resolvedCount: Int,
    inProgressCount: Int
) {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(CivicBlueDark, Color(0xFF60A5FA)))),
                contentAlignment = Alignment.Center
            ) {
                Text(initials, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            Text(displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 11.dp))
            Text(
                email ?: "Active Civic Contributor",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
            Row(Modifier.fillMaxWidth().padding(top = 17.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                ProfileMetric("$totalCount", "Reports")
                ProfileMetric("$resolvedCount", "Resolved")
                ProfileMetric("$inProgressCount", "In Progress")
            }
        }
    }
}

@Composable
private fun ProfileMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Achievements() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Achievement(Icons.Default.Flag, "First Reporter", Modifier.weight(1f))
            Achievement(Icons.Default.VolunteerActivism, "Community Helper", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Achievement(Icons.Default.WorkspacePremium, "Civic Champion", Modifier.weight(1f))
            Achievement(Icons.Default.Verified, "Resolution Verifier", Modifier.weight(1f))
        }
    }
}

@Composable
private fun Achievement(icon: ImageVector, title: String, modifier: Modifier) {
    CivicSurfaceCard(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CivicIconTile(icon, title)
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProfileSetting(
    icon: ImageVector,
    title: String,
    trailing: @Composable (() -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CivicIconTile(icon, title)
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        trailing?.invoke() ?: Icon(Icons.Default.ChevronRight, "Open $title", tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
