package com.civicwatch.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.civicwatch.app.model.ComplaintPriority
import com.civicwatch.app.model.ComplaintSeverity
import com.civicwatch.app.model.ComplaintStatus
import com.civicwatch.app.ui.theme.CivicElevation
import com.civicwatch.app.ui.theme.CivicPurple
import com.civicwatch.app.ui.theme.CivicSuccess
import com.civicwatch.app.ui.theme.CivicWarning
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning

@Composable
fun CivicPageHeader(
    eyebrow: String,
    title: String,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(eyebrow, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun CivicSurfaceCard(
    modifier: Modifier = Modifier,
    content: ColumnScopeContent
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = CivicElevation.card),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(content = content)
    }
}

typealias ColumnScopeContent = @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit

@Composable
fun CivicSectionTitle(title: String, action: @Composable (() -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}

@Composable
fun CivicIconTile(icon: ImageVector, contentDescription: String, tint: Color = MaterialTheme.colorScheme.primary) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(tint.copy(alpha = 0.11f)),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun ComplaintStatusChip(status: ComplaintStatus, modifier: Modifier = Modifier) {
    val (background, foreground) = when (status) {
        ComplaintStatus.Resolved, ComplaintStatus.Verified -> CivicSuccess.copy(alpha = 0.12f) to CivicSuccess
        ComplaintStatus.Reopened -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        ComplaintStatus.InProgress, ComplaintStatus.Assigned -> CivicPurple.copy(alpha = 0.12f) to CivicPurple
        ComplaintStatus.ResolutionSubmitted, ComplaintStatus.CitizenVerification -> CivicWarning.copy(alpha = 0.13f) to CivicWarning
        ComplaintStatus.Submitted, ComplaintStatus.UnderReview -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
    }
    Text(
        status.label,
        modifier = modifier.clip(MaterialTheme.shapes.small).background(background).padding(horizontal = 8.dp, vertical = 5.dp),
        style = MaterialTheme.typography.labelSmall,
        color = foreground,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun SeverityChip(severity: ComplaintSeverity, modifier: Modifier = Modifier) {
    val (background, foreground) = when (severity) {
        ComplaintSeverity.Critical -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        ComplaintSeverity.High -> Color(0xFFFFF7ED) to Color(0xFFC2410C)
        ComplaintSeverity.Medium -> Color(0xFFFEFCE8) to Color(0xFFA16207)
        ComplaintSeverity.Low -> Color(0xFFF0FDF4) to Color(0xFF15803D)
    }
    Text(
        severity.label,
        modifier = modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(background)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelSmall,
        color = foreground,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun AiConfidenceBadge(confidence: String, modifier: Modifier = Modifier) {
    Text(
        "AI $confidence",
        modifier = modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun ComplaintPriorityLabel(priority: ComplaintPriority) {
    val color = when (priority) {
        ComplaintPriority.Critical -> MaterialTheme.colorScheme.error
        ComplaintPriority.High -> MaterialTheme.colorScheme.error
        ComplaintPriority.Medium -> CivicWarning
        ComplaintPriority.Low -> CivicSuccess
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(7.dp).clip(MaterialTheme.shapes.extraSmall).background(color))
        Text("${priority.label} priority", style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AiTransparencyBadge(type: com.civicwatch.app.model.AiTransparencyType, modifier: Modifier = Modifier) {
    val (bg, fg) = when (type) {
        com.civicwatch.app.model.AiTransparencyType.AiDetected -> Color(0xFFF3E8FF) to CivicPurple
        com.civicwatch.app.model.AiTransparencyType.AiEstimated -> Color(0xFFEFF6FF) to MaterialTheme.colorScheme.primary
        com.civicwatch.app.model.AiTransparencyType.AiRecommended -> Color(0xFFFEF3C7) to Color(0xFFB45309)
        com.civicwatch.app.model.AiTransparencyType.CitizenConfirmed -> Color(0xFFDCFCE7) to CivicSuccess
        com.civicwatch.app.model.AiTransparencyType.AuthorityConfirmed -> Color(0xFFF1F5F9) to Color(0xFF334155)
    }
    Text(
        type.label,
        modifier = modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        fontWeight = FontWeight.ExtraBold
    )
}

@Composable
fun DuplicateWarningCard(cluster: com.civicwatch.app.model.AiDuplicateCluster, modifier: Modifier = Modifier) {
    if (!cluster.isDuplicateSuspected) return
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCD34D)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Icon(
                androidx.compose.material.icons.Icons.Default.Warning,
                contentDescription = "Duplicate alert",
                tint = Color(0xFFB45309),
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Possible Duplicate Detected",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF92400E)
                )
                Text(
                    cluster.similarityReason ?: "An existing report with similar defect was found within ${cluster.distanceMeters?.toInt() ?: 50} meters.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF78350F),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
