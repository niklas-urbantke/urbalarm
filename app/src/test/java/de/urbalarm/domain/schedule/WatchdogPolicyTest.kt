package de.urbalarm.domain.schedule

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchdogPolicyTest {

    private val hour = 3_600_000L

    @Test
    fun `watchdog fires ninety seconds after the alarm on the boot clock`() {
        // Alarm in 8 Stunden, seit dem Booten sind 1000 ms vergangen
        assertEquals(1_000 + 8 * hour + 90_000, WatchdogPolicy.elapsedTrigger(10 * hour, 2 * hour, 1_000))
    }

    @Test
    fun `alarm already rang normally, watchdog stays quiet`() {
        val expected = 100 * hour
        assertFalse(WatchdogPolicy.shouldStart(hasUnfinishedRun = false, lastAlarmHandledAtMillis = expected, expectedAtWallMillis = expected))
        assertFalse(WatchdogPolicy.shouldStart(hasUnfinishedRun = true, lastAlarmHandledAtMillis = 0, expectedAtWallMillis = expected))
    }

    @Test
    fun `clock set back or app did not start, watchdog starts the run`() {
        val expected = 100 * hour
        assertTrue(WatchdogPolicy.shouldStart(hasUnfinishedRun = false, lastAlarmHandledAtMillis = expected - 24 * hour, expectedAtWallMillis = expected))
    }
}
