package de.urbalarm.fakes

import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.StationRepository
import de.urbalarm.domain.time.TimeSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import java.time.ZonedDateTime

// Einfache In-Memory-Varianten für Tests der Anwendungsfälle.

class FakeAlarmRepository(initial: List<Alarm> = emptyList()) : AlarmRepository {
    private val state = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observeAlarms(): Flow<List<Alarm>> = state
    override suspend fun getAlarms(): List<Alarm> = state.value
    override suspend fun getAlarm(id: Long): Alarm? = state.value.firstOrNull { it.id == id }
    override suspend fun save(alarm: Alarm): Long {
        val stored = if (alarm.isNew) alarm.copy(id = nextId++) else alarm
        state.value = state.value.filterNot { it.id == stored.id } + stored
        return stored.id
    }
    override suspend fun delete(id: Long) {
        state.value = state.value.filterNot { it.id == id }
    }
    override suspend fun replaceAll(alarms: List<Alarm>) {
        state.value = alarms.mapIndexed { i, alarm -> alarm.copy(id = i + 1L) }
    }
}

class FakeStationRepository(initial: List<Station> = emptyList()) : StationRepository {
    private val state = MutableStateFlow(initial)
    val regenerated = mutableListOf<String>()

    override fun observeStations(): Flow<List<Station>> = state
    override suspend fun getStations(): List<Station> = state.value
    override suspend fun addStation(name: String): Station =
        Station(id = name, name = name, secret = "s", createdAtMillis = 0).also { state.value = state.value + it }
    override suspend fun renameStation(id: String, name: String) {
        state.value = state.value.map { if (it.id == id) it.copy(name = name) else it }
    }
    override suspend fun regenerateSecret(id: String) {
        regenerated += id
    }
    override suspend fun setNeverFirst(id: String, neverFirst: Boolean) {
        state.value = state.value.map { if (it.id == id) it.copy(neverFirst = neverFirst) else it }
    }
    override suspend fun deleteStation(id: String) {
        state.value = state.value.filterNot { it.id == id }
    }
    override suspend fun restoreStation(station: Station) {
        state.value = state.value.filterNot { it.id == station.id } + station
    }
    override suspend fun replaceAll(stations: List<Station>) {
        state.value = stations
    }
}

class FixedTimeSource(var current: ZonedDateTime) : TimeSource {
    override fun now(): ZonedDateTime = current
    override fun ticks(): Flow<ZonedDateTime> = flowOf(current)
}

fun stations(vararg names: String) = names.map { Station(id = it, name = it, secret = "s", createdAtMillis = 0) }
