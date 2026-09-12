package com.civicwatch.app.ui.screens.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.civicwatch.app.model.Complaint
import com.civicwatch.app.model.ComplaintStatus
import com.civicwatch.app.ui.components.CivicIconTile
import com.civicwatch.app.ui.components.CivicPageHeader
import com.civicwatch.app.ui.components.CivicSurfaceCard
import com.civicwatch.app.ui.theme.CivicPurple
import com.civicwatch.app.ui.theme.CivicSuccess
import com.civicwatch.app.ui.theme.CivicWarning
import com.civicwatch.app.viewmodel.ComplaintsUiState

private data class ActivityItem(
    val id: String,
    val title: String,
    val detail: String,
    val timestamp: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun ActivityScreen(
    uiState: ComplaintsUiState,
    onComplaintSelected: (String) -> Unit
) {
    var markedAsRead by remember { mutableStateOf(false) }

    val activityItems = uiState.complaints.flatMap { complaint -> complaint.toActivityItems() }
        .sortedByDescending { it.timestamp == "Just now" || it.timestamp.contains("min ago") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CivicPageHeader(
                eyebrow = "Your civic journey",
                title = "Activity",
                trailing = {
                    IconButton(
                        onClick = { markedAsRead = true },
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Icon(
                            Icons.Default.DoneAll,
                            contentDescription = "Mark activity read",
                            tint = if (markedAsRead) CivicSuccess else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
        if (activityItems.isEmpty()) {
            item { EmptyActivity() }
        } else {
            item {
                CivicSurfaceCard(Modifier.fillMaxWidth()) {
                    activityItems.forEachIndexed { index, item ->
                        ActivityCard(item, onClick = { onComplaintSelected(item.id) })
                        if (index != activityItems.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityCard(item: ActivityItem, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        CivicIconTile(item.icon, item.title, item.tint)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(item.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp))
            Text(item.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun EmptyActivity() {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.NotificationsActive, "No activity", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Text("No activity yet", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 10.dp))
            Text("Updates to your reports will appear here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun Complaint.toActivityItems(): List<ActivityItem> {
    val baseIcon = if (category == "Food & Hygiene") Icons.Default.Restaurant else Icons.AutoMirrored.Filled.Assignment

    val statusItem = when (status) {
        ComplaintStatus.Resolved, ComplaintStatus.Verified -> ActivityItem(
            id, "Report resolved", "$title was confirmed resolved by municipal crew.", lastUpdated, Icons.Default.CheckCircle, CivicSuccess
        )
        ComplaintStatus.ResolutionSubmitted, ComplaintStatus.CitizenVerification -> ActivityItem(
            id, "🔔 Resolution Submitted", "$title resolution proof submitted for citizen review.", lastUpdated, Icons.Default.CheckCircle, CivicWarning
        )
        ComplaintStatus.Reopened -> ActivityItem(
            id, "Report reopened", "$title was disputed and returned to high-priority dispatch.", lastUpdated, Icons.Default.ReportProblem, Color(0xFFDC2626)
        )
        ComplaintStatus.InProgress, ComplaintStatus.Assigned -> ActivityItem(
            id, "Authority update", "$title is currently ${status.label.lowercase()}.", lastUpdated, baseIcon, CivicPurple
        )
        else -> ActivityItem(
            id, "Report registered", "$title passed AI evidence verification ($id).", lastUpdated, Icons.Default.AutoAwesome, MaterialThemeColorBlue
        )
    }
    return listOf(statusItem) + timeline.takeLast(1).map { event ->
        ActivityItem(id, event.stage.label, event.message, event.timestamp, Icons.Default.AutoAwesome, CivicPurple)
    }
}

private val MaterialThemeColorBlue = Color(0xFF2563EB)
