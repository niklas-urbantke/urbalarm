package de.urbalarm.domain.stats

import de.urbalarm.domain.stats.MorningRecord.Outcome
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime

class StreakCalculatorTest {

    private val berlin = ZoneId.of("Europe/Berlin")

    private fun day(dayOfMonth: Int, outcome: Outcome, minutes: Long = 4) = ZonedDateTime.of(2026, 12, dayOfMonth, 6, 30, 0, 0, berlin).toInstant().let {
        MorningRecord(alarmId = 1, startedAt = it, finishedAt = it.plus(Duration.ofMinutes(minutes)), outcome = outcome)
    }

    @Test
    fun `consecutive good mornings form the current streak`() {
        val records = listOf(day(1, Outcome.Completed), day(2, Outcome.EarlyWake), day(3, Outcome.Completed))
        assertEquals(StreakCalculator.Streaks(current = 3, best = 3), StreakCalculator.compute(records, berlin))
    }

    @Test
    fun `emergency exit breaks the streak but keeps the best`() {
        val records = listOf(day(1, Outcome.Completed), day(2, Outcome.Completed), day(3, Outcome.EmergencyExit), day(4, Outcome.Completed))
        assertEquals(StreakCalculator.Streaks(current = 1, best = 2), StreakCalculator.compute(records, berlin))
    }

    @Test
    fun `away days are neutral`() {
        val records = listOf(day(1, Outcome.Completed), day(2, Outcome.Away), day(3, Outcome.Completed))
        assertEquals(StreakCalculator.Streaks(current = 2, best = 2), StreakCalculator.compute(records, berlin))
    }

    @Test
    fun `summary averages only completed mornings`() {
        val records = listOf(day(1, Outcome.Completed, minutes = 4), day(2, Outcome.Completed, minutes = 6), day(3, Outcome.EmergencyExit, minutes = 1))
        val summary = MorningSummary.of(records, StreakCalculator.compute(records, berlin))
        assertEquals(Duration.ofMinutes(5), summary.averageDuration)
        assertEquals(1, summary.emergencyExits)
    }

    @Test
    fun `no records means no streak`() {
        assertEquals(StreakCalculator.Streaks(0, 0), StreakCalculator.compute(emptyList(), berlin))
    }
}
