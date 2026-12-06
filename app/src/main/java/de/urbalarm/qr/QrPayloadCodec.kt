package de.urbalarm.qr

import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station

// Format: "urbalarm:<id>:<secret>", beim Master-Code ist die id fest "master".
object QrPayloadCodec {

    private const val PREFIX = "urbalarm"
    private const val MASTER_ID = "master"
    private const val SEPARATOR = ':'

    fun encode(station: Station): String = listOf(PREFIX, station.id, station.secret).joinToString(SEPARATOR.toString())

    fun encode(masterCode: MasterCode): String = listOf(PREFIX, MASTER_ID, masterCode.secret).joinToString(SEPARATOR.toString())

    // Liefert null für alles, was kein gültiger urbalarm-Code ist (fremde QR-Codes, kaputte Inhalte).
    // Getrennt wird nur an den ersten beiden Doppelpunkten, ein eigener Master-Text darf also
    // selbst Doppelpunkte enthalten.
    fun decode(raw: String): QrPayload? {
        val parts = raw.trim().split(SEPARATOR, limit = 3)
        if (parts.size != 3 || parts[0] != PREFIX) return null
        val (_, id, secret) = parts
        if (id.isBlank() || secret.isBlank()) return null
        return if (id == MASTER_ID) QrPayload.MasterCode(secret) else QrPayload.StationCode(id, secret)
    }
}
