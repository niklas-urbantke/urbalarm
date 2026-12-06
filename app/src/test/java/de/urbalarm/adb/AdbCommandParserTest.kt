package de.urbalarm.adb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime

class AdbCommandParserTest {

    @Test
    fun `simple commands`() {
        assertEquals(AdbCommand.Status, AdbCommandParser.parse("status", null))
        assertEquals(AdbCommand.ListAlarms, AdbCommandParser.parse("list", ""))
        assertEquals(AdbCommand.StopActive, AdbCommandParser.parse("stop-active", null))
        assertEquals(AdbCommand.Delete(3), AdbCommandParser.parse("delete", "3"))
    }

    @Test
    fun `add with german day names`() {
        assertEquals(
            AdbCommand.Add(LocalTime.of(6, 30), setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)),
            AdbCommandParser.parse("add", "06:30 mo,fr"),
        )
        assertEquals(AdbCommand.Add(LocalTime.of(7, 5), emptySet()), AdbCommandParser.parse("add", "7:05"))
    }

    @Test
    fun `set keeps days when none are given`() {
        assertEquals(AdbCommand.SetTime(2, LocalTime.of(5, 45), null), AdbCommandParser.parse("set", "2 05:45"))
        assertEquals(AdbCommand.SetTime(2, LocalTime.of(5, 45), setOf(DayOfWeek.SUNDAY)), AdbCommandParser.parse("set", "2 05:45 sun"))
    }

    @Test
    fun `master text keeps spaces and punctuation`() {
        assertEquals(AdbCommand.MasterText("it's a long:text"), AdbCommandParser.parse("master-text", " it's a long:text "))
    }

    @Test
    fun `broken input is reported, not guessed`() {
        listOf(
            "add" to "25:00",
            "add" to "06:30 xx",
            "set" to "abc 06:00",
            "enable" to null,
            "master-text" to "  ",
            "reboot" to null,
        ).forEach { (method, arg) ->
            assertTrue("$method $arg", AdbCommandParser.parse(method, arg) is AdbCommand.Invalid)
        }
    }
}
