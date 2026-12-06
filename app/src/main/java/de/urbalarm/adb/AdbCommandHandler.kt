package de.urbalarm.adb

import de.urbalarm.alarm.RingingController
import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.model.MasterCodeRules
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.HomeLocationRepository
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.schedule.NextOccurrence
import de.urbalarm.domain.time.TimeSource
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// Führt ADB-Befehle aus. Geht absichtlich an der Sperrfrist vorbei: Wer per ADB zugreift, sitzt
// am eigenen Rechner und braucht den Notausgang. Ausgabe als einfacher Text für das Terminal.
class AdbCommandHandler @Inject constructor(
    private val alarms: AlarmRepository,
    private val masterCode: MasterCodeRepository,
    private val home: HomeLocationRepository,
    private val controller: RingingController,
    private val time: TimeSource,
) {

    suspend fun execute(command: AdbCommand): String = when (command) {
        AdbCommand.Help -> HELP
        AdbCommand.Status -> status()
        AdbCommand.ListAlarms -> listAlarms()
        is AdbCommand.Add -> "Angelegt: ${describe(alarms.getAlarm(alarms.save(Alarm(time = command.time, days = command.days)))!!)}"
        is AdbCommand.SetTime -> update(command.id) { it.copy(time = command.time, days = command.days ?: it.days) }
        is AdbCommand.Enable -> update(command.id) { it.copy(isEnabled = true) }
        is AdbCommand.Disable -> update(command.id) { it.copy(isEnabled = false) }
        is AdbCommand.Delete -> if (alarms.getAlarm(command.id) == null) notFound(command.id) else {
            alarms.delete(command.id)
            "Alarm #${command.id} gelöscht"
        }
        AdbCommand.StopActive -> if (controller.stopActive()) "Laufender Alarm beendet" else "Es läuft kein Alarm"
        is AdbCommand.MasterText -> setMasterText(command.text)
        AdbCommand.HomeClear -> {
            home.clear()
            "Zuhause entfernt, die Standortprüfung ist aus"
        }
        is AdbCommand.Invalid -> "Fehler: ${command.reason}\n\n$HELP"
    }

    private suspend fun status(): String {
        val run = controller.activeRun.value
        val runText = when {
            run == null || run.isFinished -> "Kein laufender Alarm"
            else -> "Laufender Alarm #${run.alarmId}${if (run.isTrial) " (Probealarm)" else ""}: Phase ${run.phase::class.simpleName}, " +
                "Ort ${run.scannedCount + 1} von ${run.totalCount}"
        }
        val now = time.now()
        val locked = alarms.getAlarms().filter { LockWindowPolicy.isLocked(it, now) }.map { "#${it.id}" }
        val lockText = if (locked.isEmpty()) "Keine Sperrfrist aktiv" else "Sperrfrist aktiv für ${locked.joinToString()}"
        return "$runText\n$lockText"
    }

    private suspend fun listAlarms(): String {
        val list = alarms.getAlarms()
        return if (list.isEmpty()) "Keine Alarme" else list.joinToString("\n", transform = ::describe)
    }

    private suspend fun update(id: Long, transform: (Alarm) -> Alarm): String {
        val alarm = alarms.getAlarm(id) ?: return notFound(id)
        alarms.save(transform(alarm))
        return "Geändert: ${describe(alarms.getAlarm(id)!!)}"
    }

    private suspend fun setMasterText(text: String): String {
        if (!MasterCodeRules.isValid(text)) return "Fehler: mindestens ${MasterCodeRules.MIN_LENGTH} Zeichen, keine Zeilenumbrüche"
        masterCode.setSecret(MasterCodeRules.normalize(text))
        // Den Text bewusst nicht zurückgeben, er soll nicht im Terminal-Verlauf landen
        return "Master-Text gesetzt. Neu drucken nicht vergessen."
    }

    private fun describe(alarm: Alarm): String {
        val now = time.now()
        val days = if (alarm.days.isEmpty()) "einmalig" else alarm.days.sorted().joinToString(",") { DAY_LABELS.getValue(it) }
        val state = if (alarm.isEnabled) "aktiv" else "aus"
        val next = NextOccurrence.of(alarm, now)?.format(NEXT_FORMAT) ?: "kein Termin"
        val lock = if (LockWindowPolicy.isLocked(alarm, now)) ", gesperrt" else ""
        return "#${alarm.id} ${alarm.time} $days, $state, Sperrfrist ${alarm.lockWindowHours} h, nächster Termin $next$lock"
    }

    private fun notFound(id: Long) = "Fehler: Alarm #$id gibt es nicht"

    private companion object {
        val NEXT_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM. HH:mm")
        val DAY_LABELS = mapOf(
            DayOfWeek.MONDAY to "mo", DayOfWeek.TUESDAY to "di", DayOfWeek.WEDNESDAY to "mi", DayOfWeek.THURSDAY to "do",
            DayOfWeek.FRIDAY to "fr", DayOfWeek.SATURDAY to "sa", DayOfWeek.SUNDAY to "so",
        )
        val HELP = """
            urbalarm ADB-Befehle:
              status                         laufender Alarm und Sperrfristen
              list                           alle Alarme
              add HH:MM [mo,di,...|once]     Alarm anlegen
              set ID HH:MM [mo,di,...|once]  Uhrzeit (und Tage) ändern
              enable ID | disable ID         Alarm ein- oder ausschalten
              delete ID                      Alarm löschen
              stop-active                    laufenden Alarm beenden (zählt als Notausgang)
              master-text TEXT               eigenen Master-Text setzen
              home-clear                     Zuhause entfernen, Standortprüfung aus
        """.trimIndent()
    }
}
