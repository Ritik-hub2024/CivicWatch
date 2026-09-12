package com.civicwatch.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.civicwatch.app.data.CivicWatchAppGraph
import com.civicwatch.app.data.auth.AuthResult
import com.civicwatch.app.model.AuthenticatedCitizen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class AuthUiState(
    val citizen: AuthenticatedCitizen? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isAuthenticated: Boolean get() = citizen != null
}

class AuthViewModel : ViewModel() {
    private val repository = CivicWatchAppGraph.authRepository
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.currentCitizen.collectLatest { citizen ->
                _uiState.value = _uiState.value.copy(citizen = citizen)
            }
        }
    }

    fun signIn(email: String, password: String) = authenticate(email, password, isRegister = false)

    fun register(email: String, password: String) = authenticate(email, password, isRegister = true)

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun signOut() = repository.signOut()

    private fun authenticate(email: String, password: String, isRegister: Boolean) {
        if (_uiState.value.isLoading) return
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val result = if (isRegister) repository.register(email, password) else repository.signIn(email, password)
            _uiState.value = when (result) {
                is AuthResult.Success -> _uiState.value.copy(isLoading = false, citizen = result.citizen)
                is AuthResult.Failure -> _uiState.value.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }
}
