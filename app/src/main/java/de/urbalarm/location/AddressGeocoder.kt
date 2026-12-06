package de.urbalarm.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.domain.location.GeoPoint
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.resume

// Wandelt eine eingegebene Adresse in Koordinaten um. Braucht eine Internetverbindung.
class AddressGeocoder @Inject constructor(@ApplicationContext private val context: Context) {

    suspend fun lookup(address: String): GeoPoint? {
        if (!Geocoder.isPresent() || address.isBlank()) return null
        return withTimeoutOrNull(TIMEOUT_MILLIS) {
            suspendCancellableCoroutine { cont ->
                Geocoder(context, Locale.getDefault()).getFromLocationName(address, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        cont.resume(addresses.firstOrNull()?.let { GeoPoint(it.latitude, it.longitude) })
                    }

                    override fun onError(errorMessage: String?) = cont.resume(null)
                })
            }
        }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 15_000L
    }
}
