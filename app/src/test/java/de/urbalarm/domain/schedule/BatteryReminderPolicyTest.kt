package de.urbalarm.domain.schedule

import de.urbalarm.domain.model.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class BatteryReminderPolicyTest {

    private val berlin = ZoneId.of("Europe/Berlin")
    private val evening = ZonedDateTime.of(2026, 12, 6, 18, 0, 0, 0, berlin)

    @Test
    fun `reminder comes at the start of the lock window`() {
        val alarm = Alarm(id = 1, time = LocalTime.of(6, 30), lockWindowHours = 10)
        assertEquals(ZonedDateTime.of(2026, 12, 6, 20, 30, 0, 0, berlin), BatteryReminderPolicy.reminderTime(listOf(alarm), evening))
    }

    @Test
    fun `short lock windows still get eight hours lead`() {
        val alarm = Alarm(id = 1, time = LocalTime.of(6, 30), lockWindowHours = 2)
        assertEquals(ZonedDateTime.of(2026, 12, 6, 22, 30, 0, 0, berlin), BatteryReminderPolicy.reminderTime(listOf(alarm), evening))
    }

    @Test
    fun `no alarm or reminder time already passed means no reminder`() {
        assertNull(BatteryReminderPolicy.reminderTime(emptyList(), evening))
        val soon = Alarm(id = 1, time = LocalTime.of(20, 0))
        assertNull(BatteryReminderPolicy.reminderTime(listOf(soon), evening))
    }

    @Test
    fun `warn only when low and not charging`() {
        assertTrue(BatteryReminderPolicy.shouldWarn(25, isCharging = false))
        assertFalse(BatteryReminderPolicy.shouldWarn(25, isCharging = true))
        assertFalse(BatteryReminderPolicy.shouldWarn(30, isCharging = false))
    }
}
