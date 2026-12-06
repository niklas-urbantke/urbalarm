package de.urbalarm.qr

// Was in einem gedruckten urbalarm-Code steckt.
sealed interface QrPayload {
    val secret: String

    data class StationCode(val stationId: String, override val secret: String) : QrPayload
    data class MasterCode(override val secret: String) : QrPayload
}
