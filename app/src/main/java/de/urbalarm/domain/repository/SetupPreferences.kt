package de.urbalarm.domain.repository

import kotlinx.coroutines.flow.Flow

interface SetupPreferences {
    // Wurde der Einrichtungsassistent einmal abgeschlossen? Sonst erscheint er beim Start.
    fun observeCompleted(): Flow<Boolean>
    suspend fun setCompleted()
}
