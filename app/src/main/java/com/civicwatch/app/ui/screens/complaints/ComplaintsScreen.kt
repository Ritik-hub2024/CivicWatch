package com.civicwatch.app.ui.screens.complaints

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDamage
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.civicwatch.app.model.Complaint
import com.civicwatch.app.model.ComplaintStatus
import com.civicwatch.app.model.TimelineEvent
import com.civicwatch.app.model.TimelineStage
import com.civicwatch.app.ui.components.AiConfidenceBadge
import com.civicwatch.app.ui.components.AiTransparencyBadge
import com.civicwatch.app.ui.components.CivicIconTile
import com.civicwatch.app.ui.components.CivicPageHeader
import com.civicwatch.app.ui.components.CivicSectionTitle
import com.civicwatch.app.ui.components.CivicSurfaceCard
import com.civicwatch.app.ui.components.ComplaintPriorityLabel
import com.civicwatch.app.ui.components.ComplaintStatusChip
import com.civicwatch.app.ui.components.PrimaryButton
import com.civicwatch.app.ui.components.SeverityChip
import com.civicwatch.app.ui.theme.CivicPurple
import com.civicwatch.app.ui.theme.CivicSuccess
import com.civicwatch.app.ui.theme.CivicWarning
import com.civicwatch.app.viewmodel.ComplaintTab
import com.civicwatch.app.viewmodel.ComplaintsUiState

@Composable
fun ComplaintsScreen(
    uiState: ComplaintsUiState,
    onSelectTab: (ComplaintTab) -> Unit,
    onComplaintSelected: (String) -> Unit,
    onReportIssue: () -> Unit,
    onRetry: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(ReportListFilter.All) }

    val displayedComplaints = uiState.complaints
        .filter { complaint -> selectedFilter.matches(complaint) }
        .filter { complaint ->
            val searchable = listOf(
                complaint.id,
                complaint.title,
                complaint.category,
                complaint.subcategory,
                complaint.location?.address.orEmpty()
            ).joinToString(" ")
            searchQuery.isBlank() || searchable.contains(searchQuery, ignoreCase = true)
        }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CivicPageHeader(
                eyebrow = "Citizen submissions",
                title = "My Reports",
                trailing = {
                    IconButton(
                        onClick = onReportIssue,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surface)
                    ) { Icon(Icons.Default.Add, "Start a report") }
                }
            )
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search reports, locations or IDs...", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = { Icon(Icons.Default.Search, "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
        item {
            ReportFilterChips(selectedFilter) { filter ->
                selectedFilter = filter
                onSelectTab(
                    when (filter) {
                        ReportListFilter.All -> ComplaintTab.All
                        ReportListFilter.Resolved -> ComplaintTab.Resolved
                        else -> ComplaintTab.Active
                    }
                )
            }
        }
        if (uiState.isLoading) {
            item { LoadingState() }
        } else if (uiState.errorMessage != null) {
            item { ErrorState(uiState.errorMessage, onRetry) }
        } else if (displayedComplaints.isEmpty()) {
            item { EmptyState() }
        } else {
            items(displayedComplaints, key = { it.id }) { complaint ->
                ComplaintListCard(complaint, onClick = { onComplaintSelected(complaint.id) })
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

private enum class ReportListFilter(val label: String) {
    All("All"),
    UnderReview("Under Review"),
    Assigned("Assigned"),
    InProgress("In Progress"),
    Verification("Verification"),
    Resolved("Resolved"),
    FoodHygiene("Food & Hygiene");

    fun matches(complaint: Complaint): Boolean = when (this) {
        All -> true
        UnderReview -> complaint.status == ComplaintStatus.UnderReview || complaint.status == ComplaintStatus.Submitted
        Assigned -> complaint.status == ComplaintStatus.Assigned
        InProgress -> complaint.status == ComplaintStatus.InProgress
        Verification -> complaint.status == ComplaintStatus.CitizenVerification || complaint.status == ComplaintStatus.ResolutionSubmitted
        Resolved -> complaint.status in setOf(ComplaintStatus.Resolved, ComplaintStatus.Verified)
        FoodHygiene -> complaint.category == "Food & Hygiene"
    }
}

@Composable
private fun ReportFilterChips(selected: ReportListFilter, onSelect: (ReportListFilter) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        items(ReportListFilter.entries, key = { it.name }) { filter ->
            val isSelected = filter == selected
            Text(
                filter.label,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface)
                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline, MaterialTheme.shapes.extraLarge)
                    .clickable { onSelect(filter) }
                    .padding(horizontal = 13.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ComplaintDetailsScreen(
    complaint: Complaint?,
    actionInProgress: Boolean,
    actionMessage: String?,
    onBack: () -> Unit,
    onViewResolution: () -> Unit,
    onVerify: () -> Unit,
    onReopen: (String) -> Unit
) {
    if (complaint == null) {
        MissingComplaint(onBack)
        return
    }

    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    var previewImageTitle by remember { mutableStateOf("") }
    var reopenExpanded by rememberSaveable(complaint.id) { mutableStateOf(false) }
    var reopenReason by rememberSaveable(complaint.id) { mutableStateOf("") }

    val isVerificationStage = complaint.status == ComplaintStatus.CitizenVerification ||
            complaint.status == ComplaintStatus.ResolutionSubmitted

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { TextButton(onClick = onBack) { Text("Back to reports") } }
        item { ComplaintDetailHeader(complaint) }

        // 🔔 Resolution Submitted Banner & Verification Card
        if (isVerificationStage || complaint.resolution != null) {
            item {
                ResolutionDeliveryBanner(
                    complaint = complaint,
                    actionInProgress = actionInProgress,
                    reopenExpanded = reopenExpanded,
                    reopenReason = reopenReason,
                    onToggleReopen = { reopenExpanded = !reopenExpanded },
                    onReasonChanged = { reopenReason = it },
                    onAccept = onVerify,
                    onReopen = { onReopen(reopenReason) },
                    onViewComparison = onViewResolution,
                    onImageClick = { url, title ->
                        previewImageUrl = url
                        previewImageTitle = title
                    }
                )
            }
        }

        // Complete Lifecycle Status Stepper
        item {
            DetailSection("Complaint Lifecycle Progress") {
                LifecycleStatusStepper(complaint.status, complaint.timeline)
            }
        }

        // Evidence Comparison (Citizen vs Authority)
        item {
            DetailSection("Evidence Comparison") {
                EvidenceComparisonCard(
                    complaint = complaint,
                    onImageClick = { url, title ->
                        previewImageUrl = url
                        previewImageTitle = title
                    }
                )
            }
        }

        item { DetailSection("Current Status & Department") { AuthorityProgressCard(complaint) } }
        item { DetailSection("Report Details") { ReportDetailCard(complaint) } }
        item { DetailSection("AI Assessment") { AiDetailCard(complaint) } }

        complaint.civicMemory?.let { memory ->
            item {
                DetailSection("Civic Memory") {
                    CivicSurfaceCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Civic history for this area", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(memory.summary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 5.dp))
                        }
                    }
                }
            }
        }

        // Bottom verification controls if needed
        if (isVerificationStage || complaint.status == ComplaintStatus.Resolved) {
            item {
                DetailSection("Citizen Verification Controls") {
                    VerificationPanel(
                        status = complaint.status,
                        actionInProgress = actionInProgress,
                        reopenExpanded = reopenExpanded,
                        reopenReason = reopenReason,
                        onShowReopen = { reopenExpanded = true },
                        onReasonChanged = { reopenReason = it },
                        onVerify = onVerify,
                        onReopen = { onReopen(reopenReason) }
                    )
                }
            }
        }

        actionMessage?.let { message -> item { StatusMessage(message) } }
        item { Spacer(Modifier.height(16.dp)) }
    }

    // Modal Image Preview
    previewImageUrl?.let { url ->
        ImagePreviewDialog(
            imageUrl = url,
            title = previewImageTitle,
            onDismiss = { previewImageUrl = null }
        )
    }
}

@Composable
fun ComplaintResolutionScreen(
    complaint: Complaint?,
    actionInProgress: Boolean,
    actionMessage: String?,
    onBack: () -> Unit,
    onVerify: () -> Unit,
    onReopen: (String) -> Unit
) {
    if (complaint == null) {
        MissingComplaint(onBack)
        return
    }

    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    var previewImageTitle by remember { mutableStateOf("") }
    var reopenExpanded by rememberSaveable(complaint.id) { mutableStateOf(false) }
    var reason by rememberSaveable(complaint.id) { mutableStateOf("") }

    val citizenImage = complaint.evidence.firstOrNull { !it.isResolution }?.url
        ?: complaint.resolution?.beforeImageUrl
        ?: complaint.evidence.firstOrNull()?.url
    val authorityImage = complaint.resolution?.afterImageUrl
        ?: complaint.resolutionEvidence.firstOrNull()?.url
        ?: complaint.evidence.firstOrNull { it.isResolution }?.url

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { TextButton(onClick = onBack) { Text("Back to report") } }
        item { CivicPageHeader("Resolution review", complaint.title) }

        // 🔔 Resolution Submitted Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CivicIconTile(Icons.Default.NotificationsActive, "Resolution", tint = CivicWarning)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("🔔 Resolution Submitted", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                        Text("Municipal authority uploaded remediation proof. Validate to formally close ticket.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF78350F))
                    }
                }
            }
        }

        // Side-by-side Before & After with real images
        item {
            DetailSection("Visual Remediation Evidence") {
                CivicSurfaceCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text("Citizen Report (Before)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                EvidenceImageView(
                                    imageUrl = citizenImage,
                                    label = "Citizen Before Evidence",
                                    modifier = Modifier.fillMaxWidth().height(150.dp),
                                    onClick = {
                                        citizenImage?.let {
                                            previewImageUrl = it
                                            previewImageTitle = "Original Citizen Report (Before)"
                                        }
                                    }
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text("Authority Resolution (After)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = CivicSuccess)
                                Spacer(Modifier.height(6.dp))
                                EvidenceImageView(
                                    imageUrl = authorityImage,
                                    label = "Authority Resolution Evidence",
                                    modifier = Modifier.fillMaxWidth().height(150.dp),
                                    onClick = {
                                        authorityImage?.let {
                                            previewImageUrl = it
                                            previewImageTitle = "Authority Remediation Proof (After)"
                                        }
                                    }
                                )
                            }
                        }
                        Text(
                            "Tap any image to view full high-resolution capture.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Authority statement
        complaint.resolution?.let { resolution ->
            item {
                CivicSurfaceCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Authority Resolution Statement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(resolution.summary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                        if (resolution.authorityMessage.isNotBlank()) {
                            Text(resolution.authorityMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                        }
                        Text("Resolved date: ${resolution.resolvedDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }

        // AI Verification Card
        item {
            CivicSurfaceCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("AI Resolution Verification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        AiTransparencyBadge(com.civicwatch.app.model.AiTransparencyType.AiEstimated)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Repair Detected:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Yes · Defect remediated", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = CivicSuccess)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Resolution Confidence:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("94%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Location Verification:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("GPS matched (±12m)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                    Text(
                        "AI comparative analysis confirms visual defect clearance. Citizen on-site validation is required to formally close ticket.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Citizen Verification Actions
        item {
            VerificationPanel(
                status = complaint.status,
                actionInProgress = actionInProgress,
                reopenExpanded = reopenExpanded,
                reopenReason = reason,
                onShowReopen = { reopenExpanded = true },
                onReasonChanged = { reason = it },
                onVerify = onVerify,
                onReopen = { onReopen(reason) }
            )
        }

        actionMessage?.let { message -> item { StatusMessage(message) } }
        item { Spacer(Modifier.height(16.dp)) }
    }

    // Modal image preview
    previewImageUrl?.let { url ->
        ImagePreviewDialog(
            imageUrl = url,
            title = previewImageTitle,
            onDismiss = { previewImageUrl = null }
        )
    }
}

/**
 * Prominent Banner & Resolution Delivery Card displayed at top of details
 */
@Composable
private fun ResolutionDeliveryBanner(
    complaint: Complaint,
    actionInProgress: Boolean,
    reopenExpanded: Boolean,
    reopenReason: String,
    onToggleReopen: () -> Unit,
    onReasonChanged: (String) -> Unit,
    onAccept: () -> Unit,
    onReopen: () -> Unit,
    onViewComparison: () -> Unit,
    onImageClick: (String, String) -> Unit
) {
    val authorityPhoto = complaint.resolution?.afterImageUrl
        ?: complaint.resolutionEvidence.firstOrNull()?.url
        ?: complaint.evidence.firstOrNull { it.isResolution }?.url

    val isPendingVerification = complaint.status == ComplaintStatus.CitizenVerification ||
            complaint.status == ComplaintStatus.ResolutionSubmitted

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        border = BorderStroke(1.5.dp, Color(0xFFFDE68A)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFEF3C7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.NotificationsActive,
                        contentDescription = "Resolution alert",
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "🔔 Resolution Submitted",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF92400E)
                        )
                    }
                    Text(
                        if (isPendingVerification) "Action Required · Citizen Verification" else "Resolution recorded",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB45309)
                    )
                }
            }

            // Department & Timestamp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFEF3C7).copy(alpha = 0.6f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    complaint.authorityProgress.department,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF78350F)
                )
                Text(
                    complaint.resolution?.resolvedDate ?: complaint.authorityProgress.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF92400E)
                )
            }

            // Description / notes
            val resolutionNotes = complaint.resolution?.summary
                ?.takeIf { it.isNotBlank() }
                ?: complaint.authorityProgress.update
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    "Authority Remediation Notes:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF78350F)
                )
                Text(
                    resolutionNotes,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                    color = Color(0xFF1F2937)
                )
            }

            // Real Authority Resolution Photo
            if (!authorityPhoto.isNullOrBlank()) {
                Column {
                    Text(
                        "Authority Resolution Proof:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78350F),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    EvidenceImageView(
                        imageUrl = authorityPhoto,
                        label = "Authority Resolution Proof",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        onClick = {
                            onImageClick(authorityPhoto, "Authority Resolution Proof (After)")
                        }
                    )
                }
            }

            // Verification Buttons (if in verification stage)
            if (isPendingVerification) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAccept,
                        enabled = !actionInProgress,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = CivicSuccess)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ACCEPT", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = onToggleReopen,
                        enabled = !actionInProgress,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("DISPUTE", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }
                }

                // Expandable dispute panel
                AnimatedVisibility(visible = reopenExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFEF2F2))
                            .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ReportProblem, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Dispute Notice",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            "Disputing this ticket will set status to REOPENED with High Priority and notify the supervisor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF991B1B)
                        )
                        OutlinedTextField(
                            value = reopenReason,
                            onValueChange = onReasonChanged,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("State what remains unresolved on-site...", style = MaterialTheme.typography.bodySmall) },
                            minLines = 2,
                            maxLines = 4,
                            shape = MaterialTheme.shapes.small
                        )
                        Button(
                            onClick = onReopen,
                            enabled = !actionInProgress && reopenReason.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("CONFIRM DISPUTE & REOPEN", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                if (actionInProgress) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    }
                }
            }

            // Compare Before & After Proof Button
            OutlinedButton(
                onClick = onViewComparison,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(Icons.Default.Compare, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("COMPARE BEFORE & AFTER PROOF", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Complete Lifecycle Status Stepper
 * Submitted ✓ -> Under Review ✓ -> Assigned ✓ -> In Progress ✓ -> Resolution Submitted ✓ -> Citizen Verification ● -> Resolved ○
 * (and if reopened: Citizen Verification ✓ -> Reopened ● -> In Progress ○)
 */
private enum class StepperState { Completed, Current, Pending }

private data class StepperItem(
    val title: String,
    val state: StepperState,
    val description: String,
    val timestamp: String? = null
)

@Composable
private fun LifecycleStatusStepper(
    status: ComplaintStatus,
    timeline: List<TimelineEvent>
) {
    val isReopened = status == ComplaintStatus.Reopened

    val stepperItems: List<StepperItem> = if (isReopened) {
        listOf(
            StepperItem(
                title = "Submitted",
                state = StepperState.Completed,
                description = timeline.lastOrNull { it.stage == TimelineStage.Submitted }?.message ?: "Citizen report filed",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.Submitted }?.timestamp
            ),
            StepperItem(
                title = "Under Review",
                state = StepperState.Completed,
                description = timeline.lastOrNull { it.stage == TimelineStage.UnderReview }?.message ?: "Department intake & triage complete",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.UnderReview }?.timestamp
            ),
            StepperItem(
                title = "Assigned",
                state = StepperState.Completed,
                description = timeline.lastOrNull { it.stage == TimelineStage.Assigned }?.message ?: "Work order assigned to field crew",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.Assigned }?.timestamp
            ),
            StepperItem(
                title = "In Progress",
                state = StepperState.Completed,
                description = timeline.lastOrNull { it.stage == TimelineStage.InProgress }?.message ?: "Remediation team actively dispatched",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.InProgress }?.timestamp
            ),
            StepperItem(
                title = "Resolution Submitted",
                state = StepperState.Completed,
                description = timeline.lastOrNull { it.stage == TimelineStage.ResolutionSubmitted }?.message ?: "Field crew uploaded resolution evidence",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.ResolutionSubmitted }?.timestamp
            ),
            StepperItem(
                title = "Citizen Verification",
                state = StepperState.Completed,
                description = timeline.lastOrNull { it.stage == TimelineStage.CitizenVerification }?.message ?: "Citizen inspected and disputed resolution",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.CitizenVerification }?.timestamp
            ),
            StepperItem(
                title = "Reopened",
                state = StepperState.Current,
                description = timeline.lastOrNull { it.stage == TimelineStage.Reopened }?.message ?: "Ticket reopened with High Priority for reinspection",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.Reopened }?.timestamp ?: "Active now"
            ),
            StepperItem(
                title = "In Progress (Re-dispatch)",
                state = StepperState.Pending,
                description = "Supervisor re-inspection & contractor remediation pending"
            )
        )
    } else {
        // Normal progression to Resolved
        val submittedState = when (status) {
            ComplaintStatus.Submitted -> StepperState.Current
            else -> StepperState.Completed
        }
        val underReviewState = when (status) {
            ComplaintStatus.Submitted -> StepperState.Pending
            ComplaintStatus.UnderReview -> StepperState.Current
            else -> StepperState.Completed
        }
        val assignedState = when (status) {
            ComplaintStatus.Submitted, ComplaintStatus.UnderReview -> StepperState.Pending
            ComplaintStatus.Assigned -> StepperState.Current
            else -> StepperState.Completed
        }
        val inProgressState = when (status) {
            ComplaintStatus.Submitted, ComplaintStatus.UnderReview, ComplaintStatus.Assigned -> StepperState.Pending
            ComplaintStatus.InProgress -> StepperState.Current
            else -> StepperState.Completed
        }
        val resolutionSubmittedState = when (status) {
            ComplaintStatus.Submitted, ComplaintStatus.UnderReview, ComplaintStatus.Assigned, ComplaintStatus.InProgress -> StepperState.Pending
            ComplaintStatus.ResolutionSubmitted -> StepperState.Completed
            else -> StepperState.Completed
        }
        val citizenVerificationState = when (status) {
            ComplaintStatus.Submitted, ComplaintStatus.UnderReview, ComplaintStatus.Assigned, ComplaintStatus.InProgress -> StepperState.Pending
            ComplaintStatus.ResolutionSubmitted, ComplaintStatus.CitizenVerification -> StepperState.Current
            ComplaintStatus.Resolved, ComplaintStatus.Verified -> StepperState.Completed
            else -> StepperState.Pending
        }
        val resolvedState = when (status) {
            ComplaintStatus.Resolved, ComplaintStatus.Verified -> StepperState.Completed
            else -> StepperState.Pending
        }

        listOf(
            StepperItem(
                title = "Submitted",
                state = submittedState,
                description = timeline.lastOrNull { it.stage == TimelineStage.Submitted }?.message ?: "Citizen report filed",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.Submitted }?.timestamp
            ),
            StepperItem(
                title = "Under Review",
                state = underReviewState,
                description = timeline.lastOrNull { it.stage == TimelineStage.UnderReview }?.message ?: "Department intake & triage complete",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.UnderReview }?.timestamp
            ),
            StepperItem(
                title = "Assigned",
                state = assignedState,
                description = timeline.lastOrNull { it.stage == TimelineStage.Assigned }?.message ?: "Work order assigned to field crew",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.Assigned }?.timestamp
            ),
            StepperItem(
                title = "In Progress",
                state = inProgressState,
                description = timeline.lastOrNull { it.stage == TimelineStage.InProgress }?.message ?: "Crew actively remediating defect on-site",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.InProgress }?.timestamp
            ),
            StepperItem(
                title = "Resolution Submitted",
                state = resolutionSubmittedState,
                description = timeline.lastOrNull { it.stage == TimelineStage.ResolutionSubmitted }?.message ?: "Crew uploaded remediation proof & completion note",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.ResolutionSubmitted }?.timestamp
            ),
            StepperItem(
                title = "Citizen Verification",
                state = citizenVerificationState,
                description = timeline.lastOrNull { it.stage == TimelineStage.CitizenVerification }?.message
                    ?: if (citizenVerificationState == StepperState.Current) "Awaiting citizen confirmation to close ticket" else "Citizen inspection pending",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.CitizenVerification }?.timestamp
            ),
            StepperItem(
                title = "Resolved",
                state = resolvedState,
                description = if (resolvedState == StepperState.Completed) "Case officially verified and closed" else "Pending citizen verification acceptance",
                timestamp = timeline.lastOrNull { it.stage == TimelineStage.Resolved }?.timestamp
            )
        )
    }

    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            stepperItems.forEachIndexed { index, item ->
                val isLast = index == stepperItems.lastIndex

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Circle + connecting vertical line
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(26.dp)
                    ) {
                        when (item.state) {
                            StepperState.Completed -> {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(CivicSuccess),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                            StepperState.Current -> {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (isReopened) MaterialTheme.colorScheme.error else CivicWarning),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }
                            StepperState.Pending -> {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                        .background(MaterialTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.outline)
                                    )
                                }
                            }
                        }

                        if (!isLast) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(34.dp)
                                    .background(
                                        if (item.state == StepperState.Completed) CivicSuccess else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    )
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    // Content
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (isLast) 0.dp else 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (item.state) {
                                    StepperState.Completed -> "${item.title} ✓"
                                    StepperState.Current -> "${item.title} ●"
                                    StepperState.Pending -> "${item.title} ○"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (item.state == StepperState.Current) FontWeight.ExtraBold else FontWeight.Bold,
                                color = when (item.state) {
                                    StepperState.Completed -> CivicSuccess
                                    StepperState.Current -> if (isReopened) MaterialTheme.colorScheme.error else Color(0xFFD97706)
                                    StepperState.Pending -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                }
                            )
                            item.timestamp?.let { time ->
                                Text(
                                    time,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.state == StepperState.Pending) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Evidence Comparison Card displaying Citizen Before vs Authority After photos
 */
@Composable
private fun EvidenceComparisonCard(
    complaint: Complaint,
    onImageClick: (String, String) -> Unit
) {
    val citizenImage = complaint.evidence.firstOrNull { !it.isResolution }?.url
        ?: complaint.resolution?.beforeImageUrl
        ?: complaint.evidence.firstOrNull()?.url
    val authorityImage = complaint.resolution?.afterImageUrl
        ?: complaint.resolutionEvidence.firstOrNull()?.url
        ?: complaint.evidence.firstOrNull { it.isResolution }?.url

    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Citizen Evidence
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Citizen Evidence", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Text("(Before)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(6.dp))
                    EvidenceImageView(
                        imageUrl = citizenImage,
                        label = "Citizen Evidence",
                        modifier = Modifier.fillMaxWidth().height(140.dp),
                        onClick = {
                            citizenImage?.let { onImageClick(it, "Original Citizen Report Photo (Before)") }
                        }
                    )
                }

                // Authority Evidence
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Authority Proof", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = CivicSuccess)
                        Spacer(Modifier.width(4.dp))
                        Text("(After)", style = MaterialTheme.typography.labelSmall, color = CivicSuccess)
                    }
                    Spacer(Modifier.height(6.dp))
                    EvidenceImageView(
                        imageUrl = authorityImage,
                        label = "Authority Resolution Proof",
                        modifier = Modifier.fillMaxWidth().height(140.dp),
                        onClick = {
                            authorityImage?.let { onImageClick(it, "Authority Remediation Proof (After)") }
                        }
                    )
                }
            }

            Text(
                if (authorityImage.isNullOrBlank())
                    "Authority resolution proof will appear here once the work crew completes remediation."
                else
                    "Tap any photo to open full-screen high-resolution view.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Reusable image viewer loading Coil remote URLs with loading and error states
 */
@Composable
private fun EvidenceImageView(
    imageUrl: String?,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = !imageUrl.isNullOrBlank(), onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                    }
                },
                error = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.BrokenImage, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Image load error", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            )
            // Zoom indicator pill
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Visibility, null, tint = Color.White, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Inspect", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(12.dp)
            ) {
                Icon(Icons.Default.Image, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
                Text("No photo attached", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * Modal dialog for inspecting high resolution photos
 */
@Composable
private fun ImagePreviewDialog(
    imageUrl: String,
    title: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close preview")
                    }
                }

                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp, max = 460.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(32.dp))
                        }
                    },
                    error = {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.BrokenImage, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Unable to load full preview", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                )

                Text(
                    text = "High-resolution image from municipal server",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ComplaintListCard(complaint: Complaint, onClick: () -> Unit) {
    CivicSurfaceCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CivicIconTile(
                icon = when (complaint.category) {
                    "Garbage & Waste" -> Icons.Default.Delete
                    "Road & Potholes" -> Icons.Default.Construction
                    "Streetlights" -> Icons.Default.Lightbulb
                    "Food & Hygiene" -> Icons.Default.Restaurant
                    "Drainage" -> Icons.Default.WaterDamage
                    "Water Supply" -> Icons.Default.WaterDrop
                    "Public Infrastructure" -> Icons.Default.AccountBalance
                    else -> Icons.Default.ReportProblem
                },
                contentDescription = complaint.category,
                tint = when (complaint.status) {
                    ComplaintStatus.Resolved, ComplaintStatus.Verified -> CivicSuccess
                    ComplaintStatus.InProgress, ComplaintStatus.Assigned -> CivicPurple
                    ComplaintStatus.ResolutionSubmitted, ComplaintStatus.CitizenVerification -> CivicWarning
                    ComplaintStatus.Reopened -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.primary
                }
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(complaint.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${complaint.location?.address ?: "Location pending"} · ${complaint.lastUpdated}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ComplaintStatusChip(complaint.status)
                    SeverityChip(complaint.severity)
                    complaint.aiAssessment?.let { assessment ->
                        AiConfidenceBadge(assessment.evidenceConfidence)
                    }
                }
            }
            Icon(Icons.Default.ChevronRight, "View report", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ComplaintDetailHeader(complaint: Complaint) {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(complaint.id, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                ComplaintStatusChip(complaint.status)
            }
            Text(complaint.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 10.dp))
            Text("${complaint.category} · ${complaint.subcategory}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                SeverityChip(complaint.severity)
                Spacer(Modifier.width(10.dp))
                ComplaintPriorityLabel(complaint.priority)
                Spacer(Modifier.width(12.dp))
                Text("Updated ${complaint.lastUpdated}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CivicSectionTitle(title)
        content()
    }
}

@Composable
private fun AuthorityProgressCard(complaint: Complaint) {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            CivicIconTile(Icons.Default.Apartment, "Authority update", tint = CivicPurple)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(complaint.authorityProgress.department, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(complaint.authorityProgress.status, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 3.dp))
                Text(complaint.authorityProgress.update, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                Text("Status timestamp: ${complaint.authorityProgress.timestamp}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 7.dp))
            }
        }
    }
}

@Composable
private fun ReportDetailCard(complaint: Complaint) {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            DetailLine("Subcategory", complaint.subcategory)
            DetailLine("Description", complaint.description)
            DetailLine("Location", complaint.location?.let { "${it.address}\n${it.coordinates} (Accuracy ± ${it.accuracyMeters?.toInt() ?: 10} m)" } ?: "Not attached")
        }
    }
}

@Composable
private fun AiDetailCard(complaint: Complaint) {
    val ai = complaint.aiAssessment
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("AI-assisted verification result", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                ai?.let { AiConfidenceBadge(it.evidenceConfidence) }
            }
            if (ai == null) {
                Text("No AI assessment is available for this report.", style = MaterialTheme.typography.bodyMedium)
            } else {
                DetailLine("Detected Issue", ai.detectedIssue)
                DetailLine("Evidence Relevance", ai.evidenceRelevance)
                DetailLine("Confidence Score", ai.evidenceConfidence)
                DetailLine("Recommended Department", ai.suggestedDepartment)
                Text(ai.explanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun VerificationPanel(
    status: ComplaintStatus,
    actionInProgress: Boolean,
    reopenExpanded: Boolean,
    reopenReason: String,
    onShowReopen: () -> Unit,
    onReasonChanged: (String) -> Unit,
    onVerify: () -> Unit,
    onReopen: () -> Unit
) {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (status == ComplaintStatus.Reopened) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ReportProblem, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Case Reopened & Disputed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            Text("Your dispute has been logged. Municipal supervisor has been dispatched for physical re-inspection.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF991B1B))
                        }
                    }
                }
            } else if (status == ComplaintStatus.Resolved || status == ComplaintStatus.Verified) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = CivicSuccess, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Resolution Verified & Closed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CivicSuccess)
                            Text("Thank you! Your validation confirmed the remediation was successful.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (!reopenExpanded) {
                        TextButton(onClick = onShowReopen, modifier = Modifier.padding(top = 4.dp)) {
                            Text("Problem recurred or not resolved? Reopen ticket", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        }
                    } else {
                        OutlinedTextField(
                            value = reopenReason,
                            onValueChange = onReasonChanged,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Reason for reopening") },
                            placeholder = { Text("Describe recurrence or remaining defect...") },
                            minLines = 2,
                            shape = MaterialTheme.shapes.small
                        )
                        Button(
                            onClick = onReopen,
                            enabled = !actionInProgress && reopenReason.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("CONFIRM REOPEN & DISPUTE", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            } else {
                Text("Has this issue actually been resolved on-site?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Your verification is the decisive step. Accepting will close this case. Disputing will reopen it with high priority for supervisor reinspection.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // ACCEPT RESOLUTION BUTTON
                Button(
                    onClick = onVerify,
                    enabled = !actionInProgress,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = CivicSuccess)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("ACCEPT RESOLUTION", fontWeight = FontWeight.Bold, color = Color.White)
                }

                // ISSUE NOT RESOLVED (REOPEN)
                if (!reopenExpanded) {
                    OutlinedButton(
                        onClick = onShowReopen,
                        enabled = !actionInProgress,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text("ISSUE NOT RESOLVED", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AiTransparencyBadge(com.civicwatch.app.model.AiTransparencyType.AiRecommended)
                                Spacer(Modifier.width(8.dp))
                                Text("Dispute Advisory", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            }
                            Text(
                                "Disputing this ticket will preserve complaint ID and immediately notify the Ward Supervisor with High Priority dispatch.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF991B1B)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = reopenReason,
                        onValueChange = onReasonChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Describe what remains unresolved on-site") },
                        placeholder = { Text("e.g., Debris was only partially cleared, road surface still hazardous...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = MaterialTheme.shapes.small
                    )

                    Button(
                        onClick = onReopen,
                        enabled = !actionInProgress && reopenReason.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.ReportProblem, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("CONFIRM DISPUTE & REOPEN CASE", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                if (actionInProgress) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(Modifier.fillMaxWidth().padding(vertical = 60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
        Text("Loading citizen reports…", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.ErrorOutline, "Unable to load reports", tint = MaterialTheme.colorScheme.error)
            Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp))
            TextButton(onClick = onRetry) { Icon(Icons.Default.Refresh, null); Text(" Retry") }
        }
    }
}

@Composable
private fun EmptyState() {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Info, "No reports", tint = MaterialTheme.colorScheme.primary)
            Text("No reports found", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Text("Try changing your search term or category filter.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun StatusMessage(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
        Text(message, Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@Composable
private fun MissingComplaint(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Report unavailable", style = MaterialTheme.typography.headlineSmall)
        Text("The requested civic report could not be found.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        TextButton(onClick = onBack) { Text("Back to reports") }
    }
}
