package com.civicwatch.app.data.network

import android.util.Log
import com.civicwatch.app.model.AiAssessment
import com.civicwatch.app.model.AuthorityProgress
import com.civicwatch.app.model.CivicMemory
import com.civicwatch.app.model.Complaint
import com.civicwatch.app.model.ComplaintDraft
import com.civicwatch.app.model.ComplaintLocation
import com.civicwatch.app.model.ComplaintPriority
import com.civicwatch.app.model.ComplaintSeverity
import com.civicwatch.app.model.ComplaintStatus
import com.civicwatch.app.model.EvidenceItem
import com.civicwatch.app.model.EvidenceSource
import com.civicwatch.app.model.ReportCategory
import com.civicwatch.app.model.ResolutionInfo
import com.civicwatch.app.model.TimelineEvent
import com.civicwatch.app.model.TimelineStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Production-ready HTTP client for FastAPI backend communication over ngrok HTTPS.
 * Includes 'ngrok-skip-browser-warning' header to bypass ngrok's interstitial page.
 * Adaptively supports both unified /complaints and legacy /api/complaints REST patterns.
 */
object CivicApiClient {

    private const val TAG = "CivicNetwork"

    fun normalizeBaseUrl(raw: String): String {
        var clean = raw.trim().removeSuffix("/")
        if (clean.endsWith("/api")) {
            clean = clean.removeSuffix("/api")
        }
        return clean
    }

    fun mapToApiCategory(category: ReportCategory): String = when (category) {
        ReportCategory.Roads -> "ROADS"
        ReportCategory.Waste -> "SANITATION"
        ReportCategory.Streetlights -> "PUBLIC_INFRASTRUCTURE"
        ReportCategory.Drainage -> "DRAINAGE"
        ReportCategory.Water -> "WATER"
        ReportCategory.Infrastructure -> "PUBLIC_INFRASTRUCTURE"
        ReportCategory.Traffic -> "ROADS"
        ReportCategory.FoodHygiene -> "FOOD_SAFETY"
        ReportCategory.Other -> "ENVIRONMENT"
    }

    fun mapStringToApiCategory(cat: String): String {
        val upper = cat.trim().uppercase()
        if (upper in setOf("ROADS", "DRAINAGE", "SANITATION", "WATER", "ENVIRONMENT", "PUBLIC_INFRASTRUCTURE", "FOOD_SAFETY", "HEALTHCARE", "ANIMAL_PUBLIC_HAZARD")) {
            return upper
        }
        return when {
            upper.contains("ROAD") || upper.contains("POTHOLE") -> "ROADS"
            upper.contains("WASTE") || upper.contains("GARBAGE") || upper.contains("SANITA") -> "SANITATION"
            upper.contains("LIGHT") || upper.contains("INFRA") || upper.contains("POLE") -> "PUBLIC_INFRASTRUCTURE"
            upper.contains("DRAIN") || upper.contains("SEW") || upper.contains("FLOOD") -> "DRAINAGE"
            upper.contains("WATER") -> "WATER"
            upper.contains("FOOD") || upper.contains("HYGIENE") -> "FOOD_SAFETY"
            upper.contains("HEALTH") || upper.contains("HOSPITAL") -> "HEALTHCARE"
            upper.contains("ANIMAL") || upper.contains("DOG") || upper.contains("HAZARD") -> "ANIMAL_PUBLIC_HAZARD"
            else -> "PUBLIC_INFRASTRUCTURE"
        }
    }

    suspend fun pingHealth(baseUrl: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = normalizeBaseUrl(baseUrl)
            if (cleanUrl.isBlank()) throw IllegalArgumentException("Base URL cannot be empty")

            val candidatePaths = listOf("/health", "/api/health", "/", "/docs")
            var lastCode = 404
            var lastError = "Not Found"
            var successPath: String? = null
            var successResponse: String? = null

            for (path in candidatePaths) {
                try {
                    val url = URL("$cleanUrl$path")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        setRequestProperty("Accept", "application/json, text/plain, */*")
                        setRequestProperty("ngrok-skip-browser-warning", "true")
                        setRequestProperty("User-Agent", "CivicWatch-Android/1.0")
                        connectTimeout = 6000
                        readTimeout = 6000
                    }

                    val code = conn.responseCode
                    lastCode = code
                    if (code in 200..299) {
                        val body = conn.inputStream.bufferedReader().use { it.readText() }
                        successPath = path
                        successResponse = if (body.isNotBlank() && body.length < 100) body else "OK"
                        break
                    } else {
                        val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                        if (err.isNotBlank() && err.length < 100) {
                            lastError = err
                        }
                    }
                } catch (e: Exception) {
                    lastError = e.message ?: "Connection error"
                }
            }

            if (successPath != null) {
                "Connected (HTTP 200 at $successPath) - $successResponse"
            } else {
                throw IllegalStateException("Server returned HTTP $lastCode ($lastError). Ensure PC 2 backend and ngrok are running.")
            }
        }
    }

    suspend fun fetchComplaints(baseUrl: String): Result<List<Complaint>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = normalizeBaseUrl(baseUrl)
            val candidatePaths = listOf("/api/complaints", "/complaints")
            var lastError = "Could not fetch complaints"

            for (path in candidatePaths) {
                try {
                    val url = URL("$cleanUrl$path")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        setRequestProperty("Accept", "application/json")
                        setRequestProperty("ngrok-skip-browser-warning", "true")
                        setRequestProperty("User-Agent", "CivicWatch-Android/1.0")
                        connectTimeout = 8000
                        readTimeout = 10000
                    }

                    val code = conn.responseCode
                    if (code in 200..299) {
                        val jsonText = conn.inputStream.bufferedReader().use { it.readText() }
                        return@runCatching parseComplaintsJson(jsonText)
                    } else if (code == 405 || code == 401) {
                        // On unified platform, GET /complaints is either method not allowed or needs authority token
                        Log.d(TAG, "GET $path returned HTTP $code (Authority only route)")
                        return@runCatching emptyList()
                    } else {
                        lastError = "HTTP $code"
                    }
                } catch (e: Exception) {
                    lastError = e.message ?: "Network error"
                }
            }
            emptyList()
        }
    }

    suspend fun submitComplaint(baseUrl: String, draft: ComplaintDraft, generatedId: String): Result<Complaint> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = normalizeBaseUrl(baseUrl)
            Log.d(TAG, "Submitting complaint to $cleanUrl...")

            val candidatePaths = listOf("/complaints", "/api/complaints")
            var lastError = "Unknown error"
            var lastCode = 0
            var successComplaint: Complaint? = null

            val apiCategory = mapToApiCategory(draft.category)
            val subcat = draft.subcategory.ifBlank { draft.category.title }
            val title = draft.title.ifBlank { subcat }
            val desc = draft.description.ifBlank { "Civic issue reported: $subcat" }

            val lat = draft.location?.latitude?.takeIf { !it.isNaN() && it != 0.0 } ?: 28.6139
            val lng = draft.location?.longitude?.takeIf { !it.isNaN() && it != 0.0 } ?: 77.2090
            val address = draft.location?.address?.ifBlank { null } ?: "Coordinates: %.4f, %.4f".format(lat, lng)

            val payload = JSONObject().apply {
                put("id", generatedId)
                put("complaint_id", generatedId)
                put("category", apiCategory)
                put("subcategory", subcat)
                put("title", title)
                put("description", desc)
                put("latitude", lat)
                put("longitude", lng)
                put("address", address)
                put("severity", draft.severity.label)
                put("priority", draft.severity.label)
                put("status", "Submitted")
                put("ward", "Ward CivicWatch")
                put("locality", address)
                put("citizenEmail", draft.citizenEmail ?: "")
                draft.aiAssessment?.let { ai ->
                    put("aiDetectedIssue", ai.detectedIssue)
                    put("aiDepartment", ai.suggestedDepartment)
                    put("aiConfidence", ai.evidenceConfidence)
                    put("aiSeverity", ai.estimatedSeverity)
                }
                val evidenceArr = JSONArray()
                draft.evidence.forEach { ev -> evidenceArr.put(ev.uriString) }
                put("evidence", evidenceArr)
            }

            val payloadBytes = payload.toString().toByteArray(Charsets.UTF_8)

            for (path in candidatePaths) {
                try {
                    val url = URL("$cleanUrl$path")
                    Log.d(TAG, "POSTing complaint to $url (payload size: ${payloadBytes.size} bytes)")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                        setRequestProperty("Accept", "application/json")
                        setRequestProperty("ngrok-skip-browser-warning", "true")
                        setRequestProperty("User-Agent", "CivicWatch-Android/1.0")
                        doOutput = true
                        connectTimeout = 12000
                        readTimeout = 15000
                    }

                    conn.outputStream.use { os ->
                        os.write(payloadBytes)
                        os.flush()
                    }

                    val code = conn.responseCode
                    lastCode = code
                    Log.d(TAG, "POST $path returned HTTP $code")

                    if (code in 200..299) {
                        val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                        Log.i(TAG, "POST $path SUCCESS: $responseText")
                        val json = JSONObject(responseText)
                        successComplaint = parseSingleComplaint(json, fallbackId = generatedId, fallbackDraft = draft)
                        break
                    } else {
                        val errStream = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                        Log.w(TAG, "POST $path failed HTTP $code: $errStream")
                        lastError = "HTTP $code: $errStream"
                        if (code == 422) {
                            // Pydantic validation error - abort candidate loop and report
                            break
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Exception connecting to $path: ${e.message}", e)
                    lastError = e.message ?: "Connection error"
                }
            }

            if (successComplaint != null) {
                successComplaint
            } else {
                throw IllegalStateException("Server submission error HTTP $lastCode: $lastError")
            }
        }
    }

    suspend fun fetchComplaintById(baseUrl: String, id: String): Result<Complaint> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = normalizeBaseUrl(baseUrl)
            val candidatePaths = listOf("/complaints/$id", "/api/complaints/$id")
            var lastCode = 404
            var lastError = "Complaint not found"

            for (path in candidatePaths) {
                try {
                    val url = URL("$cleanUrl$path")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        setRequestProperty("Accept", "application/json")
                        setRequestProperty("ngrok-skip-browser-warning", "true")
                        setRequestProperty("User-Agent", "CivicWatch-Android/1.0")
                        connectTimeout = 8000
                        readTimeout = 10000
                    }

                    val code = conn.responseCode
                    lastCode = code
                    if (code in 200..299) {
                        val jsonText = conn.inputStream.bufferedReader().use { it.readText() }
                        return@runCatching parseSingleComplaint(JSONObject(jsonText), fallbackId = id, baseUrl = cleanUrl)
                    } else {
                        val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                        lastError = "HTTP $code: $err"
                    }
                } catch (e: Exception) {
                    lastError = e.message ?: "Network error"
                }
            }
            throw IllegalStateException("Failed to fetch complaint $id: $lastError")
        }
    }

    suspend fun verifyResolution(baseUrl: String, id: String): Result<Complaint> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = normalizeBaseUrl(baseUrl)
            val candidateConfigs = listOf(
                Pair("POST", "$cleanUrl/complaints/$id/verify"),
                Pair("PUT", "$cleanUrl/api/complaints/$id/verify")
            )
            var lastError = "Could not verify"
            for ((method, urlStr) in candidateConfigs) {
                try {
                    val url = URL(urlStr)
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = method
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Accept", "application/json")
                        setRequestProperty("ngrok-skip-browser-warning", "true")
                        setRequestProperty("User-Agent", "CivicWatch-Android/1.0")
                        doOutput = true
                        connectTimeout = 10000
                        readTimeout = 10000
                    }
                    val body = JSONObject().apply {
                        put("is_verified", true)
                        put("notes", "Citizen confirmed resolution on-site.")
                    }.toString().toByteArray()

                    conn.outputStream.use { it.write(body) }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        val resp = conn.inputStream.bufferedReader().use { it.readText() }
                        Log.i(TAG, "verifyResolution SUCCESS on $urlStr: $resp")
                        return@runCatching parseSingleComplaint(JSONObject(resp), fallbackId = id, baseUrl = cleanUrl)
                    } else {
                        val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                        lastError = "HTTP $code: $err"
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "verifyResolution failed on $urlStr: ${e.message}")
                    lastError = e.message ?: "Network error"
                }
            }
            // If endpoint didn't return full body, refetch complaint directly
            fetchComplaintById(baseUrl, id).getOrThrow()
        }
    }

    suspend fun reopenComplaint(baseUrl: String, id: String, reason: String): Result<Complaint> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = normalizeBaseUrl(baseUrl)
            val candidateConfigs = listOf(
                Pair("POST", "$cleanUrl/complaints/$id/reopen"),
                Pair("POST", "$cleanUrl/api/complaints/$id/reopen")
            )
            val body = JSONObject().apply {
                put("reason", reason)
                put("photo_url", null)
            }.toString().toByteArray()

            var lastError = "Could not reopen"
            for ((method, urlStr) in candidateConfigs) {
                try {
                    val url = URL(urlStr)
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = method
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Accept", "application/json")
                        setRequestProperty("ngrok-skip-browser-warning", "true")
                        setRequestProperty("User-Agent", "CivicWatch-Android/1.0")
                        doOutput = true
                        connectTimeout = 10000
                        readTimeout = 10000
                    }
                    conn.outputStream.use { it.write(body) }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        val resp = conn.inputStream.bufferedReader().use { it.readText() }
                        Log.i(TAG, "reopenComplaint SUCCESS on $urlStr: $resp")
                        return@runCatching parseSingleComplaint(JSONObject(resp), fallbackId = id, baseUrl = cleanUrl)
                    } else {
                        val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                        lastError = "HTTP $code: $err"
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "reopenComplaint failed on $urlStr: ${e.message}")
                    lastError = e.message ?: "Network error"
                }
            }
            fetchComplaintById(baseUrl, id).getOrThrow()
        }
    }

    private fun parseComplaintsJson(jsonStr: String, baseUrl: String = ""): List<Complaint> {
        val list = mutableListOf<Complaint>()
        val arr = try {
            JSONArray(jsonStr)
        } catch (_: Exception) {
            JSONObject(jsonStr).optJSONArray("complaints") ?: JSONArray()
        }
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list.add(parseSingleComplaint(obj, baseUrl = baseUrl))
        }
        return list
    }

    fun parseSingleComplaint(
        obj: JSONObject,
        fallbackId: String = "CW-2026-UNKNOWN",
        fallbackDraft: ComplaintDraft? = null,
        baseUrl: String = ""
    ): Complaint {
        val id = if (obj.has("complaint_id")) obj.getString("complaint_id") else obj.optString("id", fallbackId).ifBlank { fallbackId }
        val title = obj.optString("title", fallbackDraft?.title?.ifBlank { null } ?: "Civic Report")
        val category = obj.optString("category", fallbackDraft?.category?.title ?: "Other")
        val subcategory = obj.optString("subcategory", fallbackDraft?.subcategory ?: "General Concern")
        val description = obj.optString("description", fallbackDraft?.description ?: "")
        val severityStr = obj.optString("ai_severity", obj.optString("severity", fallbackDraft?.severity?.label ?: "Medium"))
        val severity = when (severityStr.lowercase()) {
            "low" -> ComplaintSeverity.Low
            "high" -> ComplaintSeverity.High
            "critical", "emergency" -> ComplaintSeverity.Critical
            else -> ComplaintSeverity.Medium
        }
        val statusStr = obj.optString("status", "Submitted")
        val status = when (statusStr.uppercase().replace(" ", "_")) {
            "SUBMITTED", "REPORTED" -> ComplaintStatus.Submitted
            "UNDER_REVIEW", "REVIEWED" -> ComplaintStatus.UnderReview
            "ASSIGNED" -> ComplaintStatus.Assigned
            "IN_PROGRESS", "INPROGRESS" -> ComplaintStatus.InProgress
            "RESOLUTION_SUBMITTED", "RESOLUTIONSUBMITTED" -> ComplaintStatus.ResolutionSubmitted
            "CITIZEN_VERIFICATION", "VERIFICATION" -> ComplaintStatus.CitizenVerification
            "RESOLVED", "CLOSED" -> ComplaintStatus.Resolved
            "VERIFIED" -> ComplaintStatus.Verified
            "REOPENED" -> ComplaintStatus.Reopened
            else -> ComplaintStatus.UnderReview
        }

        val lat = obj.optDouble("latitude", fallbackDraft?.location?.latitude ?: Double.NaN)
        val lng = obj.optDouble("longitude", fallbackDraft?.location?.longitude ?: Double.NaN)
        val address = obj.optString("address", fallbackDraft?.location?.address ?: "")
        val location = if (!lat.isNaN() && !lng.isNaN()) {
            ComplaintLocation(lat, lng, address.ifBlank { "Coordinates: %.4f, %.4f".format(lat, lng) }, 10f, "GPS / Authority Verified")
        } else fallbackDraft?.location

        val dept = obj.optString("suggested_department", obj.optString("department", "Municipal Response Department"))
        val lastUpdated = obj.optString("created_at", obj.optString("createdAt", obj.optString("lastUpdated", "Recently")))

        // Parse evidence items & differentiate citizen vs authority resolution
        val evidenceList = mutableListOf<EvidenceItem>()
        val resolutionEvidenceList = mutableListOf<EvidenceItem>()
        var authorityPhotoUrl: String? = null
        var citizenPhotoUrl: String? = null

        val evidenceArray = obj.optJSONArray("evidence")
        if (evidenceArray != null) {
            for (i in 0 until evidenceArray.length()) {
                val item = evidenceArray.optJSONObject(i) ?: continue
                val evId = item.optString("id", "ev-$i")
                var evUrl = item.optString("url", "")
                if (evUrl.isNotBlank() && !evUrl.startsWith("http") && baseUrl.isNotBlank()) {
                    evUrl = baseUrl + (if (evUrl.startsWith("/")) "" else "/") + evUrl
                }
                val evType = item.optString("evidence_type", "photo").lowercase()
                val evTitle = if (item.has("title") && !item.isNull("title")) item.optString("title") else null
                val evDesc = if (item.has("description") && !item.isNull("description")) item.optString("description") else null

                val isRes = evType.contains("resolution") || evType.contains("after") || evType == "proof"
                val evidenceItem = EvidenceItem(
                    id = evId,
                    uriString = evUrl,
                    source = if (isRes) EvidenceSource.Authority else EvidenceSource.Camera,
                    title = evTitle,
                    description = evDesc,
                    isResolution = isRes
                )

                if (isRes) {
                    resolutionEvidenceList.add(evidenceItem)
                    if (authorityPhotoUrl == null && evUrl.isNotBlank()) authorityPhotoUrl = evUrl
                } else {
                    evidenceList.add(evidenceItem)
                    if (citizenPhotoUrl == null && evUrl.isNotBlank()) citizenPhotoUrl = evUrl
                }
            }
        }

        if (evidenceList.isEmpty() && fallbackDraft != null) {
            evidenceList.addAll(fallbackDraft.evidence)
            citizenPhotoUrl = fallbackDraft.evidence.firstOrNull()?.uriString
        }

        // Parse history for timeline and authority notes
        val timelineEvents = mutableListOf<TimelineEvent>()
        var latestAuthorityNote: String? = null
        var resolutionSubmittedTime: String? = null

        val historyArray = obj.optJSONArray("history")
        if (historyArray != null && historyArray.length() > 0) {
            for (i in 0 until historyArray.length()) {
                val h = historyArray.optJSONObject(i) ?: continue
                val newStatusStr = h.optString("new_status", "")
                val notes = h.optString("notes", "")
                val time = h.optString("created_at", "")
                val stage = when (newStatusStr.uppercase().replace(" ", "_")) {
                    "SUBMITTED" -> TimelineStage.Submitted
                    "UNDER_REVIEW" -> TimelineStage.UnderReview
                    "ASSIGNED" -> TimelineStage.Assigned
                    "IN_PROGRESS" -> TimelineStage.InProgress
                    "RESOLUTION_SUBMITTED" -> TimelineStage.ResolutionSubmitted
                    "VERIFICATION", "CITIZEN_VERIFICATION" -> TimelineStage.CitizenVerification
                    "RESOLVED", "CLOSED" -> TimelineStage.Resolved
                    "REOPENED" -> TimelineStage.Reopened
                    else -> TimelineStage.UnderReview
                }
                if (notes.isNotBlank()) latestAuthorityNote = notes
                if (stage == TimelineStage.ResolutionSubmitted || stage == TimelineStage.CitizenVerification) {
                    resolutionSubmittedTime = time
                }
                timelineEvents.add(TimelineEvent(stage, notes.ifBlank { "Status: ${stage.label}" }, time.ifBlank { "Recently" }))
            }
        }

        // Construct ResolutionInfo if resolution has been submitted or verified
        val resObj = obj.optJSONObject("resolution")
        val resolutionInfo = if (resObj != null || status == ComplaintStatus.CitizenVerification || status == ComplaintStatus.ResolutionSubmitted || status == ComplaintStatus.Resolved || status == ComplaintStatus.Verified || resolutionEvidenceList.isNotEmpty()) {
            val resDate = resObj?.optString("resolved_date", resolutionSubmittedTime ?: lastUpdated) ?: (resolutionSubmittedTime ?: lastUpdated)
            val authMsg = resObj?.optString("authority_message", latestAuthorityNote ?: "Municipal response team completed remediation.") ?: (latestAuthorityNote ?: "Municipal response team completed remediation.")
            val summary = resObj?.optString("summary", "Defect has been repaired and verified by municipal team.") ?: "Defect has been repaired and verified by municipal team."
            var beforeUrl = resObj?.optString("before_image_url", citizenPhotoUrl ?: "") ?: (citizenPhotoUrl ?: "")
            var afterUrl = resObj?.optString("after_image_url", authorityPhotoUrl ?: "") ?: (authorityPhotoUrl ?: "")

            if (beforeUrl.isNotBlank() && !beforeUrl.startsWith("http") && baseUrl.isNotBlank()) {
                beforeUrl = baseUrl + (if (beforeUrl.startsWith("/")) "" else "/") + beforeUrl
            }
            if (afterUrl.isNotBlank() && !afterUrl.startsWith("http") && baseUrl.isNotBlank()) {
                afterUrl = baseUrl + (if (afterUrl.startsWith("/")) "" else "/") + afterUrl
            }

            ResolutionInfo(
                resolvedDate = resDate,
                authorityMessage = authMsg,
                summary = summary,
                beforeEvidenceLabel = "Citizen Report Evidence",
                afterEvidenceLabel = "Authority Resolution Evidence",
                beforeImageUrl = beforeUrl.ifBlank { null },
                afterImageUrl = afterUrl.ifBlank { null },
                actionSummary = summary,
                isDemo = false
            )
        } else null

        return Complaint(
            id = id,
            isDemo = false,
            title = title,
            category = category,
            subcategory = subcategory,
            description = description,
            severity = severity,
            evidence = evidenceList,
            location = location,
            aiAssessment = fallbackDraft?.aiAssessment,
            status = status,
            createdAt = obj.optString("created_at", lastUpdated),
            lastUpdated = lastUpdated,
            authorityProgress = AuthorityProgress(
                department = dept,
                status = status.label,
                update = latestAuthorityNote ?: "Recorded in Municipal Authority Backend ($id).",
                timestamp = lastUpdated
            ),
            timeline = if (timelineEvents.isNotEmpty()) timelineEvents else listOf(
                TimelineEvent(TimelineStage.Submitted, "Report successfully logged in Municipal Authority Backend.", lastUpdated)
            ),
            resolution = resolutionInfo,
            resolutionEvidence = resolutionEvidenceList,
            reopenReason = if (obj.has("reopen_reason") && !obj.isNull("reopen_reason")) obj.optString("reopen_reason") else null
        )
    }
}
