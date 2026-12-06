package de.urbalarm.domain.repository

import de.urbalarm.domain.location.HomeLocation
import kotlinx.coroutines.flow.Flow

interface HomeLocationRepository {
    fun observe(): Flow<HomeLocation?>
    suspend fun get(): HomeLocation?
    suspend fun set(home: HomeLocation)
    suspend fun clear()
}
