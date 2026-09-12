package com.civicwatch.app.model

enum class ReportCategory(val title: String, val iconKey: String) {
    Roads("Road & Potholes", "road"),
    Waste("Garbage & Waste", "delete"),
    Streetlights("Streetlights", "lightbulb"),
    Drainage("Drainage", "water_damage"),
    Water("Water Supply", "water_drop"),
    Infrastructure("Public Infrastructure", "account_balance"),
    Traffic("Traffic & Signals", "traffic"),
    FoodHygiene("Food & Hygiene", "restaurant"),
    Other("Other", "report_problem")
}

enum class EvidenceSource(val label: String) {
    Camera("Camera"),
    Gallery("Photo picker"),
    Authority("Authority Upload")
}

data class EvidenceItem(
    val id: String,
    val uriString: String,
    val source: EvidenceSource = EvidenceSource.Camera,
    val title: String? = null,
    val description: String? = null,
    val isResolution: Boolean = false
) {
    val url: String get() = uriString
}

data class ComplaintLocation(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val accuracyMeters: Float? = null,
    val source: String
) {
    val coordinates: String
        get() = "%.5f, %.5f".format(latitude, longitude)
}

enum class ComplaintStatus(val label: String) {
    Submitted("Reported"),
    UnderReview("Under Review"),
    Assigned("Assigned"),
    InProgress("In Progress"),
    ResolutionSubmitted("Resolution Submitted"),
    CitizenVerification("Citizen Verification"),
    Resolved("Resolved"),
    Verified("Citizen Verified"),
    Reopened("Reopened")
}

enum class ComplaintSeverity(val label: String, val description: String) {
    Low("Low", "Minor cosmetic or low-impact concern"),
    Medium("Medium", "Noticeable inconvenience or routine repair needed"),
    High("High", "May create immediate safety risk or significantly affect public movement"),
    Critical("Critical", "Severe immediate hazard requiring urgent municipal intervention")
}

enum class ComplaintPriority(val label: String) {
    Low("Low"),
    Medium("Medium"),
    High("High"),
    Critical("Critical")
}

enum class TimelineStage(val label: String) {
    Submitted("Reported"),
    UnderReview("Under Review"),
    AiAnalyzed("AI Verified"),
    Assigned("Assigned"),
    InProgress("In Progress"),
    ResolutionSubmitted("Resolution Submitted"),
    CitizenVerification("Citizen Verification"),
    Resolved("Resolved"),
    Reopened("Reopened")
}

data class TimelineEvent(
    val stage: TimelineStage,
    val message: String,
    val timestamp: String
)

enum class AiTransparencyType(val label: String, val description: String) {
    AiDetected("AI DETECTED", "Directly extracted from visual features in evidence"),
    AiEstimated("AI ESTIMATED", "Statistically calculated probability or severity score"),
    AiRecommended("AI RECOMMENDED", "Machine suggestion subject to citizen or officer confirmation"),
    CitizenConfirmed("CITIZEN CONFIRMED", "Verified directly by on-site resident"),
    AuthorityConfirmed("AUTHORITY CONFIRMED", "Officially validated by municipal department")
}

enum class AiValidationStatus(val label: String) {
    ValidCivicDefect("Valid Civic Issue"),
    CategoryMismatch("Category Mismatch"),
    NoCivicIssueDetected("No Civic Issue Detected"),
    LowQualityEvidence("Unclear Evidence")
}

data class AiPriorityBreakdown(
    val totalScore: Int = 50,
    val severityScore: Int = 20,
    val hazardScore: Int = 15,
    val recurrenceScore: Int = 10,
    val locationContextScore: Int = 5,
    val explanation: String = ""
)

data class AiAssessment(
    val detectedIssue: String,
    val suggestedCategory: String,
    val estimatedSeverity: String,
    val suggestedDepartment: String,
    val evidenceConfidence: String,
    val evidenceRelevance: String,
    val explanation: String,
    val improvedDescription: String,
    val validationStatus: AiValidationStatus = AiValidationStatus.ValidCivicDefect,
    val recommendedAction: String = "Proceed with municipal review.",
    val priorityBreakdown: AiPriorityBreakdown? = null,
    val isFoodSafety: Boolean = false,
    val foodSafetyDisclaimer: String? = null,
    val isDemo: Boolean = true
)

data class AiResolutionVerification(
    val repairDetected: Boolean = true,
    val locationMatch: Boolean = true,
    val resolutionConfidence: String = "92%",
    val explanation: String = "Visual inspection indicates defect has been remediated.",
    val recommendedAction: String = "Confirm resolution if satisfactory."
)

data class AiReopenAssessment(
    val recommendedReopen: Boolean = true,
    val urgency: ComplaintSeverity = ComplaintSeverity.High,
    val explanation: String = "Dispute evidence indicates issue remains active.",
    val supervisorNotice: String = "Ticket flagged for supervisor spot inspection."
)

data class AiDuplicateCluster(
    val isDuplicateSuspected: Boolean = false,
    val matchedComplaintId: String? = null,
    val distanceMeters: Double? = null,
    val clusterSize: Int = 1,
    val similarityReason: String? = null
)

data class CivicHotspot(
    val id: String,
    val zoneName: String,
    val latitude: Double,
    val longitude: Double,
    val complaintCount: Int,
    val dominantCategory: String,
    val predictiveMaintenanceAdvice: String
)

data class ComplaintAutoFillResult(
    val title: String,
    val category: ReportCategory,
    val subcategory: String,
    val severity: ComplaintSeverity,
    val suggestedDepartment: String,
    val description: String,
    val suggestedAction: String
)

data class VoiceCivicInterpretation(
    val rawSpokenText: String,
    val structuredTitle: String,
    val suggestedCategory: ReportCategory,
    val suggestedSubcategory: String,
    val suggestedSeverity: ComplaintSeverity,
    val polishedDescription: String
)

data class CivicCopilotMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val relatedComplaintId: String? = null,
    val suggestedCategory: ReportCategory? = null,
    val timestamp: String = "Just now"
)

data class AuthorityProgress(
    val department: String,
    val status: String,
    val update: String,
    val timestamp: String,
    val isDemo: Boolean = true
)

data class ResolutionInfo(
    val resolvedDate: String,
    val authorityMessage: String,
    val summary: String,
    val beforeEvidenceLabel: String = "Citizen Report Evidence",
    val afterEvidenceLabel: String = "Authority Resolution Evidence",
    val beforeImageUrl: String? = null,
    val afterImageUrl: String? = null,
    val actionSummary: String? = null,
    val isDemo: Boolean = false
)

data class CivicMemory(
    val relatedReportCount: Int,
    val summary: String,
    val isDemo: Boolean = true
)

data class Complaint(
    val id: String,
    val isDemo: Boolean,
    val title: String,
    val category: String,
    val subcategory: String,
    val description: String,
    val severity: ComplaintSeverity = ComplaintSeverity.Medium,
    val evidence: List<EvidenceItem>,
    val location: ComplaintLocation?,
    val aiAssessment: AiAssessment?,
    val status: ComplaintStatus,
    val priority: ComplaintPriority = when (severity) {
        ComplaintSeverity.Low -> ComplaintPriority.Low
        ComplaintSeverity.Medium -> ComplaintPriority.Medium
        ComplaintSeverity.High -> ComplaintPriority.High
        ComplaintSeverity.Critical -> ComplaintPriority.Critical
    },
    val createdAt: String,
    val lastUpdated: String,
    val authorityProgress: AuthorityProgress,
    val timeline: List<TimelineEvent>,
    val resolution: ResolutionInfo? = null,
    val resolutionEvidence: List<EvidenceItem> = emptyList(),
    val civicMemory: CivicMemory? = null,
    val reopenReason: String? = null
)

data class ComplaintDraft(
    val title: String = "",
    val category: ReportCategory,
    val subcategory: String,
    val description: String,
    val severity: ComplaintSeverity = ComplaintSeverity.Medium,
    val evidence: List<EvidenceItem>,
    val location: ComplaintLocation?,
    val aiAssessment: AiAssessment?,
    val citizenEmail: String?
)

data class AuthenticatedCitizen(
    val email: String,
    val displayName: String
)
