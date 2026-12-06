package de.urbalarm.domain.lock

import de.urbalarm.domain.model.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class LockWindowPolicyTest {

    private val berlin = ZoneId.of("Europe/Berlin")
    private val alarm = Alarm(id = 1, time = LocalTime.of(6, 30), lockWindowHours = 8)

    // Sperrfrist für 06:30 mit 8 Stunden beginnt um 22:30
    private val beforeLock = ZonedDateTime.of(2026, 12, 6, 22, 0, 0, 0, berlin)
    private val inLock = ZonedDateTime.of(2026, 12, 6, 23, 0, 0, 0, berlin)

    @Test
    fun `lock starts lockWindowHours before ringing`() {
        assertFalse(LockWindowPolicy.isLocked(alarm, beforeLock))
        assertTrue(LockWindowPolicy.isLocked(alarm, inLock))
        assertTrue(LockWindowPolicy.isLocked(alarm, ZonedDateTime.of(2026, 12, 6, 22, 30, 0, 0, berlin)))
    }

    @Test
    fun `everything is allowed before the lock`() {
        assertTrue(LockWindowPolicy.canDelete(alarm, beforeLock))
        assertTrue(LockWindowPolicy.canDisable(alarm, beforeLock))
        val later = alarm.copy(time = LocalTime.of(9, 0))
        assertEquals(EditDecision.Allowed, LockWindowPolicy.validateEdit(alarm, later, beforeLock))
    }

    @Test
    fun `delete and disable are blocked during the lock`() {
        assertFalse(LockWindowPolicy.canDelete(alarm, inLock))
        assertFalse(LockWindowPolicy.canDisable(alarm, inLock))
        assertEquals(
            EditDecision.Rejected(EditDecision.Reason.Disabled),
            LockWindowPolicy.validateEdit(alarm, alarm.copy(isEnabled = false), inLock),
        )
    }

    @Test
    fun `earlier is allowed, later is rejected during the lock`() {
        assertEquals(EditDecision.Allowed, LockWindowPolicy.validateEdit(alarm, alarm.copy(time = LocalTime.of(6, 0)), inLock))
        assertEquals(
            EditDecision.Rejected(EditDecision.Reason.Later),
            LockWindowPolicy.validateEdit(alarm, alarm.copy(time = LocalTime.of(6, 31)), inLock),
        )
    }

    @Test
    fun `shortening the lock window is rejected during the lock`() {
        assertEquals(
            EditDecision.Rejected(EditDecision.Reason.LockWindowShortened),
            LockWindowPolicy.validateEdit(alarm, alarm.copy(lockWindowHours = 1), inLock),
        )
    }

    @Test
    fun `sound and label may change during the lock`() {
        val cosmetic = alarm.copy(label = "Arbeit", soundUri = "content://ton")
        assertEquals(EditDecision.Allowed, LockWindowPolicy.validateEdit(alarm, cosmetic, inLock))
    }

    @Test
    fun `stations are frozen while any alarm is locked`() {
        val other = Alarm(id = 2, time = LocalTime.of(18, 0))
        assertTrue(LockWindowPolicy.canChangeStations(listOf(alarm, other), beforeLock))
        assertFalse(LockWindowPolicy.canChangeStations(listOf(alarm, other), inLock))
    }

    @Test
    fun `zero hour lock window never locks`() {
        assertFalse(LockWindowPolicy.isLocked(alarm.copy(lockWindowHours = 0), inLock))
    }
}
