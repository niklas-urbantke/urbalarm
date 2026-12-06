package de.urbalarm.data.repository

import de.urbalarm.data.db.CalibrationDao
import de.urbalarm.data.db.CalibrationEntity
import de.urbalarm.data.db.toMeasurement
import de.urbalarm.scanner.liveness.CalibrationStore
import de.urbalarm.scanner.liveness.LivenessMeasurement
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomCalibrationStore @Inject constructor(
    private val dao: CalibrationDao,
) : CalibrationStore {

    override fun observeAll(): Flow<Map<String, LivenessMeasurement>> =
        dao.observeAll().map { list -> list.associate { it.codeKey to it.toMeasurement() } }

    override suspend fun save(key: String, measurement: LivenessMeasurement) = dao.upsert(entity(key, measurement))

    override suspend fun replaceAll(calibrations: Map<String, LivenessMeasurement>) =
        dao.replaceAll(calibrations.map { (key, measurement) -> entity(key, measurement) })

    private fun entity(key: String, measurement: LivenessMeasurement) = CalibrationEntity(
        codeKey = key,
        lightGain = measurement.lightGain,
        darkGain = measurement.darkGain,
        texture = measurement.texture,
        measuredAtMillis = System.currentTimeMillis(),
    )

    override suspend fun delete(key: String) = dao.delete(key)
}
