package de.urbalarm.domain.scan

import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import de.urbalarm.qr.QrPayloadCodec
import org.junit.Assert.assertEquals
import org.junit.Test

class ScanValidatorTest {

    private val bad = Station(id = "bad", name = "Bad", secret = "aaaa", createdAtMillis = 0)
    private val kitchen = Station(id = "kueche", name = "Küche", secret = "bbbb", createdAtMillis = 1)
    private val master = MasterCode("mmmm")
    private val stations = listOf(bad, kitchen)

    @Test
    fun `current station code matches`() {
        assertEquals(ScanResult.StationMatch(kitchen), ScanValidator.validate(QrPayloadCodec.encode(kitchen), stations, master))
    }

    @Test
    fun `old print of a regenerated station is outdated`() {
        val oldPrint = QrPayloadCodec.encode(bad.copy(secret = "alt"))
        assertEquals(ScanResult.Outdated(bad), ScanValidator.validate(oldPrint, stations, master))
    }

    @Test
    fun `current master code is recognized`() {
        assertEquals(ScanResult.Master, ScanValidator.validate(QrPayloadCodec.encode(master), stations, master))
    }

    @Test
    fun `old master code is unknown`() {
        assertEquals(ScanResult.Unknown, ScanValidator.validate(QrPayloadCodec.encode(MasterCode("alt")), stations, master))
    }

    @Test
    fun `deleted station is unknown`() {
        val deleted = Station(id = "balkon", name = "Balkon", secret = "cccc", createdAtMillis = 2)
        assertEquals(ScanResult.Unknown, ScanValidator.validate(QrPayloadCodec.encode(deleted), stations, master))
    }

    @Test
    fun `foreign qr code is foreign`() {
        assertEquals(ScanResult.Foreign, ScanValidator.validate("https://example.org", stations, master))
    }
}
