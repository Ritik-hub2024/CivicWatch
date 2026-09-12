package com.civicwatch.app.data.network

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages dynamic, persistent configuration for the backend API connection.
 * Allows pasting live ngrok HTTPS URLs at runtime without recompiling.
 */
object CivicNetworkConfig {
    private const val PREFS_NAME = "civic_network_prefs"
    private const val KEY_BASE_URL = "key_api_base_url"
    private const val KEY_REMOTE_ENABLED = "key_remote_enabled"

    // Default ngrok placeholder or development default (never hardcoded localhost)
    const val DEFAULT_FALLBACK_URL = "https://civicwatch.ngrok-free.app"

    private val _baseUrl = MutableStateFlow(DEFAULT_FALLBACK_URL)
    val baseUrlState: StateFlow<String> = _baseUrl.asStateFlow()

    private val _isRemoteEnabled = MutableStateFlow(true)
    val isRemoteEnabledState: StateFlow<Boolean> = _isRemoteEnabled.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedUrl = prefs.getString(KEY_BASE_URL, DEFAULT_FALLBACK_URL).orEmpty()
        val savedEnabled = prefs.getBoolean(KEY_REMOTE_ENABLED, true)
        _baseUrl.value = savedUrl.ifBlank { DEFAULT_FALLBACK_URL }
        _isRemoteEnabled.value = savedEnabled
    }

    fun getCleanBaseUrl(): String {
        var clean = _baseUrl.value.trim().removeSuffix("/")
        if (clean.endsWith("/api")) {
            clean = clean.removeSuffix("/api")
        }
        return clean
    }

    fun updateConfig(context: Context, newUrl: String, enabled: Boolean) {
        var clean = newUrl.trim().removeSuffix("/")
        if (clean.endsWith("/api")) {
            clean = clean.removeSuffix("/api")
        }
        _baseUrl.value = clean
        _isRemoteEnabled.value = enabled
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_BASE_URL, clean)
            .putBoolean(KEY_REMOTE_ENABLED, enabled)
            .apply()
    }
}
