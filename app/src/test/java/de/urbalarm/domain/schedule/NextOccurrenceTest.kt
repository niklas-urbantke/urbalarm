package de.urbalarm.domain.schedule

import de.urbalarm.domain.model.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class NextOccurrenceTest {

    private val berlin = ZoneId.of("Europe/Berlin")

    // Sonntag, 6. Dezember 2026, 22:00
    private val sundayEvening = ZonedDateTime.of(2026, 12, 6, 22, 0, 0, 0, berlin)

    @Test
    fun `one-shot alarm later today rings today`() {
        val alarm = Alarm(time = LocalTime.of(23, 30))
        assertEquals(sundayEvening.withHour(23).withMinute(30), NextOccurrence.of(alarm, sundayEvening))
    }

    @Test
    fun `one-shot alarm earlier than now rings tomorrow`() {
        val alarm = Alarm(time = LocalTime.of(6, 30))
        assertEquals(ZonedDateTime.of(2026, 12, 7, 6, 30, 0, 0, berlin), NextOccurrence.of(alarm, sundayEvening))
    }

    @Test
    fun `weekday alarm skips the weekend`() {
        val saturdayMorning = ZonedDateTime.of(2026, 12, 5, 8, 0, 0, 0, berlin)
        val alarm = Alarm(time = LocalTime.of(6, 30), days = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY))
        assertEquals(ZonedDateTime.of(2026, 12, 7, 6, 30, 0, 0, berlin), NextOccurrence.of(alarm, saturdayMorning))
    }

    @Test
    fun `exact current minute counts as past`() {
        val now = ZonedDateTime.of(2026, 12, 7, 6, 30, 0, 0, berlin)
        val alarm = Alarm(time = LocalTime.of(6, 30), days = setOf(DayOfWeek.MONDAY))
        assertEquals(now.plusWeeks(1), NextOccurrence.of(alarm, now))
    }

    @Test
    fun `alarm in the spring-forward gap is moved behind it`() {
        // 29. März 2026: 02:00 bis 03:00 gibt es in Berlin nicht
        val now = ZonedDateTime.of(2026, 3, 28, 23, 0, 0, 0, berlin)
        val alarm = Alarm(time = LocalTime.of(2, 30))
        assertEquals(LocalTime.of(3, 30), NextOccurrence.of(alarm, now)?.toLocalTime())
    }

    @Test
    fun `disabled alarm never rings`() {
        assertNull(NextOccurrence.of(Alarm(time = LocalTime.of(6, 30), isEnabled = false), sundayEvening))
    }

    @Test
    fun `earliest picks the soonest alarm`() {
        val early = Alarm(id = 1, time = LocalTime.of(5, 0))
        val late = Alarm(id = 2, time = LocalTime.of(7, 0))
        assertEquals(early, NextOccurrence.earliest(listOf(late, early), sundayEvening)?.first)
    }
}
