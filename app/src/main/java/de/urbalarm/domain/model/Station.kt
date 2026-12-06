package de.urbalarm.domain.model

// Ein Ort in der Wohnung mit eigenem QR-Code, z. B. "Bad".
data class Station(
    val id: String,
    val name: String,
    val secret: String,
    val createdAtMillis: Long,
)
