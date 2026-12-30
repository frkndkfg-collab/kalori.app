package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.roundToInt

data class SimpleLatLon(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Int? = null
)

object LocationHelper {
    // Matches enableHighAccuracy: true, maximumAge: 0, timeout: 15000
    const val LOCATION_TIMEOUT_MS = 15_000L
    private const val GOOD_GPS_ACCURACY_M = 25f

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    /**
     * Requests a strictly fresh high-accuracy location fix (maximumAge = 0, timeout = 15000 ms).
     * Never returns stale last-known cached coordinates.
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentCoordinates(context: Context): SimpleLatLon? {
        if (!hasLocationPermission(context)) return null
        val manager = context.applicationContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val hasFine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val enabledProviders = buildList {
            if (hasFine && runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }
        if (enabledProviders.isEmpty()) return null

        val startElapsedNanos = SystemClock.elapsedRealtimeNanos()
        var bestFreshLocation: Location? = null

        val fresh = withContext(Dispatchers.Main) {
            withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
                suspendCancellableCoroutine<Location?> { continuation ->
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            // Strictly enforce maximumAge = 0: ignore any stale fix older than this request
                            val fixElapsed = runCatching { location.elapsedRealtimeNanos }.getOrDefault(startElapsedNanos)
                            if (fixElapsed + 2_000_000_000L < startElapsedNanos) {
                                return
                            }

                            val currentBest = bestFreshLocation
                            val isBetter = currentBest == null ||
                                (location.hasAccuracy() && (!currentBest.hasAccuracy() || location.accuracy < currentBest.accuracy))
                            if (isBetter) {
                                bestFreshLocation = location
                            }

                            // Finish immediately when we receive a high-accuracy GPS fix (<= 25m),
                            // or when GPS is unavailable and network returns a fresh fix.
                            val gpsActive = LocationManager.GPS_PROVIDER in enabledProviders
                            val isGoodFix = (location.provider == LocationManager.GPS_PROVIDER && location.accuracy <= GOOD_GPS_ACCURACY_M) ||
                                (!gpsActive && location.hasAccuracy())

                            if (isGoodFix && continuation.isActive) {
                                runCatching { manager.removeUpdates(this) }
                                continuation.resume(bestFreshLocation)
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                        override fun onProviderEnabled(provider: String) = Unit
                        override fun onProviderDisabled(provider: String) = Unit
                    }

                    continuation.invokeOnCancellation {
                        runCatching { manager.removeUpdates(listener) }
                    }

                    try {
                        var registeredAny = false
                        for (provider in enabledProviders) {
                            try {
                                manager.requestLocationUpdates(
                                    provider,
                                    0L,
                                    0f,
                                    listener,
                                    Looper.getMainLooper()
                                )
                                registeredAny = true
                            } catch (_: Exception) {
                                // Try remaining enabled provider
                            }
                        }
                        if (!registeredAny && continuation.isActive) {
                            continuation.resume(null)
                        }
                    } catch (_: Exception) {
                        if (continuation.isActive) {
                            continuation.resume(null)
                        }
                    }
                }
            }
        }

        val finalLoc = fresh ?: bestFreshLocation ?: return null
        return SimpleLatLon(
            latitude = finalLoc.latitude,
            longitude = finalLoc.longitude,
            accuracyMeters = if (finalLoc.hasAccuracy()) finalLoc.accuracy.roundToInt().coerceAtLeast(1) else null
        )
    }
}
