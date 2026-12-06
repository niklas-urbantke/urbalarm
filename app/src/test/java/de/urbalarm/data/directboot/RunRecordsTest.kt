package de.urbalarm.data.directboot

import de.urbalarm.domain.model.Station
import de.urbalarm.domain.repository.MirrorContent
import de.urbalarm.domain.repository.MirroredTrigger
import de.urbalarm.domain.run.ActiveRun
import de.urbalarm.domain.run.RunPhase
import de.urbalarm.domain.run.RunSnapshot
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class RunRecordsTest {

    private val snapshot = RunSnapshot(
        stations = listOf(
            Station(id = "kueche", name = "Küche", secret = "aa", createdAtMillis = 0),
            Station(id = "balkon", name = "Balkon", secret = "bb", createdAtMillis = 0, neverFirst = true),
        ),
        masterSecret = "it's:a-master",
        soundUri = "content://ton",
    )

    private fun roundTrip(run: ActiveRun): ActiveRun {
        val encoded = RunRecords.json.encodeToString(RunRecords.toRecord(run))
        return RunRecords.fromRecord(RunRecords.json.decodeFromString<ActiveRunRecord>(encoded))
    }

    @Test
    fun `run in cooldown survives storage`() {
        val run = ActiveRun(
            alarmId = 3,
            startedAt = Instant.ofEpochMilli(1_000),
            route = listOf("kueche", "balkon", "kueche"),
            position = 1,
            phase = RunPhase.Cooldown(Instant.ofEpochMilli(61_000)),
            penaltiesAdded = 1,
            stepsAtLastScan = 42,
            neverFirst = setOf("balkon"),
            snapshot = snapshot,
        )
        assertEquals(run, roundTrip(run))
    }

    @Test
    fun `ringing and finished phases survive storage`() {
        val ringing = ActiveRun(alarmId = 1, startedAt = Instant.ofEpochMilli(5), route = listOf("kueche"), snapshot = snapshot)
        assertEquals(ringing, roundTrip(ringing))
        val finished = ringing.copy(phase = RunPhase.Finished(Instant.ofEpochMilli(9)), endedByMaster = true, isTrial = true)
        assertEquals(finished, roundTrip(finished))
    }

    @Test
    fun `mirror survives storage`() {
        val content = MirrorContent(listOf(MirroredTrigger(7, 123_456, null)), snapshot.copy(soundUri = null))
        val encoded = RunRecords.json.encodeToString(RunRecords.toRecord(content))
        assertEquals(content, RunRecords.fromRecord(RunRecords.json.decodeFromString<MirrorRecord>(encoded)))
    }
}
