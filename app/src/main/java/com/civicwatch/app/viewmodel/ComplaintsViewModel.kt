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

enum class ComplaintTab(val label: String) { All("All"), Active("Active"), Resolved("Resolved") }

data class ComplaintsUiState(
    val complaints: List<Complaint> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val selectedTab: ComplaintTab = ComplaintTab.All,
    val actionInProgress: Boolean = false,
    val actionMessage: String? = null
) {
    val filteredComplaints: List<Complaint>
        get() = when (selectedTab) {
            ComplaintTab.All -> complaints
            ComplaintTab.Active -> complaints.filter { it.status !in setOf(ComplaintStatus.ResolutionSubmitted, ComplaintStatus.CitizenVerification, ComplaintStatus.Resolved, ComplaintStatus.Verified) }
            ComplaintTab.Resolved -> complaints.filter { it.status in setOf(ComplaintStatus.ResolutionSubmitted, ComplaintStatus.CitizenVerification, ComplaintStatus.Resolved, ComplaintStatus.Verified) }
        }
}

class ComplaintsViewModel : ViewModel() {
    private val repository = CivicWatchAppGraph.complaintRepository
    private val _uiState = MutableStateFlow(ComplaintsUiState())
    val uiState: StateFlow<ComplaintsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.complaints.collectLatest { complaints ->
                _uiState.value = _uiState.value.copy(complaints = complaints, isLoading = false)
            }
        }
    }

    fun selectTab(tab: ComplaintTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun retry() {
        _uiState.value = _uiState.value.copy(errorMessage = null, isLoading = false)
    }

    fun complaint(id: String): Complaint? = _uiState.value.complaints.firstOrNull { it.id == id }

    fun refreshComplaint(id: String) {
        viewModelScope.launch {
            repository.fetchComplaint(id)
        }
    }

    fun verifyResolved(id: String) = runAction("✓ Resolution Accepted. Case marked Resolved.") { 
        repository.verifyResolved(id) 
    }

    fun reopen(id: String, reason: String) = runAction("Complaint reopened. Returned to municipal dispatch.") { 
        repository.reopen(id, reason) 
    }

    fun clearActionMessage() {
        _uiState.value = _uiState.value.copy(actionMessage = null)
    }

    private fun runAction(successMessage: String, action: suspend () -> Result<Complaint>) {
        if (_uiState.value.actionInProgress) return
        _uiState.value = _uiState.value.copy(actionInProgress = true, actionMessage = null, errorMessage = null)
        viewModelScope.launch {
            val result = action()
            _uiState.value = if (result.isSuccess) {
                _uiState.value.copy(actionInProgress = false, actionMessage = successMessage)
            } else {
                _uiState.value.copy(
                    actionInProgress = false,
                    errorMessage = result.exceptionOrNull()?.message ?: "Something went wrong. Please try again."
                )
            }
        }
    }
}
