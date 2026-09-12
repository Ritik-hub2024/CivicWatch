package com.civicwatch.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.civicwatch.app.data.CivicWatchAppGraph
import com.civicwatch.app.data.ai.AiAnalysisRequest
import com.civicwatch.app.data.complaints.ComplaintSubmissionResult
import com.civicwatch.app.data.location.FusedLocationRepository
import com.civicwatch.app.data.location.LocationResult
import com.civicwatch.app.model.AiAssessment
import com.civicwatch.app.model.ComplaintDraft
import com.civicwatch.app.model.ComplaintLocation
import com.civicwatch.app.model.ComplaintSeverity
import com.civicwatch.app.model.EvidenceItem
import com.civicwatch.app.model.EvidenceSource
import com.civicwatch.app.model.ReportCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

enum class LocationState { Idle, Loading, Available, PermissionDenied, Unavailable, ManualInputError }

sealed interface AiAnalysisState {
    data object Idle : AiAnalysisState
    data object Loading : AiAnalysisState
    data class Available(val assessment: AiAssessment) : AiAnalysisState
    data class Error(val message: String) : AiAnalysisState
}

sealed interface SubmissionState {
    data object Idle : SubmissionState
    data object Submitting : SubmissionState
    data class Success(val complaintId: String, val isDemo: Boolean) : SubmissionState
    data class Error(val message: String) : SubmissionState
}

data class ReportIssueUiState(
    val selectedCategory: ReportCategory? = null,
    val selectedSubcategory: String? = null,
    val title: String = "",
    val description: String = "",
    val severity: ComplaintSeverity = ComplaintSeverity.Medium,
    val evidence: List<EvidenceItem> = emptyList(),
    val pendingCameraUri: String? = null,
    val location: ComplaintLocation? = null,
    val locationState: LocationState = LocationState.Idle,
    val locationMessage: String? = null,
    val aiAnalysisState: AiAnalysisState = AiAnalysisState.Idle,
    val aiSuggestionsAccepted: Boolean? = null,
    val isAutoFilling: Boolean = false,
    val duplicateCluster: com.civicwatch.app.model.AiDuplicateCluster? = null,
    val voiceMessage: String? = null,
    val submissionState: SubmissionState = SubmissionState.Idle
) {
    val aiAssessment: AiAssessment?
        get() = (aiAnalysisState as? AiAnalysisState.Available)?.assessment
}

private val subcategories = mapOf(
    ReportCategory.Roads to listOf("Pothole", "Cracks", "Road Damage", "Broken Pavement"),
    ReportCategory.Waste to listOf("Garbage Overflow", "Illegal Dumping", "Litter"),
    ReportCategory.Streetlights to listOf("Light Not Working", "Damaged Pole", "Unsafe Lighting"),
    ReportCategory.Drainage to listOf("Blocked Drain", "Overflow", "Waterlogging"),
    ReportCategory.Water to listOf("Water Leak", "Pipeline Damage", "Contamination Concern"),
    ReportCategory.Infrastructure to listOf("Broken Public Facility", "Damaged Bench", "Damaged Bus Stop", "Damaged Public Property"),
    ReportCategory.Traffic to listOf("Signal Issue", "Broken Traffic Sign", "Unsafe Crossing"),
    ReportCategory.FoodHygiene to listOf(
        "Unhygienic Food Stall",
        "Spoiled/Unsafe Food",
        "Food Waste",
        "Illegal Food Dumping",
        "Contaminated Preparation Area",
        "Pest/Animal Issue Around Food",
        "Other Food Safety Concern"
    ),
    ReportCategory.Other to listOf("General Civic Concern", "Public Space Issue", "Something Else")
)

class ReportIssueViewModel(application: Application) : AndroidViewModel(application) {
    private val aiRepository = CivicWatchAppGraph.aiRepository
    private val complaintRepository = CivicWatchAppGraph.complaintRepository
    private val locationRepository = FusedLocationRepository(application)
    private val _uiState = MutableStateFlow(ReportIssueUiState())
    val uiState: StateFlow<ReportIssueUiState> = _uiState.asStateFlow()

    fun startNewReport() {
        _uiState.value = ReportIssueUiState()
    }

    fun selectCategory(category: ReportCategory) {
        val defaultSub = subcategories[category]?.firstOrNull().orEmpty()
        _uiState.value = _uiState.value.copy(
            selectedCategory = category,
            selectedSubcategory = defaultSub.ifBlank { null },
            title = if (_uiState.value.title.isBlank()) defaultSub else _uiState.value.title,
            aiAnalysisState = AiAnalysisState.Idle,
            aiSuggestionsAccepted = null
        )
    }

    fun selectSubcategory(subcategory: String) {
        _uiState.value = _uiState.value.copy(
            selectedSubcategory = subcategory,
            title = if (_uiState.value.title.isBlank() || _uiState.value.title == _uiState.value.selectedSubcategory) subcategory else _uiState.value.title,
            aiAnalysisState = AiAnalysisState.Idle,
            aiSuggestionsAccepted = null
        )
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun updateSeverity(severity: ComplaintSeverity) {
        _uiState.value = _uiState.value.copy(severity = severity)
    }

    fun addGalleryEvidence(uriStrings: List<String>) {
        val availableSlots = MAX_EVIDENCE - _uiState.value.evidence.size
        if (availableSlots <= 0) return
        val newItems = uriStrings.distinct().take(availableSlots).map { uri ->
            EvidenceItem(id = UUID.randomUUID().toString(), uriString = uri, source = EvidenceSource.Gallery)
        }
        _uiState.value = _uiState.value.copy(evidence = _uiState.value.evidence + newItems)
    }

    fun setPendingCameraEvidence(uriString: String) {
        _uiState.value = _uiState.value.copy(pendingCameraUri = uriString)
    }

    fun confirmPendingCameraEvidence() {
        val pendingUri = _uiState.value.pendingCameraUri ?: return
        if (_uiState.value.evidence.size >= MAX_EVIDENCE) {
            _uiState.value = _uiState.value.copy(pendingCameraUri = null)
            return
        }
        val item = EvidenceItem(UUID.randomUUID().toString(), pendingUri, EvidenceSource.Camera)
        _uiState.value = _uiState.value.copy(evidence = _uiState.value.evidence + item, pendingCameraUri = null)
    }

    fun discardPendingCameraEvidence() {
        _uiState.value = _uiState.value.copy(pendingCameraUri = null)
    }

    fun removeEvidence(id: String) {
        _uiState.value = _uiState.value.copy(evidence = _uiState.value.evidence.filterNot { it.id == id })
    }

    fun clearEvidence() {
        _uiState.value = _uiState.value.copy(evidence = emptyList())
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(
            description = description.take(MAX_DESCRIPTION_LENGTH),
            aiAnalysisState = AiAnalysisState.Idle,
            aiSuggestionsAccepted = null
        )
    }

    fun locationPermissionDenied() {
        _uiState.value = _uiState.value.copy(
            locationState = LocationState.PermissionDenied,
            locationMessage = "Location permission was not granted. You can enter the location manually."
        )
    }

    fun fetchCurrentLocation() {
        if (_uiState.value.locationState == LocationState.Loading) return
        _uiState.value = _uiState.value.copy(locationState = LocationState.Loading, locationMessage = null)
        viewModelScope.launch {
            when (val result = locationRepository.getCurrentLocation()) {
                is LocationResult.Success -> _uiState.value = _uiState.value.copy(
                    location = result.location,
                    locationState = LocationState.Available,
                    locationMessage = "Location attached from device GPS."
                )
                is LocationResult.Failure -> _uiState.value = _uiState.value.copy(
                    locationState = LocationState.Unavailable,
                    locationMessage = result.userMessage
                )
            }
        }
    }

    fun saveManualLocation(address: String, latitudeText: String, longitudeText: String) {
        val latitude = latitudeText.toDoubleOrNull()
        val longitude = longitudeText.toDoubleOrNull()
        if (address.isBlank() || latitude == null || longitude == null || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) {
            _uiState.value = _uiState.value.copy(
                locationState = LocationState.ManualInputError,
                locationMessage = "Enter a valid street address and coordinates."
            )
            return
        }
        _uiState.value = _uiState.value.copy(
            location = ComplaintLocation(latitude, longitude, address.trim(), source = "Manually entered"),
            locationState = LocationState.Available,
            locationMessage = "Manual location attached to report."
        )
    }

    fun requestAiAnalysis() {
        if (_uiState.value.aiAnalysisState is AiAnalysisState.Loading) return
        val snapshot = _uiState.value
        _uiState.value = snapshot.copy(aiAnalysisState = AiAnalysisState.Loading, aiSuggestionsAccepted = null)
        viewModelScope.launch {
            val result = aiRepository.analyze(
                AiAnalysisRequest(
                    category = snapshot.selectedCategory,
                    subcategory = snapshot.selectedSubcategory,
                    description = "${snapshot.title}: ${snapshot.description}",
                    evidenceUris = snapshot.evidence.map { it.uriString }
                )
            )
            _uiState.value = result.fold(
                onSuccess = { assessment -> _uiState.value.copy(aiAnalysisState = AiAnalysisState.Available(assessment)) },
                onFailure = { _uiState.value.copy(aiAnalysisState = AiAnalysisState.Error("AI verification temporarily unavailable. You can review your report manually.")) }
            )
        }
    }

    fun setAiSuggestionsAccepted(accepted: Boolean) {
        _uiState.value = _uiState.value.copy(aiSuggestionsAccepted = accepted)
    }

    fun submit(citizenEmail: String?) {
        val snapshot = _uiState.value
        if (snapshot.submissionState is SubmissionState.Submitting) return
        val category = snapshot.selectedCategory
        val subcategory = snapshot.selectedSubcategory ?: category?.title.orEmpty()
        val title = snapshot.title.ifBlank { subcategory }
        if (category == null || subcategory.isBlank()) {
            _uiState.value = snapshot.copy(submissionState = SubmissionState.Error("Please choose a category and issue detail."))
            return
        }
        if (snapshot.description.isBlank()) {
            _uiState.value = snapshot.copy(submissionState = SubmissionState.Error("Please provide an issue description before submitting."))
            return
        }
        _uiState.value = snapshot.copy(submissionState = SubmissionState.Submitting)
        viewModelScope.launch {
            when (val result = complaintRepository.submit(
                ComplaintDraft(
                    title = title,
                    category = category,
                    subcategory = subcategory,
                    description = snapshot.description,
                    severity = snapshot.severity,
                    evidence = snapshot.evidence,
                    location = snapshot.location,
                    aiAssessment = snapshot.aiAssessment,
                    citizenEmail = citizenEmail
                )
            )) {
                is ComplaintSubmissionResult.Success -> _uiState.value = _uiState.value.copy(
                    submissionState = SubmissionState.Success(result.complaint.id, result.complaint.isDemo)
                )
                is ComplaintSubmissionResult.Failure -> _uiState.value = _uiState.value.copy(
                    submissionState = SubmissionState.Error(result.message)
                )
            }
        }
    }

    fun autoFillFromEvidence() {
        val snapshot = _uiState.value
        val uris = snapshot.evidence.map { it.uriString }
        if (uris.isEmpty() && snapshot.description.isBlank()) return
        _uiState.value = snapshot.copy(isAutoFilling = true)
        viewModelScope.launch {
            val result = aiRepository.autoFill(uris, snapshot.description.ifBlank { snapshot.title })
            result.fold(
                onSuccess = { fill ->
                    _uiState.value = _uiState.value.copy(
                        isAutoFilling = false,
                        title = fill.title,
                        selectedCategory = fill.category,
                        selectedSubcategory = fill.subcategory,
                        severity = fill.severity,
                        description = fill.description
                    )
                    checkDuplicates()
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isAutoFilling = false)
                }
            )
        }
    }

    fun applyVoiceTranscript(spokenText: String) {
        if (spokenText.isBlank()) return
        viewModelScope.launch {
            val result = aiRepository.processVoice(spokenText)
            result.onSuccess { parsed ->
                _uiState.value = _uiState.value.copy(
                    title = parsed.structuredTitle,
                    selectedCategory = parsed.suggestedCategory,
                    selectedSubcategory = parsed.suggestedSubcategory,
                    severity = parsed.suggestedSeverity,
                    description = parsed.polishedDescription,
                    voiceMessage = "Voice transcribed and structured for municipal review."
                )
                checkDuplicates()
            }
        }
    }

    fun clearVoiceMessage() {
        _uiState.value = _uiState.value.copy(voiceMessage = null)
    }

    fun checkDuplicates() {
        val snapshot = _uiState.value
        val existing = complaintRepository.complaints.value
        val cluster = aiRepository.checkDuplicates(
            location = snapshot.location,
            category = snapshot.selectedCategory,
            title = snapshot.title,
            existing = existing
        )
        _uiState.value = _uiState.value.copy(duplicateCluster = cluster)
    }

    fun subcategoriesFor(category: ReportCategory?): List<String> = subcategories[category].orEmpty()

    companion object {
        const val MAX_DESCRIPTION_LENGTH = 500
        const val MAX_EVIDENCE = 5
    }
}
