package de.urbalarm.data.repository

import de.urbalarm.data.db.MorningRecordDao
import de.urbalarm.data.db.toDomain
import de.urbalarm.data.db.toEntity
import de.urbalarm.domain.repository.MorningRepository
import de.urbalarm.domain.stats.MorningRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomMorningRepository @Inject constructor(private val dao: MorningRecordDao) : MorningRepository {
    override fun observeAll(): Flow<List<MorningRecord>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override suspend fun add(record: MorningRecord) = dao.insert(record.toEntity())
}
