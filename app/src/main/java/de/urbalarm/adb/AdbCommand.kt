package de.urbalarm.adb

import java.time.DayOfWeek
import java.time.LocalTime

// Befehle der ADB-Schnittstelle. Siehe docs/ADB.md.
sealed interface AdbCommand {
    data object Help : AdbCommand
    data object Status : AdbCommand
    data object ListAlarms : AdbCommand
    data class Add(val time: LocalTime, val days: Set<DayOfWeek>) : AdbCommand
    data class SetTime(val id: Long, val time: LocalTime, val days: Set<DayOfWeek>?) : AdbCommand
    data class Enable(val id: Long) : AdbCommand
    data class Disable(val id: Long) : AdbCommand
    data class Delete(val id: Long) : AdbCommand
    data object StopActive : AdbCommand
    data class MasterText(val text: String) : AdbCommand
    data object HomeClear : AdbCommand
    data class Invalid(val reason: String) : AdbCommand
}

object AdbCommandParser {

    // Kürzel deutsch und englisch, damit beides funktioniert
    private val DAY_NAMES = mapOf(
        "mo" to DayOfWeek.MONDAY, "mon" to DayOfWeek.MONDAY,
        "di" to DayOfWeek.TUESDAY, "tue" to DayOfWeek.TUESDAY,
        "mi" to DayOfWeek.WEDNESDAY, "wed" to DayOfWeek.WEDNESDAY,
        "do" to DayOfWeek.THURSDAY, "thu" to DayOfWeek.THURSDAY,
        "fr" to DayOfWeek.FRIDAY, "fri" to DayOfWeek.FRIDAY,
        "sa" to DayOfWeek.SATURDAY, "sat" to DayOfWeek.SATURDAY,
        "so" to DayOfWeek.SUNDAY, "sun" to DayOfWeek.SUNDAY,
    )

    fun parse(method: String, arg: String?): AdbCommand {
        val tokens = arg?.trim()?.split(Regex("\\s+"))?.filter { it.isNotEmpty() }.orEmpty()
        return when (method.lowercase()) {
            "help" -> AdbCommand.Help
            "status" -> AdbCommand.Status
            "list" -> AdbCommand.ListAlarms
            "add" -> parseAdd(tokens)
            "set" -> parseSet(tokens)
            "enable" -> idCommand(tokens, AdbCommand::Enable)
            "disable" -> idCommand(tokens, AdbCommand::Disable)
            "delete" -> idCommand(tokens, AdbCommand::Delete)
            "stop-active" -> AdbCommand.StopActive
            "master-text" -> if (arg.isNullOrBlank()) AdbCommand.Invalid("Text fehlt") else AdbCommand.MasterText(arg.trim())
            "home-clear" -> AdbCommand.HomeClear
            else -> AdbCommand.Invalid("Unbekannter Befehl: $method")
        }
    }

    private fun parseAdd(tokens: List<String>): AdbCommand {
        val time = tokens.getOrNull(0)?.let(::parseTime) ?: return AdbCommand.Invalid("Uhrzeit fehlt oder ungültig (HH:MM)")
        val days = parseDays(tokens.getOrNull(1)) ?: return AdbCommand.Invalid("Wochentage ungültig")
        return AdbCommand.Add(time, days)
    }

    private fun parseSet(tokens: List<String>): AdbCommand {
        val id = tokens.getOrNull(0)?.toLongOrNull() ?: return AdbCommand.Invalid("Alarm-id fehlt")
        val time = tokens.getOrNull(1)?.let(::parseTime) ?: return AdbCommand.Invalid("Uhrzeit fehlt oder ungültig (HH:MM)")
        val days = if (tokens.size > 2) parseDays(tokens[2]) ?: return AdbCommand.Invalid("Wochentage ungültig") else null
        return AdbCommand.SetTime(id, time, days)
    }

    private fun idCommand(tokens: List<String>, build: (Long) -> AdbCommand): AdbCommand =
        tokens.getOrNull(0)?.toLongOrNull()?.let(build) ?: AdbCommand.Invalid("Alarm-id fehlt")

    private fun parseTime(text: String): LocalTime? {
        val parts = text.split(':')
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: return null
        return if (parts.size == 2 && hour in 0..23 && minute in 0..59) LocalTime.of(hour, minute) else null
    }

    // "once" oder leer = einmalig, sonst kommagetrennt, z. B. "mo,di,mi"
    private fun parseDays(text: String?): Set<DayOfWeek>? {
        if (text == null || text.equals("once", ignoreCase = true)) return emptySet()
        return text.split(',').map { DAY_NAMES[it.trim().lowercase()] ?: return null }.toSet()
    }
}
