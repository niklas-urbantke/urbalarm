package de.urbalarm.domain.repository

import de.urbalarm.domain.model.MasterCode
import kotlinx.coroutines.flow.Flow

interface MasterCodeRepository {
    // Legt beim ersten Zugriff automatisch einen Master-Code an.
    fun observeMasterCode(): Flow<MasterCode>
    suspend fun getMasterCode(): MasterCode
    suspend fun regenerate()

    // Eigener Text statt Zufallsgeheimnis. Der Aufrufer prüft vorher MasterCodeRules.
    suspend fun setSecret(secret: String)
}
