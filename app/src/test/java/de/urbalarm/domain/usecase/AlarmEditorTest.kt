package de.urbalarm.domain.usecase

import de.urbalarm.domain.lock.EditDecision
import de.urbalarm.domain.model.Alarm
import de.urbalarm.fakes.FakeAlarmRepository
import de.urbalarm.fakes.FakeStationRepository
import de.urbalarm.fakes.FixedTimeSource
import de.urbalarm.fakes.stations
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class AlarmEditorTest {

    private val berlin = ZoneId.of("Europe/Berlin")
    private val inLock = ZonedDateTime.of(2026, 12, 6, 23, 0, 0, 0, berlin)
    private val stored = Alarm(id = 1, time = LocalTime.of(6, 30), lockWindowHours = 8)

    private fun editor(alarms: FakeAlarmRepository, stationNames: List<String> = listOf("Bad", "Küche")) =
        AlarmEditor(alarms, FakeStationRepository(stations(*stationNames.toTypedArray())), FixedTimeSource(inLock))

    @Test
    fun `new alarm needs at least two stations`() = runTest {
        val alarms = FakeAlarmRepository()
        val result = editor(alarms, listOf("Bad")).save(Alarm(time = LocalTime.of(7, 0)))
        assertEquals(AlarmEditor.Result.NotEnoughStations, result)
    }

    @Test
    fun `new alarm can always be created, even during another lock`() = runTest {
        val alarms = FakeAlarmRepository(listOf(stored))
        val result = editor(alarms).save(Alarm(time = LocalTime.of(5, 0)))
        assertEquals(AlarmEditor.Result.Saved(2), result)
    }

    @Test
    fun `locked alarm cannot be deleted or switched off`() = runTest {
        val alarms = FakeAlarmRepository(listOf(stored))
        val editor = editor(alarms)
        assertEquals(AlarmEditor.Result.Rejected(EditDecision.Reason.Disabled), editor.delete(1))
        assertEquals(AlarmEditor.Result.Rejected(EditDecision.Reason.Disabled), editor.setEnabled(1, false))
        assertNotNull(alarms.getAlarm(1))
    }

    @Test
    fun `alarm outside its lock can be deleted`() = runTest {
        val alarms = FakeAlarmRepository(listOf(stored.copy(lockWindowHours = 2)))
        assertEquals(AlarmEditor.Result.Deleted, editor(alarms).delete(1))
        assertNull(alarms.getAlarm(1))
    }
}
