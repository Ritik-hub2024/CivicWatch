package com.civicwatch.app.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.res.painterResource
import com.civicwatch.app.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WaterDamage
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.civicwatch.app.model.ReportCategory
import com.civicwatch.app.ui.components.AiConfidenceBadge
import com.civicwatch.app.ui.components.CivicIconTile
import com.civicwatch.app.ui.components.CivicPageHeader
import com.civicwatch.app.ui.components.CivicSectionTitle
import com.civicwatch.app.ui.components.CivicSurfaceCard
import com.civicwatch.app.ui.components.PrimaryButton
import com.civicwatch.app.ui.theme.CivicBlue
import com.civicwatch.app.ui.theme.CivicPurple
import com.civicwatch.app.ui.theme.CivicSuccess
import com.civicwatch.app.ui.theme.CivicWarning
import com.civicwatch.app.viewmodel.HomeReportPreview
import com.civicwatch.app.viewmodel.HomeUiState
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onReportIssue: () -> Unit,
    onQuickReport: (ReportCategory) -> Unit,
    onViewReports: () -> Unit,
    onComplaintClick: (String) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onMarkNotificationsRead: () -> Unit = {},
    onOpenCopilot: () -> Unit = {}
) {
    val date = remember {
        val now = java.time.LocalDate.now()
        val formatter = java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM")
        now.format(formatter)
    }
    val greeting = remember {
        val hour = java.time.LocalTime.now().hour
        when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    var showNotificationSheet by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    if (showNotificationSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notifications", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion { showNotificationSheet = false }
                    }) {
                        Icon(Icons.Default.Close, contentDescription = "Close notifications")
                    }
                }
                Text("Municipal updates & alert tracking", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
                uiState.notifications.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CivicIconTile(
                            icon = Icons.Default.CheckCircle,
                            contentDescription = item.title,
                            tint = if (item.isUnread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(item.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                            Text(item.time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = "MARK ALL AS READ",
                    onClick = {
                        onMarkNotificationsRead()
                        scope.launch { sheetState.hide() }.invokeOnCompletion { showNotificationSheet = false }
                    }
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CivicPageHeader(
                eyebrow = date,
                title = "$greeting, Citizen",
                leading = {
                    Image(
                        painter = painterResource(id = R.drawable.civicwatch_emblem),
                        contentDescription = "CivicWatch Logo",
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                    )
                },
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        NotificationButton(
                            count = uiState.unreadNotificationsCount,
                            onClick = { showNotificationSheet = true }
                        )
                        AvatarButton(onClick = onProfileClick)
                    }
                }
            )
        }
        item { HomeHero(onReportIssue) }
        item {
            CivicSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenCopilot)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(CivicPurple.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(androidx.compose.material.icons.Icons.Default.SmartToy, contentDescription = null, tint = CivicPurple, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Civic AI Copilot", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            com.civicwatch.app.ui.components.AiTransparencyBadge(com.civicwatch.app.model.AiTransparencyType.AiRecommended)
                        }
                        Text("Ask questions · Track tickets by ID · Category help", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                    }
                    Icon(androidx.compose.material.icons.Icons.Default.ChevronRight, contentDescription = "Open Copilot", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            CivicSectionTitle(
                title = "Quick report",
                action = { TextButton(onClick = onReportIssue) { Text("View all") } }
            )
        }
        item { QuickReportGrid(onQuickReport) }
        item {
            CivicSectionTitle(
                title = "City civic health",
                action = {
                    Text(
                        "Good",
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(CivicSuccess.copy(alpha = 0.12f))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = CivicSuccess,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            )
        }
        item { CommunityPulse(uiState) }
        item { PersonalCivicStatsCard(uiState) }
        item {
            CivicSectionTitle(
                title = "Recent activity",
                action = { TextButton(onClick = onViewReports) { Text("See all") } }
            )
        }
        if (uiState.recentReports.isEmpty()) {
            item { EmptyReportsCard(onReportIssue) }
        } else {
            items(uiState.recentReports, key = { it.id }) { report ->
                HomeReportCard(report, onClick = { onComplaintClick(report.id) })
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun NotificationButton(count: Int, onClick: () -> Unit) {
    Box {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(42.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Icon(Icons.Default.NotificationsNone, "Notifications")
        }
        if (count > 0) {
            Text(
                "$count",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
                    .padding(top = 1.dp),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AvatarButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF60A5FA))))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text("A", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun HomeHero(onReportIssue: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF173B91), CivicBlue, Color(0xFF3B82F6))))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val center = androidx.compose.ui.geometry.Offset(size.width - 34.dp.toPx(), -34.dp.toPx())
                        drawCircle(Color.White.copy(alpha = .16f), 90.dp.toPx(), center, style = Stroke(1.dp.toPx()))
                        drawCircle(Color.White.copy(alpha = .04f), 118.dp.toPx(), center, style = Stroke(28.dp.toPx()))
                    }
            )
            Column(Modifier.padding(23.dp)) {
                Text("See a problem?", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Report it in seconds. Your evidence helps the right civic department take action faster.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.90f),
                    modifier = Modifier.padding(top = 8.dp, end = 40.dp)
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = "REPORT AN ISSUE",
                    onClick = onReportIssue,
                    containerColor = Color.White,
                    contentColor = CivicBlue,
                    leadingIcon = Icons.Default.Add
                )
            }
        }
    }
}

private data class QuickReportAction(val label: String, val icon: ImageVector, val category: ReportCategory)

@Composable
private fun QuickReportGrid(onQuickReport: (ReportCategory) -> Unit) {
    val actions = listOf(
        QuickReportAction("Pothole", Icons.Default.ReportProblem, ReportCategory.Roads),
        QuickReportAction("Garbage", Icons.Default.Delete, ReportCategory.Waste),
        QuickReportAction("Streetlight", Icons.Default.Lightbulb, ReportCategory.Streetlights),
        QuickReportAction("Road Damage", Icons.Default.Construction, ReportCategory.Roads),
        QuickReportAction("Drainage", Icons.Default.WaterDamage, ReportCategory.Drainage),
        QuickReportAction("Water Leak", Icons.Default.WaterDrop, ReportCategory.Water),
        QuickReportAction("Food & Hygiene", Icons.Default.Restaurant, ReportCategory.FoodHygiene),
        QuickReportAction("Public Facility", Icons.Default.AccountBalance, ReportCategory.Infrastructure)
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        actions.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { action ->
                    CivicSurfaceCard(Modifier.weight(1f).clickable { onQuickReport(action.category) }) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CivicIconTile(action.icon, action.label)
                            Text(
                                action.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 6.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityPulse(uiState: HomeUiState) {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(17.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Community pulse", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("↗ 12% this month", style = MaterialTheme.typography.labelSmall, color = CivicSuccess, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().padding(top = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                PulseRing(uiState.pulseScore)
                Spacer(Modifier.width(18.dp))
                PulseMetric("${uiState.totalReportedCount}", "Issues reported", Modifier.weight(1f))
                PulseMetric("${uiState.totalResolvedCount}", "Resolved", Modifier.weight(1f))
                PulseMetric(uiState.resolutionRate, "Resolution", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PersonalCivicStatsCard(uiState: HomeUiState) {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp)) {
            Text("Your civic contributions", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                PersonalStat("${uiState.activeCount + uiState.resolvedCount}", "My Reports")
                PersonalStat("${uiState.inProgressCount}", "In Progress")
                PersonalStat("${uiState.resolvedCount}", "Resolved")
                PersonalStat("${uiState.pendingVerificationCount}", "Verify")
            }
        }
    }
}

@Composable
private fun PersonalStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PulseRing(score: Int) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .size(78.dp)
            .drawBehind {
                drawArc(Color(0xFFE8EEF7), 0f, 360f, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Butt))
                drawArc(primary, -90f, 313f, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Butt))
            },
        contentAlignment = Alignment.Center
    ) {
        Text("$score", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun PulseMetric(value: String, label: String, modifier: Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HomeReportCard(report: HomeReportPreview, onClick: () -> Unit) {
    CivicSurfaceCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            CivicIconTile(
                icon = when (report.category) {
                    "Garbage & Waste" -> Icons.Default.Delete
                    "Road & Potholes" -> Icons.Default.Construction
                    "Streetlights" -> Icons.Default.Lightbulb
                    "Food & Hygiene" -> Icons.Default.Restaurant
                    "Drainage" -> Icons.Default.WaterDamage
                    "Water Supply" -> Icons.Default.WaterDrop
                    "Public Infrastructure" -> Icons.Default.AccountBalance
                    else -> Icons.Default.ReportProblem
                },
                contentDescription = report.category
            )
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(report.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${report.location} · ${report.relativeDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        report.status,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(statusColor(report.status).copy(alpha = .12f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor(report.status),
                        fontWeight = FontWeight.ExtraBold
                    )
                    AiConfidenceBadge(report.aiConfidence)
                }
            }
            Icon(Icons.Default.ChevronRight, "View report", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun statusColor(status: String): Color = when (status) {
    "Resolved", "Citizen Verified" -> CivicSuccess
    "In Progress", "Assigned" -> CivicPurple
    "Resolution Submitted" -> CivicWarning
    else -> CivicBlue
}

@Composable
private fun EmptyReportsCard(onReportIssue: () -> Unit) {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Add, "No reports", tint = MaterialTheme.colorScheme.primary)
            Text("No reports yet", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Text("Your civic reports will appear here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onReportIssue) { Text("Report an issue") }
        }
    }
}
