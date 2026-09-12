package com.civicwatch.app.ui.screens.report

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDamage
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.civicwatch.app.model.AiAssessment
import com.civicwatch.app.model.ComplaintLocation
import com.civicwatch.app.model.ComplaintSeverity
import com.civicwatch.app.model.EvidenceItem
import com.civicwatch.app.model.ReportCategory
import com.civicwatch.app.ui.components.AiConfidenceBadge
import com.civicwatch.app.ui.components.CivicIconTile
import com.civicwatch.app.ui.components.CivicSurfaceCard
import com.civicwatch.app.ui.components.PrimaryButton
import com.civicwatch.app.ui.components.SeverityChip
import com.civicwatch.app.ui.theme.CivicBlue
import com.civicwatch.app.ui.theme.CivicPurple
import com.civicwatch.app.ui.theme.CivicSuccess
import com.civicwatch.app.ui.theme.CivicWarning
import com.civicwatch.app.viewmodel.AiAnalysisState
import com.civicwatch.app.viewmodel.LocationState
import com.civicwatch.app.viewmodel.ReportIssueUiState
import com.civicwatch.app.viewmodel.ReportIssueViewModel
import com.civicwatch.app.viewmodel.SubmissionState

@Composable
fun ReportIssueScreen(
    uiState: ReportIssueUiState,
    onSelectCategory: (ReportCategory) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    ReportFlowPage(1, "Choose issue", "Select the problem you want to report.", onBack) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ReportCategory.entries.chunked(2).forEach { rowCategories ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowCategories.forEach { category ->
                            CategorySelectionCard(
                                category = category,
                                selected = uiState.selectedCategory == category,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectCategory(category) }
                            )
                        }
                        if (rowCategories.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        item { PrimaryButton("CONTINUE", onContinue, enabled = uiState.selectedCategory != null) }
    }
}

@Composable
fun ReportSubcategoryScreen(
    uiState: ReportIssueUiState,
    subcategories: List<String>,
    onSelectSubcategory: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    ReportFlowPage(2, "Issue details", "Select the detail that best matches your report.", onBack) {
        item {
            Text(
                uiState.selectedCategory?.title.orEmpty(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                subcategories.forEach { subcategory ->
                    SelectableDetailCard(subcategory, uiState.selectedSubcategory == subcategory) {
                        onSelectSubcategory(subcategory)
                    }
                }
            }
        }
        item { PrimaryButton("CONTINUE", onContinue, enabled = uiState.selectedSubcategory != null) }
    }
}

@Composable
fun ReportEvidenceScreen(
    uiState: ReportIssueUiState,
    onOpenCamera: () -> Unit,
    onGalleryPicked: (List<String>) -> Unit,
    onRemoveEvidence: (String) -> Unit,
    onClearEvidence: () -> Unit,
    onAutoFill: () -> Unit = {},
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(ReportIssueViewModel.MAX_EVIDENCE)
    ) { uris -> onGalleryPicked(uris.map(Uri::toString)) }
    val canAddEvidence = uiState.evidence.size < ReportIssueViewModel.MAX_EVIDENCE

    ReportFlowPage(3, "Evidence", "Add a clear photo of the civic issue.", onBack) {
        item {
            EvidenceGuidanceCard()
        }
        item {
            if (uiState.evidence.isEmpty()) {
                EvidenceCameraShell(onOpenCamera = onOpenCamera)
            } else {
                EvidenceList(uiState.evidence, onRemoveEvidence)
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onOpenCamera, enabled = canAddEvidence, modifier = Modifier.weight(1f)) {
                    Text("Take photo", textAlign = TextAlign.Center)
                }
                OutlinedButton(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest.Builder()
                                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                .build()
                        )
                    },
                    enabled = canAddEvidence,
                    modifier = Modifier.weight(1f)
                ) { Text("Choose gallery", textAlign = TextAlign.Center) }
            }
        }
        if (uiState.evidence.isNotEmpty()) {
            item {
                Button(
                    onClick = onAutoFill,
                    enabled = !uiState.isAutoFilling,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = CivicPurple),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isAutoFilling) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("AI analyzing photo…")
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("AI AUTO-FILL REPORT FROM PHOTO")
                    }
                }
            }
            item {
                TextButton(onClick = onClearEvidence, modifier = Modifier.fillMaxWidth()) {
                    Text("Clear all evidence")
                }
            }
        }
        item { PrimaryButton("CONTINUE", onContinue) }
    }
}

@Composable
private fun EvidenceGuidanceCard() {
    CivicSurfaceCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text("Evidence guidance", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("• Capture the problem clearly and inside the frame.\n• Avoid blurry, dark or unrelated photos.\n• Clear evidence improves AI routing speed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
fun ReportDescriptionScreen(
    uiState: ReportIssueUiState,
    onTitleChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onSeverityChanged: (ComplaintSeverity) -> Unit,
    onVoiceParsed: (String) -> Unit = {},
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    var voiceMessage by rememberSaveable { mutableStateOf<String?>(null) }

    ReportFlowPage(4, "Describe the issue", "Give civic teams enough context to act.", onBack) {
        uiState.duplicateCluster?.let { cluster ->
            if (cluster.isDuplicateSuspected) {
                item { com.civicwatch.app.ui.components.DuplicateWarningCard(cluster) }
            }
        }
        item {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = onTitleChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Issue title") },
                placeholder = { Text("e.g. Large pothole near FC Road") },
                singleLine = true
            )
        }
        item {
            OutlinedTextField(
                value = uiState.description,
                onValueChange = onDescriptionChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Issue details") },
                placeholder = { Text("Describe what happened, exact landmark, and hazard to public safety.") },
                minLines = 4,
                maxLines = 7,
                supportingText = { Text("${uiState.description.length}/${ReportIssueViewModel.MAX_DESCRIPTION_LENGTH}") }
            )
        }
        item {
            Text("Severity level", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ComplaintSeverity.entries.forEach { severity ->
                    val isSelected = uiState.severity == severity
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.small)
                            .background(if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                            .clickable { onSeverityChanged(severity) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            severity.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Text(
                uiState.severity.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        item {
            VoiceInputButton(
                onRecognized = { spoken ->
                    onVoiceParsed(spoken)
                    voiceMessage = "Voice parsed: AI auto-structured title, category & description."
                },
                onMessage = { voiceMessage = it }
            )
        }
        (uiState.voiceMessage ?: voiceMessage)?.let { message ->
            item { Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) }
        }
        item {
            PrimaryButton(
                text = "CONTINUE",
                onClick = onContinue,
                enabled = uiState.title.isNotBlank() && uiState.description.isNotBlank()
            )
        }
    }
}

@Composable
fun ReportLocationScreen(
    uiState: ReportIssueUiState,
    onRequestLocation: () -> Unit,
    onPermissionDenied: () -> Unit,
    onSaveManualLocation: (String, String, String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true) onRequestLocation() else onPermissionDenied()
    }
    var showManualEditor by rememberSaveable { mutableStateOf(false) }
    var address by rememberSaveable(uiState.location?.address) { mutableStateOf(uiState.location?.address.orEmpty()) }
    var latitude by rememberSaveable(uiState.location?.latitude) { mutableStateOf(uiState.location?.latitude?.toString().orEmpty()) }
    var longitude by rememberSaveable(uiState.location?.longitude) { mutableStateOf(uiState.location?.longitude?.toString().orEmpty()) }

    ReportFlowPage(5, "Confirm location", "Use your current device location or choose it manually.", onBack) {
        item { LocationMapPreview() }
        item { LocationSummaryCard(uiState.location, uiState.locationState, uiState.locationMessage) }
        item {
            OutlinedButton(
                onClick = {
                    val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasPermission) onRequestLocation() else locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                },
                enabled = uiState.locationState != LocationState.Loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.locationState == LocationState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.width(18.dp).height(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Text(if (uiState.locationState == LocationState.Loading) "Detecting GPS location…" else "USE CURRENT LOCATION")
            }
        }
        item { TextButton(onClick = { showManualEditor = !showManualEditor }, modifier = Modifier.fillMaxWidth()) { Text(if (showManualEditor) "Hide manual entry" else "Enter location manually") } }
        if (showManualEditor) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth(), label = { Text("Address / Landmark") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(latitude, { latitude = it }, Modifier.weight(1f), label = { Text("Latitude") }, singleLine = true)
                        OutlinedTextField(longitude, { longitude = it }, Modifier.weight(1f), label = { Text("Longitude") }, singleLine = true)
                    }
                    Button(onClick = { onSaveManualLocation(address, latitude, longitude) }, modifier = Modifier.fillMaxWidth()) { Text("Attach manual location") }
                }
            }
        }
        item { PrimaryButton("CONTINUE", onContinue, enabled = uiState.location != null) }
    }
}

@Composable
private fun LocationMapPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(MaterialTheme.shapes.large)
            .background(Color(0xFFD9EAD4)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .fillMaxWidth(1.3f)
                .height(8.dp)
                .background(Color.White.copy(alpha = .85f))
                .graphicsLayer { rotationZ = 15f }
        )
        Box(
            Modifier
                .fillMaxWidth(1.3f)
                .height(8.dp)
                .background(Color.White.copy(alpha = .85f))
                .graphicsLayer { rotationZ = -12f; translationY = 62.dp.toPx() }
        )
        Icon(
            Icons.Default.LocationOn,
            "Selected report location",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(52.dp)
                .background(Color.White, CircleShape)
                .padding(5.dp)
        )
    }
}

@Composable
fun ReportAiReviewScreen(
    uiState: ReportIssueUiState,
    onRetry: () -> Unit,
    onAccept: (Boolean) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(uiState.aiAnalysisState) {
        if (uiState.aiAnalysisState == AiAnalysisState.Idle) onRetry()
    }

    ReportFlowPage(6, "AI-assisted verification", "Reviewing your evidence before submission.", onBack) {
        when (val analysis = uiState.aiAnalysisState) {
            AiAnalysisState.Loading -> item { LoadingAnalysisCard() }
            is AiAnalysisState.Available -> {
                val assessment = analysis.assessment
                val isRejected = assessment.validationStatus == com.civicwatch.app.model.AiValidationStatus.NoCivicIssueDetected
                val isMismatch = assessment.validationStatus == com.civicwatch.app.model.AiValidationStatus.CategoryMismatch

                item { AiAnalysisCard(assessment) }

                if (isRejected) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    Spacer(Modifier.width(8.dp))
                                    Text("NO SUPPORTED CIVIC ISSUE DETECTED", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                }
                                Text("Confidence: 0% · Relevance: LOW", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
                                Text(assessment.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(top = 4.dp))
                                Text(assessment.recommendedAction, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                } else if (isMismatch) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFB45309))
                                    Spacer(Modifier.width(8.dp))
                                    Text("CATEGORY MISMATCH DETECTED", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                }
                                Text(assessment.explanation, style = MaterialTheme.typography.bodySmall, color = Color(0xFF78350F), modifier = Modifier.padding(top = 4.dp))
                                Text(assessment.recommendedAction, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF92400E), modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { onAccept(false) }, modifier = Modifier.weight(1f)) {
                            Text("Keep my choices", textAlign = TextAlign.Center)
                        }
                        Button(onClick = { onAccept(true) }, modifier = Modifier.weight(1f)) {
                            Text("Accept suggestions", textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            is AiAnalysisState.Error -> {
                item { MessageCard(analysis.message, isError = true) }
                item { OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Retry analysis") } }
                item { TextButton(onClick = { onAccept(false) }, modifier = Modifier.fillMaxWidth()) { Text("Continue without AI suggestions") } }
            }
            AiAnalysisState.Idle -> {
                item { MessageCard("AI analysis has not started yet.") }
                item { OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Start analysis") } }
            }
        }
        item { MessageCard("AI provides advisory assistance only; you remain in control and nothing is submitted automatically.") }
        val canProceed = (uiState.aiAnalysisState as? AiAnalysisState.Available)?.assessment?.validationStatus != com.civicwatch.app.model.AiValidationStatus.NoCivicIssueDetected
        item {
            PrimaryButton(
                "REVIEW REPORT",
                onContinue,
                enabled = uiState.aiAnalysisState is AiAnalysisState.Available && uiState.aiSuggestionsAccepted != null && canProceed
            )
        }
    }
}

@Composable
fun ReportFinalReviewScreen(
    uiState: ReportIssueUiState,
    onEditCategory: () -> Unit,
    onEditSubcategory: () -> Unit,
    onEditEvidence: () -> Unit,
    onEditDescription: () -> Unit,
    onEditLocation: () -> Unit,
    onSubmit: () -> Unit,
    onSubmissionSuccess: () -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(uiState.submissionState) {
        if (uiState.submissionState is SubmissionState.Success) onSubmissionSuccess()
    }
    val submitting = uiState.submissionState is SubmissionState.Submitting

    ReportFlowPage(7, "Final review", "Make sure everything looks correct before submitting.", onBack) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "READY TO SUBMIT",
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(CivicBlue.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = CivicBlue,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        item { ReviewCard("Issue Title", uiState.title.ifBlank { uiState.selectedSubcategory ?: "Not specified" }, onEditDescription) }
        item { ReviewCard("Category", uiState.selectedCategory?.title ?: "Not selected", onEditCategory) }
        item { ReviewCard("Subcategory", uiState.selectedSubcategory ?: "Not selected", onEditSubcategory) }
        item { ReviewCard("Severity", "${uiState.severity.label} priority", onEditDescription) }
        item { ReviewCard("Evidence", if (uiState.evidence.isEmpty()) "No evidence attached" else "${uiState.evidence.size} photo(s) attached", onEditEvidence) }
        item { ReviewCard("Description", uiState.description.ifBlank { "No description added." }, onEditDescription) }
        item { ReviewCard("Location", uiState.location?.let { "${it.address}\n${it.coordinates}\n${it.source}" } ?: "Not attached", onEditLocation) }
        uiState.aiAssessment?.let { assessment -> item { AiAnalysisCard(assessment) } }
        if (uiState.submissionState is SubmissionState.Error) {
            item { MessageCard(uiState.submissionState.message, isError = true) }
        }
        if (submitting) item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        item { PrimaryButton(if (submitting) "Submitting…" else "SUBMIT REPORT", onSubmit, enabled = !submitting) }
    }
}

@Composable
fun ReportSubmittedScreen(uiState: ReportIssueUiState, onTrackComplaint: () -> Unit, onBackToHome: () -> Unit) {
    val submission = uiState.submissionState as? SubmissionState.Success
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 50.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(Color(0xFFDCFCE7), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Check, "Report submitted", tint = Color(0xFF16A34A), modifier = Modifier.size(48.dp)) }
        }
        item { Text("Report submitted", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center) }
        item {
            Text(
                "Your report has been successfully registered. You can track its progress from My Reports.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("REPORT ID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        submission?.complaintId ?: "CW-2026-48217",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text("Expected review · 24–48 hours", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        item { PrimaryButton("TRACK REPORT", onTrackComplaint) }
        item { OutlinedButton(onClick = onBackToHome, modifier = Modifier.fillMaxWidth()) { Text("BACK TO HOME") } }
    }
}

@Composable
private fun ReportFlowPage(step: Int, title: String, subtitle: String, onBack: () -> Unit, content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.semantics { contentDescription = "Go back" }
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                Column(Modifier.padding(start = 4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
        item { ReportStepIndicator(step) }
        content()
        item { Spacer(Modifier.height(4.dp)) }
    }
}

@Composable
private fun ReportStepIndicator(step: Int) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        (1..7).forEach { index ->
            val completed = index < step
            val current = index == step
            Text(
                text = if (completed) "✓" else index.toString(),
                modifier = Modifier
                    .size(22.dp)
                    .background(
                        if (completed || current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape
                    )
                    .padding(top = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                color = if (completed || current) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            if (index != 7) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = .45f))
                )
            }
        }
    }
}

@Composable
private fun CategorySelectionCard(
    category: ReportCategory,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = if (selected) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer) else CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
        modifier = modifier
            .heightIn(min = 132.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "${category.title}, ${if (selected) "selected" else "not selected"}" }
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Icon(
                categoryIcon(category),
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = .10f), MaterialTheme.shapes.small)
                    .padding(10.dp)
                    .size(22.dp)
            )
            Text(category.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(if (selected) "Selected" else categoryDescription(category), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun categoryDescription(category: ReportCategory): String = when (category) {
    ReportCategory.Roads -> "Potholes, cracks and damaged surfaces"
    ReportCategory.Waste -> "Overflowing bins and illegal dumping"
    ReportCategory.Streetlights -> "Broken or unsafe street lighting"
    ReportCategory.Drainage -> "Blocked drains and waterlogging"
    ReportCategory.Water -> "Leaks and water infrastructure"
    ReportCategory.Infrastructure -> "Damaged public facilities & property"
    ReportCategory.Traffic -> "Signals, signs and unsafe crossings"
    ReportCategory.FoodHygiene -> "Unhygienic food stalls, food waste & safety"
    ReportCategory.Other -> "Other civic problems"
}

private fun categoryIcon(category: ReportCategory): ImageVector = when (category) {
    ReportCategory.Roads -> Icons.Default.Construction
    ReportCategory.Waste -> Icons.Default.Delete
    ReportCategory.Streetlights -> Icons.Default.Lightbulb
    ReportCategory.Drainage -> Icons.Default.WaterDamage
    ReportCategory.Water -> Icons.Default.WaterDrop
    ReportCategory.Infrastructure -> Icons.Default.AccountBalance
    ReportCategory.Traffic -> Icons.Default.Traffic
    ReportCategory.FoodHygiene -> Icons.Default.Restaurant
    ReportCategory.Other -> Icons.Default.ReportProblem
}

@Composable
private fun SelectableDetailCard(label: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        colors = if (selected) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else CardDefaults.cardColors(),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun EvidenceCameraShell(onOpenCamera: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(MaterialTheme.shapes.large)
            .background(Color(0xFF111827))
            .clickable(onClick = onOpenCamera),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp)
                .border(1.dp, Color.White.copy(alpha = .42f), MaterialTheme.shapes.medium)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.PhotoCamera, "Camera ready", tint = Color.White.copy(alpha = .84f), modifier = Modifier.size(48.dp))
            Text("Camera ready", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = .84f), modifier = Modifier.padding(top = 5.dp))
            Text("Tap to capture photo", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = .60f), modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun EvidenceList(evidence: List<EvidenceItem>, onRemove: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${evidence.size}/${ReportIssueViewModel.MAX_EVIDENCE} photos attached", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(evidence, key = { it.id }) { item ->
                Card(modifier = Modifier.width(160.dp)) {
                    Column {
                        AsyncImage(model = Uri.parse(item.uriString), contentDescription = "Selected evidence photo", modifier = Modifier.fillMaxWidth().height(110.dp))
                        Text(item.source.label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 10.dp, top = 8.dp))
                        TextButton(onClick = { onRemove(item.id) }, modifier = Modifier.fillMaxWidth()) { Text("Remove") }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceInputButton(onRecognized: (String) -> Unit, onMessage: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val currentOnRecognized by rememberUpdatedState(onRecognized)
    val currentOnMessage by rememberUpdatedState(onMessage)
    val recognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) currentOnMessage("Microphone permission granted. Tap voice input again to start speaking.") else currentOnMessage("Microphone permission was denied. You can type your description instead.")
    }
    DisposableEffect(recognizer) {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: android.os.Bundle?) = currentOnMessage("Listening…")
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = currentOnMessage("Processing voice input…")
            override fun onError(error: Int) { currentOnMessage("Voice input unavailable. You can type your description.") }
            override fun onResults(results: android.os.Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isBlank()) currentOnMessage("No speech was recognized.") else currentOnRecognized(spoken)
            }
            override fun onPartialResults(partialResults: android.os.Bundle?) = Unit
            override fun onEvent(eventType: Int, params: android.os.Bundle?) = Unit
        })
        onDispose { recognizer?.destroy() }
    }
    OutlinedButton(
        onClick = {
            if (recognizer == null) {
                currentOnMessage("Voice input is not available on this device.")
            } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            } else {
                recognizer.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe the civic issue")
                })
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Add description by voice")
    }
}

@Composable
private fun LocationSummaryCard(location: ComplaintLocation?, state: LocationState, message: String?) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            if (location == null) {
                Text("No location attached yet", style = MaterialTheme.typography.titleMedium)
                Text("Use your device location or enter an address and coordinates manually.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            } else {
                Text(location.address, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(location.coordinates, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                Text(buildString {
                    append(location.source)
                    location.accuracyMeters?.let { append(" · accuracy ± ${it.toInt()} m") }
                }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            }
            message?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = if (state == LocationState.Unavailable || state == LocationState.PermissionDenied || state == LocationState.ManualInputError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 12.dp)) }
        }
    }
}

@Composable
private fun LoadingAnalysisCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(animation = tween(800, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "pulseScale"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFF60A5FA), MaterialTheme.colorScheme.primary, Color(0xFFDCEAFE)))),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size(32.dp)) }
            Text("Analyzing evidence…", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            Text("Checking image relevance, issue class and evidence quality.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
            AnalysisCheck("Visual inspection complete")
            AnalysisCheck("Object classification complete")
            AnalysisCheck("Issue relevance assessed")
            AnalysisCheck("Evidence quality checked")
        }
    }
}

@Composable
private fun AnalysisCheck(label: String) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun AiAnalysisCard(assessment: AiAssessment) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("AI-assisted verification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    com.civicwatch.app.ui.components.AiTransparencyBadge(com.civicwatch.app.model.AiTransparencyType.AiEstimated, modifier = Modifier.padding(top = 3.dp))
                }
                AiConfidenceBadge(assessment.evidenceConfidence)
            }
            AnalysisRow("Detected issue", assessment.detectedIssue)
            AnalysisRow("Evidence relevance", assessment.evidenceRelevance)
            AnalysisRow("Suggested category", assessment.suggestedCategory)
            AnalysisRow("Estimated severity", assessment.estimatedSeverity)
            AnalysisRow("Recommended department", assessment.suggestedDepartment)
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text("Evidence note", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(assessment.explanation, style = MaterialTheme.typography.bodyMedium)
            
            assessment.priorityBreakdown?.let { priority ->
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Civic Priority Score", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${priority.totalScore}/100", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
                Text(priority.explanation, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (assessment.isFoodSafety) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Restaurant, null, tint = Color(0xFFB45309), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            assessment.foodSafetyDisclaimer ?: "Visual AI assessment only. Does not claim microbiological or laboratory certainty.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF92400E)
                        )
                    }
                }
            }

            Text("Suggested description", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(assessment.improvedDescription, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AnalysisRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.45f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.55f))
    }
}

@Composable
private fun ReviewCard(label: String, value: String, onEdit: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onEdit) { Text("Edit") }
            }
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MessageCard(message: String, isError: Boolean = false) {
    Card(colors = CardDefaults.cardColors(containerColor = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
        Text(message, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
