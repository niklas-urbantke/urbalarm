package de.urbalarm.qr

import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrPayloadCodecTest {

    private val station = Station(id = "abc-123", name = "Bad", secret = "00ff", createdAtMillis = 0)

    @Test
    fun `station code survives encode and decode`() {
        val decoded = QrPayloadCodec.decode(QrPayloadCodec.encode(station))
        assertEquals(QrPayload.StationCode("abc-123", "00ff"), decoded)
    }

    @Test
    fun `master code is recognized`() {
        val decoded = QrPayloadCodec.decode(QrPayloadCodec.encode(MasterCode("beef")))
        assertEquals(QrPayload.MasterCode("beef"), decoded)
    }

    @Test
    fun `name is not part of the payload`() {
        // Umbenennen darf den gedruckten Code nicht ungültig machen
        val renamed = station.copy(name = "Badezimmer")
        assertEquals(QrPayloadCodec.encode(station), QrPayloadCodec.encode(renamed))
    }

    @Test
    fun `foreign or broken content is rejected`() {
        listOf(
            "",
            "https://example.org",
            "urbalarm",
            "urbalarm:abc",
            "other:abc:00ff",
            "urbalarm::00ff",
            "urbalarm:abc:",
        ).forEach { assertNull(it, QrPayloadCodec.decode(it)) }
    }

    @Test
    fun `master text may contain colons, dashes and apostrophes`() {
        val text = "it's-a:long-phrase:with-colons"
        assertEquals(QrPayload.MasterCode(text), QrPayloadCodec.decode(QrPayloadCodec.encode(MasterCode(text))))
    }

    @Test
    fun `surrounding whitespace is ignored`() {
        assertEquals(QrPayload.StationCode("abc-123", "00ff"), QrPayloadCodec.decode("  urbalarm:abc-123:00ff\n"))
    }
}
