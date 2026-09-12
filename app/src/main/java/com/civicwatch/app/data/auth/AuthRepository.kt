package com.civicwatch.app.data.auth

import com.civicwatch.app.model.AuthenticatedCitizen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AuthResult {
    data class Success(val citizen: AuthenticatedCitizen) : AuthResult
    data class Failure(val message: String) : AuthResult
}

interface AuthRepository {
    val currentCitizen: StateFlow<AuthenticatedCitizen?>
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun register(email: String, password: String): AuthResult
    fun signOut()
}

/**
 * Deliberately session-only fallback while no Firebase or backend auth contract is configured.
 * Passwords are validated and discarded immediately; they are never persisted or logged.
 */
class DemoAuthRepository : AuthRepository {
    private val _currentCitizen = MutableStateFlow<AuthenticatedCitizen?>(null)
    override val currentCitizen: StateFlow<AuthenticatedCitizen?> = _currentCitizen.asStateFlow()

    override suspend fun signIn(email: String, password: String): AuthResult = authenticate(email, password)

    override suspend fun register(email: String, password: String): AuthResult = authenticate(email, password)

    override fun signOut() {
        _currentCitizen.value = null
    }

    private suspend fun authenticate(email: String, password: String): AuthResult {
        delay(350)
        if (!email.contains('@') || password.length < 6) {
            return AuthResult.Failure("Enter a valid email and a password with at least 6 characters.")
        }
        if (email.contains("invalid", ignoreCase = true)) {
            return AuthResult.Failure("Those demo credentials could not be verified. Please try again.")
        }
        val displayName = email.substringBefore('@').replaceFirstChar { it.uppercase() }
        return AuthenticatedCitizen(email = email.trim(), displayName = displayName).let { citizen ->
            _currentCitizen.value = citizen
            AuthResult.Success(citizen)
        }
    }
}
