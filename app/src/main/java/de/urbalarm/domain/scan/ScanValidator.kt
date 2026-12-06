package de.urbalarm.domain.scan

import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import de.urbalarm.qr.QrPayload
import de.urbalarm.qr.QrPayloadCodec
import java.security.MessageDigest

object ScanValidator {

    fun validate(raw: String, stations: List<Station>, masterCode: MasterCode?): ScanResult =
        when (val payload = QrPayloadCodec.decode(raw)) {
            null -> ScanResult.Foreign
            is QrPayload.MasterCode ->
                if (masterCode != null && secretsMatch(payload.secret, masterCode.secret)) ScanResult.Master else ScanResult.Unknown
            is QrPayload.StationCode -> {
                val station = stations.firstOrNull { it.id == payload.stationId }
                when {
                    station == null -> ScanResult.Unknown
                    secretsMatch(payload.secret, station.secret) -> ScanResult.StationMatch(station)
                    else -> ScanResult.Outdated(station)
                }
            }
        }

    // Vergleich in konstanter Zeit, wie es sich für Geheimnisse gehört
    private fun secretsMatch(a: String, b: String): Boolean =
        MessageDigest.isEqual(a.toByteArray(), b.toByteArray())
}
