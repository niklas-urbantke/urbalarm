package de.urbalarm.domain.repository

// Kleine Merkwerte zwischen zwei Weckvorgängen, lesbar auch vor dem ersten Entsperren.
interface RunPreferences {
    fun lastFirstStation(): String?
    fun setLastFirstStation(stationId: String)

    // Wann zuletzt ein Weckvorgang gestartet wurde, damit der Wächter keinen doppelt startet
    fun lastRunStartedAtMillis(): Long
    fun setLastRunStartedAtMillis(value: Long)
}
