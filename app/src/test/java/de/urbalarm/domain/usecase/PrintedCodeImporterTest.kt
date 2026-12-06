package de.urbalarm.domain.usecase

import de.urbalarm.domain.model.Alarm
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.MasterCodeRepository
import de.urbalarm.domain.usecase.PrintedCodeImporter.Candidate
import de.urbalarm.fakes.FakeAlarmRepository
import de.urbalarm.fakes.FakeStationRepository
import de.urbalarm.fakes.FixedTimeSource
import de.urbalarm.qr.QrPayload
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class PrintedCodeImporterTest {

    private val bad = Station(id = "bad", name = "Bad", secret = "neu", createdAtMillis = 0)
    private val master = MasterCode("aktuell")
    private val berlin = ZoneId.of("Europe/Berlin")
    private val inLock = ZonedDateTime.of(2026, 12, 6, 23, 0, 0, 0, berlin)
    private val lockedAlarm = Alarm(id = 1, time = LocalTime.of(6, 30), lockWindowHours = 8)

    private class FakeMasterCodeRepository(initial: String) : MasterCodeRepository {
        val state = MutableStateFlow(MasterCode(initial))
        override fun observeMasterCode(): Flow<MasterCode> = state
        override suspend fun getMasterCode() = state.value
        override suspend fun regenerate() = Unit
        override suspend fun setSecret(secret: String) {
            state.value = MasterCode(secret)
        }
    }

    @Test
    fun `scanned codes are classified`() {
        val stations = listOf(bad)
        assertEquals(Candidate.AlreadyActive("Bad"), PrintedCodeImporter.classify(QrPayload.StationCode("bad", "neu"), stations, master))
        assertEquals(Candidate.OutdatedStation(bad, "alt"), PrintedCodeImporter.classify(QrPayload.StationCode("bad", "alt"), stations, master))
        assertEquals(Candidate.DeletedStation("balkon", "xx"), PrintedCodeImporter.classify(QrPayload.StationCode("balkon", "xx"), stations, master))
        assertEquals(Candidate.AlreadyActive(null), PrintedCodeImporter.classify(QrPayload.MasterCode("aktuell"), stations, master))
        assertEquals(Candidate.OtherMaster("frueher"), PrintedCodeImporter.classify(QrPayload.MasterCode("frueher"), stations, master))
    }

    @Test
    fun `deleted station can come back even during a lock, with the printed secret`() = runTest {
        val stationRepo = FakeStationRepository(listOf(bad))
        val importer = PrintedCodeImporter(stationRepo, FakeMasterCodeRepository("aktuell"), FakeAlarmRepository(listOf(lockedAlarm)), FixedTimeSource(inLock))
        assertEquals(PrintedCodeImporter.Result.Imported, importer.restoreDeleted(Candidate.DeletedStation("balkon", "xx"), " Balkon "))
        val restored = stationRepo.getStations().first { it.id == "balkon" }
        assertEquals("Balkon", restored.name)
        assertEquals("xx", restored.secret)
    }

    @Test
    fun `old print and other master are locked during the lock window`() = runTest {
        val masterRepo = FakeMasterCodeRepository("aktuell")
        val importer = PrintedCodeImporter(FakeStationRepository(listOf(bad)), masterRepo, FakeAlarmRepository(listOf(lockedAlarm)), FixedTimeSource(inLock))
        assertEquals(PrintedCodeImporter.Result.Locked, importer.reactivateOutdated(Candidate.OutdatedStation(bad, "alt")))
        assertEquals(PrintedCodeImporter.Result.Locked, importer.adoptMaster(Candidate.OtherMaster("frueher")))
        assertEquals("aktuell", masterRepo.state.value.secret)
    }

    @Test
    fun `outside the lock an old print becomes valid again`() = runTest {
        val stationRepo = FakeStationRepository(listOf(bad))
        val importer = PrintedCodeImporter(stationRepo, FakeMasterCodeRepository("aktuell"), FakeAlarmRepository(), FixedTimeSource(inLock))
        assertEquals(PrintedCodeImporter.Result.Imported, importer.reactivateOutdated(Candidate.OutdatedStation(bad, "alt")))
        assertEquals("alt", stationRepo.getStations().single().secret)
    }
}
