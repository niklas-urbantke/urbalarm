package de.urbalarm.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import de.urbalarm.domain.location.GeoPoint
import de.urbalarm.domain.location.HomeLocation
import de.urbalarm.domain.repository.HomeLocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DataStoreHomeLocationRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : HomeLocationRepository {

    override fun observe(): Flow<HomeLocation?> = dataStore.data.map { prefs ->
        val lat = prefs[KEY_LAT] ?: return@map null
        val lon = prefs[KEY_LON] ?: return@map null
        HomeLocation(
            point = GeoPoint(lat, lon),
            label = prefs[KEY_LABEL].orEmpty(),
            radiusMeters = prefs[KEY_RADIUS] ?: HomeLocation.DEFAULT_RADIUS_METERS,
        )
    }

    override suspend fun get(): HomeLocation? = observe().first()

    override suspend fun set(home: HomeLocation) {
        dataStore.edit {
            it[KEY_LAT] = home.point.latitude
            it[KEY_LON] = home.point.longitude
            it[KEY_LABEL] = home.label
            it[KEY_RADIUS] = home.radiusMeters
        }
    }

    override suspend fun clear() {
        dataStore.edit {
            it.remove(KEY_LAT)
            it.remove(KEY_LON)
            it.remove(KEY_LABEL)
            it.remove(KEY_RADIUS)
        }
    }

    private companion object {
        val KEY_LAT = doublePreferencesKey("home_latitude")
        val KEY_LON = doublePreferencesKey("home_longitude")
        val KEY_LABEL = stringPreferencesKey("home_label")
        val KEY_RADIUS = doublePreferencesKey("home_radius")
    }
}
