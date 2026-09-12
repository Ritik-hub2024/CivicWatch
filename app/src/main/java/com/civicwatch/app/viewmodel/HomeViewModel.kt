package com.civicwatch.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.civicwatch.app.data.CivicWatchAppGraph
import com.civicwatch.app.model.Complaint
import com.civicwatch.app.model.ComplaintStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class HomeReportPreview(
    val id: String,
    val title: String,
    val category: String,
    val status: String,
    val relativeDate: String,
    val location: String,
    val aiConfidence: String = "92%"
)

data class NearbyIssuePreview(
    val title: String,
    val detail: String,
    val distance: String,
    val category: String,
    val status: String
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val isUnread: Boolean = true
)

data class HomeUiState(
    val activeCount: Int = 0,
    val inProgressCount: Int = 0,
    val resolvedCount: Int = 0,
    val pendingVerificationCount: Int = 0,
    val pulseScore: Int = 87,
    val totalReportedCount: Int = 1284,
    val totalResolvedCount: Int = 936,
    val resolutionRate: String = "73%",
    val unreadNotificationsCount: Int = 3,
    val notifications: List<NotificationItem> = listOf(
        NotificationItem("1", "Report verified", "Your pothole report has passed AI-assisted verification.", "2 min ago"),
        NotificationItem("2", "Department assigned", "Roads & Infrastructure Department is reviewing CW-2026-48217.", "18 min ago"),
        NotificationItem("3", "Civic tip", "Clear photos with good lighting improve evidence accuracy and routing speed.", "1 hour ago")
    ),
    val recentReports: List<HomeReportPreview> = emptyList(),
    val nearbyIssues: List<NearbyIssuePreview> = listOf(
        NearbyIssuePreview("Pothole", "Under municipal review", "120 m away", "Road & Potholes", "Under Review"),
        NearbyIssuePreview("Streetlight", "Assigned to electrical team", "240 m away", "Streetlights", "Assigned"),
        NearbyIssuePreview("Garbage overflow", "Sanitation crew assigned", "380 m away", "Garbage & Waste", "Assigned"),
        NearbyIssuePreview("Unhygienic Food Stall", "Inspection in progress", "450 m away", "Food & Hygiene", "In Progress")
    )
)

class HomeViewModel : ViewModel() {
    private val repository = CivicWatchAppGraph.complaintRepository
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.complaints.collectLatest { complaints ->
                val active = complaints.count { it.status !in setOf(ComplaintStatus.Resolved, ComplaintStatus.Verified) }
                val inProgress = complaints.count { it.status == ComplaintStatus.InProgress || it.status == ComplaintStatus.Assigned }
                val resolved = complaints.count { it.status in setOf(ComplaintStatus.Resolved, ComplaintStatus.Verified) }
                val pendingVerification = complaints.count { it.status == ComplaintStatus.ResolutionSubmitted || it.status == ComplaintStatus.CitizenVerification }

                val previews = complaints.take(5).map { c ->
                    HomeReportPreview(
                        id = c.id,
                        title = c.title,
                        category = c.category,
                        status = c.status.label,
                        relativeDate = c.lastUpdated,
                        location = c.location?.address ?: "Location pending",
                        aiConfidence = c.aiAssessment?.evidenceConfidence ?: "91%"
                    )
                }

                _uiState.value = _uiState.value.copy(
                    activeCount = active,
                    inProgressCount = inProgress,
                    resolvedCount = resolved,
                    pendingVerificationCount = pendingVerification,
                    recentReports = previews
                )
            }
        }
    }

    fun markNotificationsRead() {
        _uiState.value = _uiState.value.copy(
            unreadNotificationsCount = 0,
            notifications = _uiState.value.notifications.map { it.copy(isUnread = false) }
        )
    }
}
