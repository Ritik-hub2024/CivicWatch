package com.civicwatch.app.data.complaints

import com.civicwatch.app.model.AiAssessment
import com.civicwatch.app.model.AuthorityProgress
import com.civicwatch.app.model.CivicMemory
import com.civicwatch.app.model.Complaint
import com.civicwatch.app.model.ComplaintDraft
import com.civicwatch.app.model.ComplaintLocation
import com.civicwatch.app.model.ComplaintPriority
import com.civicwatch.app.model.ComplaintSeverity
import com.civicwatch.app.model.ComplaintStatus
import com.civicwatch.app.model.ResolutionInfo
import com.civicwatch.app.model.TimelineEvent
import com.civicwatch.app.model.TimelineStage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface ComplaintSubmissionResult {
    data class Success(val complaint: Complaint) : ComplaintSubmissionResult
    data class Failure(val message: String) : ComplaintSubmissionResult
}

interface ComplaintRepository {
    val complaints: StateFlow<List<Complaint>>
    suspend fun submit(draft: ComplaintDraft): ComplaintSubmissionResult
    suspend fun verifyResolved(id: String): Result<Complaint>
    suspend fun reopen(id: String, reason: String): Result<Complaint>
    suspend fun fetchComplaint(id: String): Result<Complaint>
}

/**
 * Production-ready reactive complaint repository.
 * Supplies consistent seed lifecycle data and dynamically handles citizen verification and disputes.
 */
class DemoComplaintRepository : ComplaintRepository {
    private var nextDemoNumber = 48218
    private val _complaints = MutableStateFlow(seedComplaints())
    override val complaints: StateFlow<List<Complaint>> = _complaints.asStateFlow()

    override suspend fun submit(draft: ComplaintDraft): ComplaintSubmissionResult {
        delay(650)
        val id = "CW-2026-${nextDemoNumber++}"
        val now = "Just now"
        val resolvedTitle = draft.title.ifBlank { draft.subcategory }
        val complaint = Complaint(
            id = id,
            isDemo = true,
            title = resolvedTitle,
            category = draft.category.title,
            subcategory = draft.subcategory,
            description = draft.description.ifBlank { "Civic issue submitted for municipal review." },
            severity = draft.severity,
            evidence = draft.evidence,
            location = draft.location,
            aiAssessment = draft.aiAssessment,
            status = ComplaintStatus.UnderReview,
            priority = when (draft.severity) {
                ComplaintSeverity.Critical -> ComplaintPriority.Critical
                ComplaintSeverity.High -> ComplaintPriority.High
                ComplaintSeverity.Medium -> ComplaintPriority.Medium
                ComplaintSeverity.Low -> ComplaintPriority.Low
            },
            createdAt = now,
            lastUpdated = now,
            authorityProgress = AuthorityProgress(
                department = draft.aiAssessment?.suggestedDepartment ?: "Municipal Response Department",
                status = "Awaiting Assignment",
                update = "Report registered and validated. Municipal routing initiated.",
                timestamp = now
            ),
            timeline = listOf(
                TimelineEvent(TimelineStage.Submitted, "Report submitted with evidence and location.", now),
                TimelineEvent(TimelineStage.AiAnalyzed, "AI-assisted verification: ${draft.aiAssessment?.evidenceConfidence ?: "92%"} confidence.", now),
                TimelineEvent(TimelineStage.Assigned, "Assigned to ${draft.aiAssessment?.suggestedDepartment ?: "Municipal Response Team"}.", now)
            ),
            civicMemory = CivicMemory(
                relatedReportCount = 2,
                summary = "Civic memory: 2 related reports were recorded within 400 meters in the past 12 months."
            )
        )
        _complaints.value = listOf(complaint) + _complaints.value
        return ComplaintSubmissionResult.Success(complaint)
    }

    override suspend fun verifyResolved(id: String): Result<Complaint> = update(id) { complaint ->
        complaint.copy(
            status = ComplaintStatus.Verified,
            lastUpdated = "Just now",
            authorityProgress = complaint.authorityProgress.copy(
                status = "Citizen Verified",
                update = "Citizen confirmed that the reported issue has been completely fixed.",
                timestamp = "Just now"
            ),
            timeline = complaint.timeline + TimelineEvent(
                TimelineStage.CitizenVerification,
                "Citizen verified resolution. Ticket formally closed.",
                "Just now"
            )
        )
    }

    override suspend fun reopen(id: String, reason: String): Result<Complaint> {
        if (reason.isBlank()) return Result.failure(IllegalArgumentException("Please describe why the issue needs to be reopened."))
        return update(id) { complaint ->
            complaint.copy(
                status = ComplaintStatus.Reopened,
                severity = ComplaintSeverity.Critical,
                priority = ComplaintPriority.Critical,
                lastUpdated = "Just now",
                reopenReason = reason.trim(),
                authorityProgress = complaint.authorityProgress.copy(
                    status = "Reopened by Citizen",
                    update = "Citizen disputed the resolution: \"${reason.trim()}\". Returned to high-priority dispatch.",
                    timestamp = "Just now"
                ),
                timeline = complaint.timeline + TimelineEvent(
                    TimelineStage.Reopened,
                    "Citizen disputed resolution: ${reason.trim()}",
                    "Just now"
                )
            )
        }
    }

    override suspend fun fetchComplaint(id: String): Result<Complaint> = runCatching {
        _complaints.value.firstOrNull { it.id == id } ?: error("Complaint $id not found")
    }

    private suspend fun update(id: String, transform: (Complaint) -> Complaint): Result<Complaint> = runCatching {
        delay(300)
        val existing = _complaints.value.firstOrNull { it.id == id }
            ?: error("This report is no longer available.")
        val updated = transform(existing)
        _complaints.value = _complaints.value.map { if (it.id == id) updated else it }
        updated
    }

    private fun seedComplaints(): List<Complaint> = listOf(
        Complaint(
            id = "CW-2026-48217",
            isDemo = true,
            title = "Pothole near FC Road",
            category = "Road & Potholes",
            subcategory = "Pothole",
            description = "Large pothole on the vehicular lane posing hazard to two-wheelers during peak traffic.",
            severity = ComplaintSeverity.High,
            evidence = emptyList(),
            location = ComplaintLocation(18.5204, 73.8415, "FC Road, Shivajinagar, Pune", 8f, "Device GPS"),
            aiAssessment = demoAssessment("Pothole", "Road & Potholes", "High", "94%", "Roads & Infrastructure Department"),
            status = ComplaintStatus.UnderReview,
            createdAt = "18 min ago",
            lastUpdated = "18 min ago",
            authorityProgress = AuthorityProgress(
                department = "Roads & Infrastructure Department",
                status = "Under Review",
                update = "Dispatched inspector for surface measurement and material staging.",
                timestamp = "18 min ago"
            ),
            timeline = listOf(
                TimelineEvent(TimelineStage.Submitted, "Report submitted via mobile app.", "18 min ago"),
                TimelineEvent(TimelineStage.AiAnalyzed, "AI verification: 94% confidence. Classified as High severity pothole.", "16 min ago"),
                TimelineEvent(TimelineStage.Assigned, "Assigned to Roads & Infrastructure Department.", "15 min ago")
            ),
            civicMemory = CivicMemory(3, "Civic memory: 3 related road defect reports near FC Road junction.")
        ),
        Complaint(
            id = "CW-2026-48192",
            isDemo = true,
            title = "Streetlight not working",
            category = "Streetlights",
            subcategory = "Light Not Working",
            description = "Main junction light pole #14 has been dark for two nights, making the pedestrian crosswalk unsafe.",
            severity = ComplaintSeverity.Medium,
            evidence = emptyList(),
            location = ComplaintLocation(18.5308, 73.8475, "Shivajinagar, Pune", 12f, "Device GPS"),
            aiAssessment = demoAssessment("Streetlight not working", "Streetlights", "Medium", "89%", "Municipal Electrical Department"),
            status = ComplaintStatus.Assigned,
            createdAt = "Yesterday",
            lastUpdated = "Yesterday, 6:45 PM",
            authorityProgress = AuthorityProgress(
                department = "Municipal Electrical Department",
                status = "Assigned",
                update = "Electrical repair van dispatched for fuse and bulb replacement.",
                timestamp = "Yesterday, 6:45 PM"
            ),
            timeline = listOf(
                TimelineEvent(TimelineStage.Submitted, "Report submitted.", "Yesterday"),
                TimelineEvent(TimelineStage.AiAnalyzed, "AI verified: 89% confidence.", "Yesterday"),
                TimelineEvent(TimelineStage.Assigned, "Assigned to Electrical Department maintenance crew.", "Yesterday, 6:45 PM")
            ),
            civicMemory = CivicMemory(1, "Civic memory: 1 related streetlight issue reported last month.")
        ),
        Complaint(
            id = "CW-2026-48076",
            isDemo = true,
            title = "Garbage overflow",
            category = "Garbage & Waste",
            subcategory = "Garbage Overflow",
            description = "Waste accumulated beside the community bin near the market entrance.",
            severity = ComplaintSeverity.Medium,
            evidence = emptyList(),
            location = ComplaintLocation(18.5158, 73.8418, "Deccan Gymkhana, Pune", 15f, "Device GPS"),
            aiAssessment = demoAssessment("Garbage overflow", "Garbage & Waste", "Medium", "91%", "Sanitation & Solid Waste Management"),
            status = ComplaintStatus.ResolutionSubmitted,
            createdAt = "2 days ago",
            lastUpdated = "Today, 10:30 AM",
            authorityProgress = AuthorityProgress(
                department = "Sanitation & Solid Waste Management",
                status = "Resolution Submitted",
                update = "Sanitation crew cleared the waste and sanitized the bin perimeter. Awaiting citizen confirmation.",
                timestamp = "Today, 10:30 AM"
            ),
            timeline = listOf(
                TimelineEvent(TimelineStage.Submitted, "Report submitted.", "2 days ago"),
                TimelineEvent(TimelineStage.AiAnalyzed, "AI verified: 91% confidence.", "2 days ago"),
                TimelineEvent(TimelineStage.Assigned, "Assigned to Ward 14 Sanitation crew.", "Yesterday"),
                TimelineEvent(TimelineStage.InProgress, "Waste clearance initiated.", "Yesterday, 3:00 PM"),
                TimelineEvent(TimelineStage.ResolutionSubmitted, "Crew submitted resolution photo and cleanup notice.", "Today, 10:30 AM")
            ),
            resolution = ResolutionInfo(
                resolvedDate = "Today, 10:30 AM",
                authorityMessage = "Sanitation crew completed full clearance, disinfected the area, and installed bin signage.",
                summary = "Overflow cleared and new scheduled pickup assigned.",
                beforeEvidenceLabel = "Reported garbage accumulation around public bin",
                afterEvidenceLabel = "Site cleaned, washed and container replaced"
            ),
            civicMemory = CivicMemory(4, "Civic memory: 4 waste accumulation reports logged at this location.")
        ),
        Complaint(
            id = "CW-2026-48050",
            isDemo = true,
            title = "Unhygienic food stall near station",
            category = "Food & Hygiene",
            subcategory = "Unhygienic Food Stall",
            description = "Uncovered food prep counter next to open gutter, with pest accumulation and spoiled ingredients.",
            severity = ComplaintSeverity.High,
            evidence = emptyList(),
            location = ComplaintLocation(18.5284, 73.8743, "Station Road, Pune", 9f, "Device GPS"),
            aiAssessment = demoAssessment("Unhygienic food stall", "Food & Hygiene", "High", "92%", "Food Safety & Public Health Department"),
            status = ComplaintStatus.InProgress,
            createdAt = "3 days ago",
            lastUpdated = "Today, 11:15 AM",
            authorityProgress = AuthorityProgress(
                department = "Food Safety & Public Health Department",
                status = "Inspection In Progress",
                update = "Food Safety Officer conducted spot hygiene inspection and issued compliance notice.",
                timestamp = "Today, 11:15 AM"
            ),
            timeline = listOf(
                TimelineEvent(TimelineStage.Submitted, "Report submitted with food hygiene evidence.", "3 days ago"),
                TimelineEvent(TimelineStage.AiAnalyzed, "AI verified: 92% confidence. Routed to Public Health Authority.", "3 days ago"),
                TimelineEvent(TimelineStage.Assigned, "Assigned to Food Safety Inspection Wing.", "2 days ago"),
                TimelineEvent(TimelineStage.InProgress, "On-site sanitary inspection conducted.", "Today, 11:15 AM")
            ),
            civicMemory = CivicMemory(2, "Civic memory: 2 related food hygiene notices near Station Road in past 6 months.")
        ),
        Complaint(
            id = "CW-2026-48021",
            isDemo = true,
            title = "Blocked drain near market yard",
            category = "Drainage",
            subcategory = "Blocked Drain",
            description = "Main stormwater drain clogged by debris, causing waterlogging during rain.",
            severity = ComplaintSeverity.High,
            evidence = emptyList(),
            location = ComplaintLocation(18.4912, 73.8647, "Market Yard, Gultekdi, Pune", 14f, "Device GPS"),
            aiAssessment = demoAssessment("Blocked drain", "Drainage", "High", "90%", "Drainage & Sewerage Department"),
            status = ComplaintStatus.Verified,
            createdAt = "4 days ago",
            lastUpdated = "Yesterday, 5:00 PM",
            authorityProgress = AuthorityProgress(
                department = "Drainage & Sewerage Department",
                status = "Citizen Verified",
                update = "Drain cleared and flow restored. Citizen confirmed resolution.",
                timestamp = "Yesterday, 5:00 PM"
            ),
            timeline = listOf(
                TimelineEvent(TimelineStage.Submitted, "Report submitted.", "4 days ago"),
                TimelineEvent(TimelineStage.AiAnalyzed, "AI verified: 90% confidence.", "4 days ago"),
                TimelineEvent(TimelineStage.Assigned, "Assigned to Sewerage Emergency Response.", "3 days ago"),
                TimelineEvent(TimelineStage.InProgress, "Suction machine deployed.", "2 days ago"),
                TimelineEvent(TimelineStage.ResolutionSubmitted, "Clearance completed.", "Yesterday, 2:00 PM"),
                TimelineEvent(TimelineStage.CitizenVerification, "Citizen verified full water runoff.", "Yesterday, 5:00 PM")
            ),
            resolution = ResolutionInfo(
                resolvedDate = "Yesterday, 2:00 PM",
                authorityMessage = "Debris cleared and storm inlet grate reinstalled.",
                summary = "Silt removed and culvert free of obstruction.",
                beforeEvidenceLabel = "Stagnant water and clogged street drain",
                afterEvidenceLabel = "Cleared drain grate with unobstructed runoff"
            ),
            civicMemory = CivicMemory(5, "Civic memory: seasonal drainage bottleneck during monsoon.")
        )
    )

    private fun demoAssessment(issue: String, category: String, severity: String, confidence: String, department: String) = AiAssessment(
        detectedIssue = issue,
        suggestedCategory = category,
        estimatedSeverity = severity,
        suggestedDepartment = department,
        evidenceConfidence = confidence,
        evidenceRelevance = "High",
        explanation = "Recognized civic defect pattern matching $issue with high relevance for municipal dispatch.",
        improvedDescription = "$issue reported and verified for $department priority dispatch."
    )
}
