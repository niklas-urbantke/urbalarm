package de.urbalarm.data.repository

import de.urbalarm.data.db.AlarmDao
import de.urbalarm.data.db.toDomain
import de.urbalarm.data.db.toEntity
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.repository.AlarmRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomAlarmRepository @Inject constructor(private val dao: AlarmDao) : AlarmRepository {

    override fun observeAlarms(): Flow<List<Alarm>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAlarms(): List<Alarm> = dao.getAll().map { it.toDomain() }

    override suspend fun getAlarm(id: Long): Alarm? = dao.get(id)?.toDomain()

    // Upsert liefert bei einem Update -1, dann bleibt die bekannte id gültig
    override suspend fun save(alarm: Alarm): Long {
        val rowId = dao.upsert(alarm.toEntity())
        return if (alarm.isNew) rowId else alarm.id
    }

    override suspend fun delete(id: Long) = dao.delete(id)

    override suspend fun replaceAll(alarms: List<Alarm>) = dao.replaceAll(alarms.map { it.copy(id = Alarm.NEW_ID).toEntity() })
}
