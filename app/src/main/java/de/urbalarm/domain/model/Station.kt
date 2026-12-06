package de.urbalarm.domain.model

// Ein Ort in der Wohnung mit eigenem QR-Code, z. B. "Bad".
data class Station(
    val id: String,
    val name: String,
    val secret: String,
    val createdAtMillis: Long,
    // Nie als erster Ort und nie als Strafcode, also nie ein Ziel, während es klingelt.
    // Zum Beispiel der Balkon, damit die Nachbarn nicht geweckt werden.
    val neverFirst: Boolean = false,
)
