package de.urbalarm.domain.repository

import de.urbalarm.domain.model.Alarm
import kotlinx.coroutines.flow.Flow

// Reine Datenhaltung ohne Sperrfrist-Prüfung. Die Regeln setzt AlarmEditor durch, nur die
// ADB-Schnittstelle greift bewusst direkt hierauf zu.
interface AlarmRepository {
    fun observeAlarms(): Flow<List<Alarm>>
    suspend fun getAlarms(): List<Alarm>
    suspend fun getAlarm(id: Long): Alarm?
    suspend fun save(alarm: Alarm): Long
    suspend fun delete(id: Long)

    // Für das Wiederherstellen eines Backups: alles ersetzen, ids werden neu vergeben
    suspend fun replaceAll(alarms: List<Alarm>)
}
