package com.example.ecotrack.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Latitude/longitude from the device's GPS or network provider. */
data class DeviceLocation(
    val latitude: Double,
    val longitude: Double,
    val provider: String = ""
) {
    val sourceLabel: String
        get() = when (provider) {
            LocationManager.GPS_PROVIDER -> "GPS fix"
            LocationManager.NETWORK_PROVIDER -> "Network location"
            else -> "Device location"
        }
}

/**
 * Project 2 - the hardware sensor: GPS / Location.
 *
 * Uses the framework LocationManager (no Play Services needed):
 *   1. ask for the device's last known fix (instant, only if under one minute
 *      old), and
 *   2. otherwise register a one-shot listener and wait up to 10 seconds for a
 *      fresh fix on the GPS or network provider.
 *
 * The caller must have the location permission; [hasPermission] lets the
 * screen decide whether to show the system permission dialog first.
 */
class LocationProvider(private val context: Context) {

    fun hasPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun currentLocation(): DeviceLocation? = withContext(Dispatchers.IO) {
        if (!hasPermission()) return@withContext null

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        // Prefer the real GPS provider: it is the hardware sensor this project
        // demonstrates. Only fall back to the network provider when GPS is off.
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { provider -> runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false) }
            .let { enabled ->
                if (LocationManager.GPS_PROVIDER in enabled) {
                    listOf(LocationManager.GPS_PROVIDER)
                } else {
                    enabled
                }
            }
        if (providers.isEmpty()) return@withContext null

        // 1. A recent cached fix is instant. The window is deliberately short:
        //    the user pressed "USE MY LOCATION" now, so a stale fix from the
        //    start of the emulator session (or another city) must not win.
        val cached = providers
            .mapNotNull { provider ->
                runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            }
            .filter { location -> !location.isStale() }
            .maxByOrNull { location -> location.time }
        if (cached != null) {
            return@withContext DeviceLocation(
                latitude = cached.latitude,
                longitude = cached.longitude,
                provider = cached.provider.orEmpty()
            )
        }

        // 2. Ask the providers for a fresh fix.
        val latch = CountDownLatch(1)
        var best: Location? = null
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (location.isStale()) return
                val previous = best
                if (previous == null || location.accuracy < previous.accuracy) {
                    best = location
                }
                latch.countDown()
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
                // Not used: we only wait for the first fix.
            }

            override fun onProviderEnabled(provider: String) {
                // Not used.
            }

            override fun onProviderDisabled(provider: String) {
                // Not used.
            }
        }

        providers.forEach { provider ->
            runCatching {
                manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
            }
        }
        latch.await(LOCATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        runCatching { manager.removeUpdates(listener) }

        best?.let { location ->
            DeviceLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                provider = location.provider.orEmpty()
            )
        }
    }

    /** A fix is stale when it predates the manual request by more than one minute. */
    private fun Location.isStale(): Boolean =
        System.currentTimeMillis() - time > MAX_CACHE_AGE_MS

    private companion object {
        const val MAX_CACHE_AGE_MS = 60 * 1000L
        const val LOCATION_TIMEOUT_SECONDS = 10L
    }
}
