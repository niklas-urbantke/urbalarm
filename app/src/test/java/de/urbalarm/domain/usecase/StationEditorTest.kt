package de.urbalarm.domain.usecase

import de.urbalarm.domain.model.Alarm
import de.urbalarm.fakes.FakeAlarmRepository
import de.urbalarm.fakes.FakeStationRepository
import de.urbalarm.fakes.FixedTimeSource
import de.urbalarm.fakes.stations
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class StationEditorTest {

    private val berlin = ZoneId.of("Europe/Berlin")
    private val inLock = ZonedDateTime.of(2026, 12, 6, 23, 0, 0, 0, berlin)
    private val beforeLock = ZonedDateTime.of(2026, 12, 6, 12, 0, 0, 0, berlin)
    private val alarm = Alarm(id = 1, time = LocalTime.of(6, 30), lockWindowHours = 8)

    @Test
    fun `stations are frozen during a lock`() = runTest {
        val stationRepo = FakeStationRepository(stations("Bad", "Küche", "Balkon"))
        val editor = StationEditor(stationRepo, FakeAlarmRepository(listOf(alarm)), FixedTimeSource(inLock))
        assertEquals(StationEditor.Result.Locked, editor.delete("Bad"))
        assertEquals(StationEditor.Result.Locked, editor.regenerate("Bad"))
        assertEquals(3, stationRepo.getStations().size)
    }

    @Test
    fun `active alarm keeps at least two stations`() = runTest {
        val stationRepo = FakeStationRepository(stations("Bad", "Küche"))
        val editor = StationEditor(stationRepo, FakeAlarmRepository(listOf(alarm)), FixedTimeSource(beforeLock))
        assertEquals(StationEditor.Result.WouldLeaveTooFew, editor.delete("Bad"))
    }

    @Test
    fun `outside a lock stations can be changed`() = runTest {
        val stationRepo = FakeStationRepository(stations("Bad", "Küche", "Balkon"))
        val editor = StationEditor(stationRepo, FakeAlarmRepository(listOf(alarm)), FixedTimeSource(beforeLock))
        assertEquals(StationEditor.Result.Done, editor.regenerate("Bad"))
        assertEquals(StationEditor.Result.Done, editor.delete("Bad"))
        assertEquals(listOf("Bad"), stationRepo.regenerated)
    }
}
