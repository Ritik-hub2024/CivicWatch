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

data class AiAnalysisRequest(
    val category: ReportCategory?,
    val subcategory: String?,
    val description: String,
    val evidenceUris: List<String>
)

interface AiRepository {
    val engine: CivicAiEngine
    suspend fun analyze(request: AiAnalysisRequest): Result<AiAssessment>
    suspend fun autoFill(evidenceUris: List<String>, rawInput: String?): Result<ComplaintAutoFillResult>
    suspend fun processVoice(spokenText: String): Result<VoiceCivicInterpretation>
    fun checkDuplicates(location: ComplaintLocation?, category: ReportCategory?, title: String, existing: List<Complaint>): AiDuplicateCluster
    suspend fun verifyResolution(originalEvidence: List<EvidenceItem>, beforeLabel: String, afterLabel: String, summary: String): AiResolutionVerification
    suspend fun evaluateReopen(originalEvidence: List<EvidenceItem>, afterLabel: String, citizenProof: String, reason: String): AiReopenAssessment
    suspend fun askCopilot(query: String, complaints: List<Complaint>): CivicCopilotMessage
    fun getHotspots(complaints: List<Complaint>): List<CivicHotspot>
}

/**
 * Unified Civic Intelligence Repository delegating to the CivicAiEngine.
 */
class CivicAiRepositoryImpl(
    override val engine: CivicAiEngine = LocalCivicAiEngine()
) : AiRepository {

    override suspend fun analyze(request: AiAnalysisRequest): Result<AiAssessment> =
        engine.analyzeEvidence(request, request.category)

    override suspend fun autoFill(evidenceUris: List<String>, rawInput: String?): Result<ComplaintAutoFillResult> =
        engine.autoFillComplaint(evidenceUris, rawInput)

    override suspend fun processVoice(spokenText: String): Result<VoiceCivicInterpretation> =
        engine.processVoiceInput(spokenText)

    override fun checkDuplicates(
        location: ComplaintLocation?,
        category: ReportCategory?,
        title: String,
        existing: List<Complaint>
    ): AiDuplicateCluster =
        engine.detectDuplicates(location, category, title, existing)

    override suspend fun verifyResolution(
        originalEvidence: List<EvidenceItem>,
        beforeLabel: String,
        afterLabel: String,
        summary: String
    ): AiResolutionVerification =
        engine.verifyResolution(originalEvidence, beforeLabel, afterLabel, summary)

    override suspend fun evaluateReopen(
        originalEvidence: List<EvidenceItem>,
        afterLabel: String,
        citizenProof: String,
        reason: String
    ): AiReopenAssessment =
        engine.evaluateReopen(originalEvidence, afterLabel, citizenProof, reason)

    override suspend fun askCopilot(query: String, complaints: List<Complaint>): CivicCopilotMessage =
        engine.askCopilot(query, complaints)

    override fun getHotspots(complaints: List<Complaint>): List<CivicHotspot> =
        engine.computeHotspots(complaints)
}
