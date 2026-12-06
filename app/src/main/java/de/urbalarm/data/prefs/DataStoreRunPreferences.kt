package de.urbalarm.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import de.urbalarm.domain.repository.RunPreferences
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class DataStoreRunPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : RunPreferences {

    override suspend fun lastFirstStation(): String? = dataStore.data.first()[KEY_LAST_FIRST]

    override suspend fun setLastFirstStation(stationId: String) {
        dataStore.edit { it[KEY_LAST_FIRST] = stationId }
    }

    private companion object {
        val KEY_LAST_FIRST = stringPreferencesKey("last_first_station")
    }
}
