package de.urbalarm.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.security.SecretGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

class DataStoreMasterCodeRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val secretGenerator: SecretGenerator,
) : MasterCodeRepository {

    override fun observeMasterCode(): Flow<MasterCode> =
        dataStore.data
            .onStart { ensureExists() }
            .mapNotNull { prefs -> prefs[KEY_SECRET]?.let(::MasterCode) }

    override suspend fun getMasterCode(): MasterCode {
        ensureExists()
        return observeMasterCode().first()
    }

    override suspend fun regenerate() {
        dataStore.edit { it[KEY_SECRET] = secretGenerator.newSecret() }
    }

    override suspend fun setSecret(secret: String) {
        dataStore.edit { it[KEY_SECRET] = secret }
    }

    private suspend fun ensureExists() {
        dataStore.edit { prefs ->
            if (prefs[KEY_SECRET] == null) prefs[KEY_SECRET] = secretGenerator.newSecret()
        }
    }

    private companion object {
        val KEY_SECRET = stringPreferencesKey("master_code_secret")
    }
}
