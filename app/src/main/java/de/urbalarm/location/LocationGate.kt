package de.urbalarm.location

import android.util.Log
import de.urbalarm.alarm.DeviceUnlockState
import de.urbalarm.domain.location.HomeProximityPolicy
import de.urbalarm.domain.repository.HomeLocationRepository
import javax.inject.Inject

// Prüft zur Weckzeit, ob der Alarm ausfallen darf, weil man sicher nicht zu Hause ist.
class LocationGate @Inject constructor(
    private val home: HomeLocationRepository,
    private val provider: CurrentLocationProvider,
    private val unlockState: DeviceUnlockState,
) {

    suspend fun shouldSkip(): Boolean {
        // Vor dem ersten Entsperren ist das gespeicherte Zuhause nicht lesbar: lieber klingeln
        if (!unlockState.isUnlocked) return false
        val homeLocation = runCatching { home.get() }.getOrNull() ?: return false
        val fix = provider.currentFix(TIMEOUT_MILLIS)
        val decision = HomeProximityPolicy.decide(homeLocation, fix)
        Log.i(LOG_TAG, "Standortprüfung: $decision (Messung vorhanden: ${fix != null})")
        return decision == HomeProximityPolicy.Decision.SkipAway
    }

    private companion object {
        const val TIMEOUT_MILLIS = 15_000L
        const val LOG_TAG = "urbalarm.location"
    }
}
