package com.civicwatch.app.data.complaints

import android.util.Log
import com.civicwatch.app.data.network.CivicApiClient
import com.civicwatch.app.data.network.CivicNetworkConfig
import com.civicwatch.app.model.AuthorityProgress
import com.civicwatch.app.model.CivicMemory
import com.civicwatch.app.model.Complaint
import com.civicwatch.app.model.ComplaintDraft
import com.civicwatch.app.model.ComplaintLocation
import com.civicwatch.app.model.ComplaintPriority
import com.civicwatch.app.model.ComplaintSeverity
import com.civicwatch.app.model.ComplaintStatus
import com.civicwatch.app.model.TimelineEvent
import com.civicwatch.app.model.TimelineStage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Hybrid Complaint Repository:
 * Syncs seamlessly with the remote FastAPI backend over ngrok while retaining full offline local resilience.
 */
class HybridComplaintRepository(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : ComplaintRepository {

    private val TAG = "CivicNetwork"
    private val localDelegate = DemoComplaintRepository()
    private val _complaints = MutableStateFlow<List<Complaint>>(emptyList())
    override val complaints: StateFlow<List<Complaint>> = _complaints.asStateFlow()

    init {
        // Initialize with seed data
        _complaints.value = localDelegate.complaints.value
        // Attempt initial sync if remote configured
        refreshFromRemote()
    }

    fun refreshFromRemote() {
        if (!CivicNetworkConfig.isRemoteEnabledState.value) return
        val baseUrl = CivicNetworkConfig.getCleanBaseUrl()
        if (baseUrl.isBlank()) return

        scope.launch {
            Log.d(TAG, "Attempting refreshFromRemote from $baseUrl...")
            val result = CivicApiClient.fetchComplaints(baseUrl)
            result.onSuccess { remoteList ->
                if (remoteList.isNotEmpty()) {
                    val localList = _complaints.value
                    // Merge remote on top of local, deduplicating by ID
                    val remoteIds = remoteList.map { it.id }.toSet()
                    val retainedLocal = localList.filterNot { it.id in remoteIds }
                    _complaints.value = remoteList + retainedLocal
                    Log.i(TAG, "Successfully refreshed ${remoteList.size} complaints from remote backend.")
                }
            }.onFailure { err ->
                Log.d(TAG, "refreshFromRemote notice: ${err.message}")
            }
        }
    }

    override suspend fun submit(draft: ComplaintDraft): ComplaintSubmissionResult {
        // 1. Submit locally for instant UI responsiveness
        val localResult = localDelegate.submit(draft)
        if (localResult is ComplaintSubmissionResult.Success) {
            val localComplaint = localResult.complaint
            _complaints.value = listOf(localComplaint) + _complaints.value.filterNot { it.id == localComplaint.id }

            // 2. Transmit to remote FastAPI backend if enabled
            if (CivicNetworkConfig.isRemoteEnabledState.value) {
                val baseUrl = CivicNetworkConfig.getCleanBaseUrl()
                if (baseUrl.isNotBlank()) {
                    scope.launch {
                        try {
                            Log.d(TAG, "Submitting complaint to remote backend: $baseUrl")
                            val remoteResult = CivicApiClient.submitComplaint(baseUrl, draft, localComplaint.id)
                            remoteResult.onSuccess { remoteComplaint ->
                                Log.i(TAG, "Remote submission SUCCESS! Server assigned ID: ${remoteComplaint.id}")
                                // Replace local placeholder complaint with server-confirmed complaint
                                _complaints.value = listOf(remoteComplaint) + _complaints.value.filterNot { 
                                    it.id == localComplaint.id || it.id == remoteComplaint.id 
                                }
                            }.onFailure { err ->
                                Log.e(TAG, "Remote submission FAILED: ${err.message}", err)
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Unexpected error during remote submission: ${e.message}", e)
                        }
                    }
                }
            }
            return localResult
        }
        return localResult
    }

    override suspend fun fetchComplaint(id: String): Result<Complaint> {
        if (CivicNetworkConfig.isRemoteEnabledState.value) {
            val baseUrl = CivicNetworkConfig.getCleanBaseUrl()
            if (baseUrl.isNotBlank()) {
                Log.d(TAG, "Fetching complaint $id from remote backend: $baseUrl")
                val remoteResult = CivicApiClient.fetchComplaintById(baseUrl, id)
                remoteResult.onSuccess { remoteComplaint ->
                    Log.i(TAG, "Fetched remote complaint $id (Status: ${remoteComplaint.status})")
                    _complaints.value = listOf(remoteComplaint) + _complaints.value.filterNot { 
                        it.id == id || it.id == remoteComplaint.id 
                    }
                    return remoteResult
                }.onFailure { err ->
                    Log.d(TAG, "Remote fetchComplaint notice: ${err.message}")
                }
            }
        }
        val local = _complaints.value.firstOrNull { it.id == id }
        return if (local != null) Result.success(local) else localDelegate.fetchComplaint(id)
    }

    override suspend fun verifyResolved(id: String): Result<Complaint> {
        val localResult = localDelegate.verifyResolved(id)
        localResult.onSuccess { updated ->
            _complaints.value = _complaints.value.map { if (it.id == id) updated else it }
        }
        if (CivicNetworkConfig.isRemoteEnabledState.value) {
            val baseUrl = CivicNetworkConfig.getCleanBaseUrl()
            if (baseUrl.isNotBlank()) {
                val remoteResult = CivicApiClient.verifyResolution(baseUrl, id)
                remoteResult.onSuccess { remoteComplaint ->
                    Log.i(TAG, "Server verification confirmed: ${remoteComplaint.id} -> ${remoteComplaint.status}")
                    _complaints.value = _complaints.value.map { 
                        if (it.id == id || it.id == remoteComplaint.id) remoteComplaint else it 
                    }
                    return remoteResult
                }.onFailure { err ->
                    Log.e(TAG, "Server verifyResolution failed: ${err.message}", err)
                }
            }
        }
        return localResult
    }

    override suspend fun reopen(id: String, reason: String): Result<Complaint> {
        val localResult = localDelegate.reopen(id, reason)
        localResult.onSuccess { updated ->
            _complaints.value = _complaints.value.map { if (it.id == id) updated else it }
        }
        if (CivicNetworkConfig.isRemoteEnabledState.value) {
            val baseUrl = CivicNetworkConfig.getCleanBaseUrl()
            if (baseUrl.isNotBlank()) {
                val remoteResult = CivicApiClient.reopenComplaint(baseUrl, id, reason)
                remoteResult.onSuccess { remoteComplaint ->
                    Log.i(TAG, "Server reopen confirmed: ${remoteComplaint.id} -> ${remoteComplaint.status}")
                    _complaints.value = _complaints.value.map { 
                        if (it.id == id || it.id == remoteComplaint.id) remoteComplaint else it 
                    }
                    return remoteResult
                }.onFailure { err ->
                    Log.e(TAG, "Server reopen failed: ${err.message}", err)
                }
            }
        }
        return localResult
    }
}
