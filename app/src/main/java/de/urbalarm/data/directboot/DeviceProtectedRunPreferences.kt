package de.urbalarm.data.directboot

import androidx.core.content.edit
import de.urbalarm.domain.repository.RunPreferences
import javax.inject.Inject

class DeviceProtectedRunPreferences @Inject constructor(private val store: DeviceProtectedPrefs) : RunPreferences {

    override fun lastFirstStation(): String? = store.prefs.getString(KEY_LAST_FIRST, null)

    override fun setLastFirstStation(stationId: String) {
        store.prefs.edit { putString(KEY_LAST_FIRST, stationId) }
    }

    override fun lastAlarmHandledAtMillis(): Long = store.prefs.getLong(KEY_LAST_STARTED, 0L)

    override fun setLastAlarmHandledAtMillis(value: Long) {
        // Sofort schreiben, der Wächter verlässt sich nach einem Neustart darauf
        store.prefs.edit(commit = true) { putLong(KEY_LAST_STARTED, value) }
    }

    private companion object {
        const val KEY_LAST_FIRST = "last_first_station"
        const val KEY_LAST_STARTED = "last_run_started_at"
    }
}
