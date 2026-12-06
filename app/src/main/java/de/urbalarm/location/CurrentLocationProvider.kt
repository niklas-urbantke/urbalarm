package de.urbalarm.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.domain.location.GeoPoint
import de.urbalarm.domain.location.LocationFix
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.coroutines.resume

// Holt eine aktuelle Standortmessung über den LocationManager, ohne Google Play Services.
class CurrentLocationProvider @Inject constructor(@ApplicationContext private val context: Context) {

    private val locationManager = context.getSystemService(LocationManager::class.java)

    val hasPermission: Boolean
        get() = granted(Manifest.permission.ACCESS_FINE_LOCATION) || granted(Manifest.permission.ACCESS_COARSE_LOCATION)

    // Ohne "Immer erlauben" gibt es zur Weckzeit im Hintergrund keinen Standort
    val hasBackgroundPermission: Boolean get() = granted(Manifest.permission.ACCESS_BACKGROUND_LOCATION)

    // null, wenn keine Erlaubnis, Standort aus oder keine Messung innerhalb der Zeit
    suspend fun currentFix(timeoutMillis: Long): LocationFix? {
        if (!hasPermission || !locationManager.isLocationEnabled) return null
        val provider = listOf(LocationManager.FUSED_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .firstOrNull { locationManager.isProviderEnabled(it) } ?: return null
        val fresh = withTimeoutOrNull(timeoutMillis) { requestOnce(provider) }
        return (fresh ?: recentLastKnown(provider))?.toFix()
    }

    @Suppress("MissingPermission")
    private suspend fun requestOnce(provider: String): Location? = suspendCancellableCoroutine { cont ->
        val cancel = CancellationSignal()
        locationManager.getCurrentLocation(provider, cancel, context.mainExecutor) { location -> cont.resume(location) }
        cont.invokeOnCancellation { cancel.cancel() }
    }

    // Eine ältere Messung zählt nur, wenn sie wirklich frisch ist
    @Suppress("MissingPermission")
    private fun recentLastKnown(provider: String): Location? {
        val location = locationManager.getLastKnownLocation(provider) ?: return null
        val ageMillis = (SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / NANOS_PER_MILLI
        return location.takeIf { ageMillis <= MAX_LAST_KNOWN_AGE_MILLIS }
    }

    private fun Location.toFix() = LocationFix(
        point = GeoPoint(latitude, longitude),
        accuracyMeters = if (hasAccuracy()) accuracy.toDouble() else UNKNOWN_ACCURACY_METERS,
        isMock = isMock,
    )

    private fun granted(permission: String) = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private companion object {
        const val NANOS_PER_MILLI = 1_000_000L
        const val MAX_LAST_KNOWN_AGE_MILLIS = 30 * 60 * 1000L
        const val UNKNOWN_ACCURACY_METERS = 10_000.0
    }
}
