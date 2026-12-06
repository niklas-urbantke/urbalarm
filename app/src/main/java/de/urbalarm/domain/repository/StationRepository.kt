package de.urbalarm.domain.repository

import de.urbalarm.domain.model.Station
import kotlinx.coroutines.flow.Flow

interface StationRepository {
    fun observeStations(): Flow<List<Station>>
    suspend fun getStations(): List<Station>
    suspend fun addStation(name: String): Station
    suspend fun renameStation(id: String, name: String)

    // Erzeugt ein neues Geheimnis, der alte Ausdruck ist danach wertlos.
    suspend fun regenerateSecret(id: String)
    suspend fun deleteStation(id: String)
    suspend fun setNeverFirst(id: String, neverFirst: Boolean)
}
