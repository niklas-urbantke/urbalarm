package de.urbalarm.domain.repository

// Kleine Merkwerte zwischen zwei Weckvorgängen.
interface RunPreferences {
    suspend fun lastFirstStation(): String?
    suspend fun setLastFirstStation(stationId: String)
}
