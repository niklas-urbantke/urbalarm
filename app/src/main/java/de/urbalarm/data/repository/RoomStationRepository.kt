package de.urbalarm.data.repository

import de.urbalarm.data.db.StationDao
import de.urbalarm.data.db.StationEntity
import de.urbalarm.data.db.toDomain
import de.urbalarm.data.db.toEntity
import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.security.SecretGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class RoomStationRepository @Inject constructor(
    private val dao: StationDao,
    private val secretGenerator: SecretGenerator,
) : StationRepository {

    override fun observeStations(): Flow<List<Station>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getStations(): List<Station> = dao.getAll().map { it.toDomain() }

    override suspend fun addStation(name: String): Station {
        val entity = StationEntity(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            secret = secretGenerator.newSecret(),
            createdAtMillis = System.currentTimeMillis(),
        )
        dao.insert(entity)
        return entity.toDomain()
    }

    override suspend fun renameStation(id: String, name: String) = dao.rename(id, name.trim())

    override suspend fun regenerateSecret(id: String) = dao.updateSecret(id, secretGenerator.newSecret())

    override suspend fun deleteStation(id: String) = dao.delete(id)

    override suspend fun setNeverFirst(id: String, neverFirst: Boolean) = dao.setNeverFirst(id, neverFirst)

    override suspend fun restoreStation(station: Station) = dao.upsert(station.toEntity())

    override suspend fun replaceAll(stations: List<Station>) = dao.replaceAll(stations.map { it.toEntity() })
}
