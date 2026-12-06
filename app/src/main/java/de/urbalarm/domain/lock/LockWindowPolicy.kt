package de.urbalarm.domain.lock

import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.schedule.NextOccurrence
import java.time.Duration
import java.time.ZonedDateTime

// Regeln der Sperrfrist: In den Stunden vor dem Klingeln darf man es sich nur schwerer machen,
// nie leichter. Erlaubt sind neue Alarme und früheres Klingeln. Gesperrt sind Löschen,
// Deaktivieren, späteres Klingeln und alles, was die Sperrfrist selbst verkürzt.
object LockWindowPolicy {

    fun lockStart(alarm: Alarm, now: ZonedDateTime): ZonedDateTime? =
        NextOccurrence.of(alarm, now)?.minusHours(alarm.lockWindowHours.toLong())

    fun isLocked(alarm: Alarm, now: ZonedDateTime): Boolean {
        if (!alarm.isEnabled || alarm.lockWindowHours <= 0) return false
        val start = lockStart(alarm, now) ?: return false
        return !now.isBefore(start)
    }

    fun anyLocked(alarms: List<Alarm>, now: ZonedDateTime): Boolean = alarms.any { isLocked(it, now) }

    fun canDelete(alarm: Alarm, now: ZonedDateTime): Boolean = !isLocked(alarm, now)

    fun canDisable(alarm: Alarm, now: ZonedDateTime): Boolean = !isLocked(alarm, now)

    fun validateEdit(old: Alarm, new: Alarm, now: ZonedDateTime): EditDecision {
        if (!isLocked(old, now)) return EditDecision.Allowed
        if (!new.isEnabled) return EditDecision.Rejected(EditDecision.Reason.Disabled)
        if (new.lockWindowHours < old.lockWindowHours) return EditDecision.Rejected(EditDecision.Reason.LockWindowShortened)

        val oldNext = NextOccurrence.of(old, now) ?: return EditDecision.Allowed
        val newNext = NextOccurrence.of(new, now) ?: return EditDecision.Rejected(EditDecision.Reason.Later)
        // Wiederholungstage dürfen sich ändern, solange der anstehende Termin nicht später wird
        return if (newNext.isAfter(oldNext)) EditDecision.Rejected(EditDecision.Reason.Later) else EditDecision.Allowed
    }

    // Orte löschen oder neu erzeugen würde den Alarm leichter machen, deshalb gesperrt, sobald
    // irgendein Alarm in seiner Sperrfrist ist.
    fun canChangeStations(alarms: List<Alarm>, now: ZonedDateTime): Boolean = !anyLocked(alarms, now)

    // Wie lange es noch bis zum Ende der Sperre dauert (= bis zum Klingeln)
    fun remainingLock(alarm: Alarm, now: ZonedDateTime): Duration? {
        if (!isLocked(alarm, now)) return null
        return NextOccurrence.of(alarm, now)?.let { Duration.between(now, it) }
    }
}

sealed interface EditDecision {
    data object Allowed : EditDecision
    data class Rejected(val reason: Reason) : EditDecision

    enum class Reason { Later, Disabled, LockWindowShortened }
}
