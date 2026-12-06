package de.urbalarm.domain.schedule

import java.time.Duration

// Regeln für den Wächter-Alarm. Er zählt nach der Zeit seit dem Booten statt nach der Uhrzeit
// und fängt so zwei Fälle ab: Die App ist zur Weckzeit nicht angesprungen, oder jemand hat die
// Uhr zurückgestellt, damit der normale Alarm später kommt.
object WatchdogPolicy {

    val DELAY: Duration = Duration.ofSeconds(90)

    // Nach so langer Zeit gilt ein gestarteter Vorgang als zu diesem Termin gehörig
    private val START_TOLERANCE: Duration = Duration.ofMinutes(5)

    // Auslösezeitpunkt auf der Uhr seit dem Booten
    fun elapsedTrigger(alarmAtWallMillis: Long, nowWallMillis: Long, nowElapsedMillis: Long): Long =
        nowElapsedMillis + (alarmAtWallMillis - nowWallMillis).coerceAtLeast(0) + DELAY.toMillis()

    fun shouldStart(hasUnfinishedRun: Boolean, lastAlarmHandledAtMillis: Long, expectedAtWallMillis: Long): Boolean =
        !hasUnfinishedRun && lastAlarmHandledAtMillis < expectedAtWallMillis - START_TOLERANCE.toMillis()
}
