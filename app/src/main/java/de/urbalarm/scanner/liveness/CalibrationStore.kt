package de.urbalarm.scanner.liveness

import kotlinx.coroutines.flow.Flow

// Referenzwerte pro gedrucktem Code. Schlüssel ist die Orts-id bzw. MASTER_KEY für den Master-Code.
interface CalibrationStore {
    fun observeAll(): Flow<Map<String, LivenessMeasurement>>
    suspend fun save(key: String, measurement: LivenessMeasurement)
    suspend fun delete(key: String)
    suspend fun replaceAll(calibrations: Map<String, LivenessMeasurement>)

    companion object {
        const val MASTER_KEY = "master"
    }
}
