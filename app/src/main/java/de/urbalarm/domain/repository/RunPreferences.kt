package de.urbalarm.domain.repository

// Kleine Merkwerte zwischen zwei Weckvorgängen, lesbar auch vor dem ersten Entsperren.
interface RunPreferences {
    fun lastFirstStation(): String?
    fun setLastFirstStation(stationId: String)

    // Wann zuletzt ein Termin erledigt wurde, also gestartet oder bewusst ausgelassen (Standort).
    // Wächter und Neustart-Nachholen starten dadurch nichts doppelt.
    fun lastAlarmHandledAtMillis(): Long
    fun setLastAlarmHandledAtMillis(value: Long)
}
