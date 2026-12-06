package de.urbalarm.domain.wake

import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.schedule.NextOccurrence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.random.Random

class EarlyWakeTest {

    private val berlin = ZoneId.of("Europe/Berlin")
    private val workdays = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
    private val alarm = Alarm(id = 1, time = LocalTime.of(6, 30), days = workdays)

    // Montag, 7. Dezember 2026
    private fun monday(hour: Int, minute: Int) = ZonedDateTime.of(2026, 12, 7, hour, minute, 0, 0, berlin)

    @Test
    fun `skip is only possible in the hour before the alarm`() {
        assertFalse(EarlyWakePolicy.canSkip(alarm, monday(5, 29)))
        assertTrue(EarlyWakePolicy.canSkip(alarm, monday(5, 30)))
        assertTrue(EarlyWakePolicy.canSkip(alarm, monday(6, 29)))
    }

    @Test
    fun `repeating alarm loses only todays occurrence`() {
        val skipped = EarlyWakePolicy.skipped(alarm, monday(6, 0))!!
        assertEquals(ZonedDateTime.of(2026, 12, 8, 6, 30, 0, 0, berlin), NextOccurrence.of(skipped, monday(6, 0)))
        assertTrue(skipped.isEnabled)
    }

    @Test
    fun `one-shot alarm is switched off`() {
        val once = alarm.copy(days = emptySet())
        assertFalse(EarlyWakePolicy.skipped(once, monday(6, 0))!!.isEnabled)
    }

    @Test
    fun `outside the window nothing changes`() {
        assertNull(EarlyWakePolicy.skipped(alarm, monday(4, 0)))
    }

    @Test
    fun `proof ignores spaces but not case`() {
        val proof = AwakeProof("AbCdE#+-*?")
        assertTrue(proof.matches("AbCdE #+-*?"))
        assertFalse(proof.matches("abcde#+-*?"))
        assertEquals("AbCdE #+-*?", proof.grouped)
    }

    @Test
    fun `generated proof has forty unambiguous characters`() {
        val proof = AwakeProof.generate(Random(5))
        assertEquals(40, proof.characters.length)
        assertTrue(proof.characters.none { it in "0O1lI" })
    }

    @Test
    fun `phrase is accepted with any case and surrounding spaces`() {
        assertTrue(AwakeProof.phraseMatches("  i am awake "))
        assertFalse(AwakeProof.phraseMatches("I AM AWAK"))
    }
}
