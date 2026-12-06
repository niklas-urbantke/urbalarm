package de.urbalarm.data.backup

import de.urbalarm.domain.backup.BackupSnapshot
import de.urbalarm.domain.location.GeoPoint
import de.urbalarm.domain.location.HomeLocation
import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.model.Station
import de.urbalarm.scanner.liveness.LivenessMeasurement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime

class BackupTest {

    private val codec = BackupCodec()
    private val password = "korrekt-pferd".toCharArray()

    private val snapshot = BackupSnapshot(
        stations = listOf(Station("bad", "Bad", "aaaa", 1, false), Station("balkon", "Balkon", "bbbb", 2, neverFirst = true)),
        masterSecret = "it's:a-master",
        alarms = listOf(Alarm(time = LocalTime.of(6, 30), days = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), lockWindowHours = 10)),
        home = HomeLocation(GeoPoint(50.94, 6.95), "Köln"),
        calibrations = mapOf("bad" to LivenessMeasurement(80.0, 9.0, 0.01)),
    )

    @Test
    fun `backup survives encryption and decoding`() {
        val file = codec.encrypt(BackupRecords.encode(snapshot), password)
        assertEquals(snapshot, BackupRecords.decode(codec.decrypt(file, password)))
    }

    @Test
    fun `file does not contain the secrets in plain text`() {
        val file = codec.encrypt(BackupRecords.encode(snapshot), password).decodeToString()
        assertFalse(file.contains("aaaa"))
        assertFalse(file.contains("it's:a-master"))
    }

    @Test(expected = BackupCodec.WrongPasswordException::class)
    fun `wrong password is rejected`() {
        val file = codec.encrypt(BackupRecords.encode(snapshot), password)
        codec.decrypt(file, "falsch-falsch".toCharArray())
    }

    @Test(expected = BackupCodec.WrongPasswordException::class)
    fun `tampered file is rejected`() {
        val file = codec.encrypt(BackupRecords.encode(snapshot), password).decodeToString()
        val dataStart = file.indexOf("\"data\":\"") + 8
        val flipped = file.substring(0, dataStart) + (if (file[dataStart] == 'A') 'B' else 'A') + file.substring(dataStart + 1)
        codec.decrypt(flipped.toByteArray(), password)
    }

    @Test(expected = BackupCodec.InvalidFormatException::class)
    fun `foreign file is rejected`() {
        codec.decrypt("""{"hello":"world"}""".toByteArray(), password)
    }
}
