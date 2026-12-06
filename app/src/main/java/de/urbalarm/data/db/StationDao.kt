package de.urbalarm.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StationDao {

    @Query("SELECT * FROM stations ORDER BY created_at")
    fun observeAll(): Flow<List<StationEntity>>

    @Query("SELECT * FROM stations ORDER BY created_at")
    suspend fun getAll(): List<StationEntity>

    @Insert
    suspend fun insert(station: StationEntity)

    @Query("UPDATE stations SET name = :name WHERE id = :id")
    suspend fun rename(id: String, name: String)

    @Query("UPDATE stations SET secret = :secret WHERE id = :id")
    suspend fun updateSecret(id: String, secret: String)

    @Query("UPDATE stations SET never_first = :neverFirst WHERE id = :id")
    suspend fun setNeverFirst(id: String, neverFirst: Boolean)

    @Query("DELETE FROM stations WHERE id = :id")
    suspend fun delete(id: String)

    @Upsert
    suspend fun upsert(station: StationEntity)

    @Query("DELETE FROM stations")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(stations: List<StationEntity>) {
        deleteAll()
        stations.forEach { insert(it) }
    }
}
