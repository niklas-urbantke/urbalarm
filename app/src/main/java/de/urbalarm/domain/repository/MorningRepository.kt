package de.urbalarm.domain.repository

import de.urbalarm.domain.stats.MorningRecord
import kotlinx.coroutines.flow.Flow

interface MorningRepository {
    // Neueste zuerst
    fun observeAll(): Flow<List<MorningRecord>>
    suspend fun add(record: MorningRecord)
}
