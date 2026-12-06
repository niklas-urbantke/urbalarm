package de.urbalarm.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import de.urbalarm.domain.repository.SetupPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DataStoreSetupPreferences @Inject constructor(private val dataStore: DataStore<Preferences>) : SetupPreferences {

    override fun observeCompleted(): Flow<Boolean> = dataStore.data.map { it[KEY_COMPLETED] == true }

    override suspend fun setCompleted() {
        dataStore.edit { it[KEY_COMPLETED] = true }
    }

    private companion object {
        val KEY_COMPLETED = booleanPreferencesKey("setup_completed")
    }
}
