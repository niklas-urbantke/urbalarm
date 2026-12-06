package de.urbalarm.domain.model

// Notausgang: beendet jeden laufenden Alarm sofort, zählt aber als Abbruch in der Statistik.
data class MasterCode(val secret: String)

// Regeln für einen selbst gewählten Master-Text.
object MasterCodeRules {
    const val MIN_LENGTH = 12
    const val MAX_LENGTH = 200

    fun normalize(text: String): String = text.trim()

    fun isValid(text: String): Boolean {
        val normalized = normalize(text)
        return normalized.length in MIN_LENGTH..MAX_LENGTH && normalized.none { it == '\n' || it == '\r' }
    }
}
