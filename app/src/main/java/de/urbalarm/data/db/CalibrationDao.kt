package de.urbalarm.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CalibrationDao {

    @Query("SELECT * FROM liveness_calibrations")
    fun observeAll(): Flow<List<CalibrationEntity>>

    @Upsert
    suspend fun upsert(entity: CalibrationEntity)

    @Query("DELETE FROM liveness_calibrations WHERE code_key = :key")
    suspend fun delete(key: String)

    @Query("DELETE FROM liveness_calibrations")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(entities: List<CalibrationEntity>) {
        deleteAll()
        entities.forEach { upsert(it) }
    }
}
