package de.urbalarm.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MorningRecordDao {

    @Query("SELECT * FROM morning_records ORDER BY started_at DESC")
    fun observeAll(): Flow<List<MorningRecordEntity>>

    @Insert
    suspend fun insert(entity: MorningRecordEntity)
}
