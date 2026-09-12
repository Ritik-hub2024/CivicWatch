package com.civicwatch.app.data.ai

import com.civicwatch.app.model.AiAssessment
import com.civicwatch.app.model.AiDuplicateCluster
import com.civicwatch.app.model.AiReopenAssessment
import com.civicwatch.app.model.AiResolutionVerification
import com.civicwatch.app.model.CivicCopilotMessage
import com.civicwatch.app.model.CivicHotspot
import com.civicwatch.app.model.Complaint
import com.civicwatch.app.model.ComplaintAutoFillResult
import com.civicwatch.app.model.ComplaintLocation
import com.civicwatch.app.model.EvidenceItem
import com.civicwatch.app.model.ReportCategory
import com.civicwatch.app.model.VoiceCivicInterpretation

/**
 * Unified CivicWatch AI Intelligence Engine interface.
 * Defines contracts across the complete complaint lifecycle.
 */
interface CivicAiEngine {
    suspend fun analyzeEvidence(
        request: AiAnalysisRequest,
        selectedCategory: ReportCategory?
    ): Result<AiAssessment>

    suspend fun autoFillComplaint(
        evidenceUris: List<String>,
        rawCitizenInput: String?
    ): Result<ComplaintAutoFillResult>

    suspend fun processVoiceInput(
        spokenText: String
    ): Result<VoiceCivicInterpretation>

    fun detectDuplicates(
        location: ComplaintLocation?,
        category: ReportCategory?,
        title: String,
        existingComplaints: List<Complaint>
    ): AiDuplicateCluster

    suspend fun verifyResolution(
        originalEvidence: List<EvidenceItem>,
        beforeLabel: String,
        afterLabel: String,
        summary: String
    ): AiResolutionVerification

    suspend fun evaluateReopen(
        originalEvidence: List<EvidenceItem>,
        afterLabel: String,
        citizenProof: String,
        reason: String
    ): AiReopenAssessment

    suspend fun askCopilot(
        userQuery: String,
        complaintsContext: List<Complaint>
    ): CivicCopilotMessage

    fun computeHotspots(
        complaints: List<Complaint>
    ): List<CivicHotspot>
}
