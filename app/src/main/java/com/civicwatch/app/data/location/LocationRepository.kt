package com.civicwatch.app.data.location

import android.annotation.SuppressLint
import android.app.Application
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.civicwatch.app.model.ComplaintLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume

sealed interface LocationResult {
    data class Success(val location: ComplaintLocation) : LocationResult
    data class Failure(val userMessage: String) : LocationResult
}

interface LocationRepository {
    suspend fun getCurrentLocation(): LocationResult
}

/** On-demand location only. This service never starts background or continuous tracking. */
class FusedLocationRepository(application: Application) : LocationRepository {
    private val appContext = application.applicationContext
    private val locationClient = LocationServices.getFusedLocationProviderClient(appContext)

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): LocationResult {
        val tokenSource = CancellationTokenSource()
        val location = withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine<Location?> { continuation ->
                locationClient
                    .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                    .addOnSuccessListener { result ->
                        if (continuation.isActive) continuation.resume(result)
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) continuation.resume(null)
                    }
                continuation.invokeOnCancellation { tokenSource.cancel() }
            }
        } ?: return LocationResult.Failure("Unable to determine your location. Check GPS and try again, or enter it manually.")

        if (location == null) {
            return LocationResult.Failure("No current location is available. Check GPS and try again, or enter it manually.")
        }
        val address = reverseGeocode(location) ?: "${location.latitude}, ${location.longitude}"
        return LocationResult.Success(
            ComplaintLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                address = address,
                accuracyMeters = location.accuracy,
                source = "Device location"
            )
        )
    }

    private suspend fun reverseGeocode(location: Location): String? = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(appContext, Locale.getDefault())
            val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                awaitAddress(geocoder, location.latitude, location.longitude)
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
            }
            address?.toReadableAddress()
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private suspend fun awaitAddress(geocoder: Geocoder, latitude: Double, longitude: Double): Address? =
        suspendCancellableCoroutine { continuation ->
            geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                override fun onGeocode(addresses: MutableList<Address>) {
                    if (continuation.isActive) continuation.resume(addresses.firstOrNull())
                }

                override fun onError(errorMessage: String?) {
                    if (continuation.isActive) continuation.resume(null)
                }
            })
        }

    private fun Address.toReadableAddress(): String {
        return (0..maxAddressLineIndex)
            .mapNotNull { getAddressLine(it) }
            .joinToString(", ")
            .ifBlank { locality ?: adminArea ?: "Address unavailable" }
    }
}
