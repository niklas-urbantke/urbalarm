package de.urbalarm.domain.run

import de.urbalarm.domain.run.AlarmStateMachine.Outcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import kotlin.random.Random

class AlarmStateMachineTest {

    private val t0 = Instant.parse("2026-12-07T05:30:00Z")
    private val machine = AlarmStateMachine(RunConfig(), Random(7))
    private val fixedRun = ActiveRun(alarmId = 1, startedAt = t0, route = listOf("kueche", "bad", "balkon"))

    @Test
    fun `scanning the right station starts the cooldown`() {
        val t = machine.onStationScanned(fixedRun, "kueche", totalSteps = 0, now = t0)
        assertEquals(Outcome.Accepted, t.outcome)
        assertEquals(RunPhase.Cooldown(t0.plusSeconds(60)), t.run.phase)
        assertEquals("bad", t.run.currentTarget)
    }

    @Test
    fun `wrong station is rejected and nothing changes`() {
        val t = machine.onStationScanned(fixedRun, "bad", totalSteps = 0, now = t0)
        assertEquals(Outcome.WrongStation("kueche"), t.outcome)
        assertEquals(fixedRun, t.run)
    }

    @Test
    fun `next station may be scanned during the cooldown`() {
        val afterFirst = machine.onStationScanned(fixedRun, "kueche", 0, t0).run
        val t = machine.onStationScanned(afterFirst, "bad", totalSteps = 12, now = t0.plusSeconds(20))
        assertEquals(Outcome.Accepted, t.outcome)
        assertEquals("balkon", t.run.currentTarget)
    }

    @Test
    fun `too few steps between two codes are rejected`() {
        val afterFirst = machine.onStationScanned(fixedRun, "kueche", 100, t0).run
        val t = machine.onStationScanned(afterFirst, "bad", totalSteps = 102, now = t0.plusSeconds(20))
        assertEquals(Outcome.NotEnoughSteps(required = 5, counted = 2), t.outcome)
    }

    @Test
    fun `without step counter the step rule is skipped`() {
        val afterFirst = machine.onStationScanned(fixedRun, "kueche", null, t0).run
        val t = machine.onStationScanned(afterFirst, "bad", totalSteps = null, now = t0.plusSeconds(20))
        assertEquals(Outcome.Accepted, t.outcome)
    }

    private fun completed(run: ActiveRun = fixedRun): ActiveRun {
        var current = machine.onStationScanned(run, "kueche", 0, t0).run
        current = machine.onStationScanned(current, "bad", 10, t0.plusSeconds(30)).run
        return machine.onStationScanned(current, "balkon", 20, t0.plusSeconds(60)).run
    }

    @Test
    fun `last station leads to the wake check wait`() {
        val run = completed()
        assertEquals(RunPhase.WakeCheckPending(t0.plusSeconds(60).plus(Duration.ofMinutes(5))), run.phase)
        assertTrue(!run.isFinished && !run.needsAttention)
    }

    @Test
    fun `trial run finishes right after the last station`() {
        assertTrue(completed(fixedRun.copy(isTrial = true)).isFinished)
    }

    @Test
    fun `correct answer finishes, wrong answer keeps the check`() {
        val pending = completed()
        val due = t0.plusSeconds(60 + 300)
        val check = machine.onWakeCheckDue(pending, due)
        assertEquals(Outcome.WakeCheckStarted, check.outcome)
        val task = (check.run.phase as RunPhase.WakeCheck).task
        assertEquals(Outcome.WrongAnswer, machine.onWakeCheckAnswered(check.run, task.answer + 1, due).outcome)
        val passed = machine.onWakeCheckAnswered(check.run, task.answer, due.plusSeconds(20))
        assertEquals(Outcome.WakeCheckPassed, passed.outcome)
        assertTrue(passed.run.isFinished)
    }

    @Test
    fun `missed wake check restarts the whole morning`() {
        val pending = completed()
        val due = t0.plusSeconds(60 + 300)
        val check = machine.onWakeCheckDue(pending, due).run
        val t = machine.onWakeCheckExpired(check, due.plusSeconds(121))
        assertEquals(Outcome.Restarted, t.outcome)
        assertEquals(RunPhase.Ringing, t.run.phase)
        assertEquals(0, t.run.position)
        assertEquals(0, t.run.penaltiesAdded)
        assertEquals(listOf("bad", "balkon", "kueche"), t.run.route.sorted())
    }

    @Test
    fun `expired cooldown rings again and inserts an already scanned station`() {
        val afterFirst = machine.onStationScanned(fixedRun, "kueche", 0, t0).run
        val t = machine.onCooldownExpired(afterFirst, t0.plusSeconds(61))
        assertEquals(Outcome.PenaltyAdded("kueche"), t.outcome)
        assertEquals(RunPhase.Ringing, t.run.phase)
        assertEquals(listOf("kueche", "kueche", "bad", "balkon"), t.run.route)
        assertEquals("kueche", t.run.currentTarget)
    }

    @Test
    fun `cooldown expiry before its end is ignored`() {
        val afterFirst = machine.onStationScanned(fixedRun, "kueche", 0, t0).run
        assertEquals(Outcome.Ignored, machine.onCooldownExpired(afterFirst, t0.plusSeconds(30)).outcome)
    }

    @Test
    fun `penalty prefers a station other than the last scanned`() {
        var run = fixedRun
        run = machine.onStationScanned(run, "kueche", 0, t0).run
        run = machine.onStationScanned(run, "bad", 10, t0.plusSeconds(30)).run
        val t = machine.onCooldownExpired(run, t0.plusSeconds(91))
        assertEquals(Outcome.PenaltyAdded("kueche"), t.outcome)
    }

    @Test
    fun `no more than three penalties per morning`() {
        val config = RunConfig(cooldown = Duration.ofSeconds(60), maxPenalties = 3)
        val m = AlarmStateMachine(config, Random(1))
        var run = m.onStationScanned(fixedRun, "kueche", null, t0).run
        var now = t0
        repeat(5) {
            now = now.plusSeconds(61)
            run = m.onCooldownExpired(run, now).run
            // Strafcode scannen, danach läuft der Cooldown erneut
            run = m.onStationScanned(run, run.currentTarget!!, null, now).run
        }
        assertEquals(3, run.penaltiesAdded)
    }

    @Test
    fun `never-first station is never chosen as penalty`() {
        val run = fixedRun.copy(route = listOf("balkon", "kueche", "bad", "wohnzimmer"), neverFirst = setOf("balkon"))
        var current = machine.onStationScanned(run, "balkon", null, t0).run
        current = machine.onStationScanned(current, "kueche", null, t0.plusSeconds(20)).run
        repeat(20) { seed ->
            val m = AlarmStateMachine(RunConfig(), Random(seed))
            val outcome = m.onCooldownExpired(current, t0.plusSeconds(90)).outcome
            assertEquals(Outcome.PenaltyAdded("kueche"), outcome)
        }
    }

    @Test
    fun `master code ends the run in any state`() {
        val t = machine.onMasterScanned(fixedRun, t0)
        assertEquals(Outcome.EndedByMaster, t.outcome)
        assertTrue(t.run.isFinished && t.run.endedByMaster)
    }

    @Test
    fun `start shuffles all stations`() {
        val run = machine.start(1, listOf("a", "b", "c"), previousFirst = "a", now = t0)
        assertEquals(listOf("a", "b", "c"), run.route.sorted())
        assertTrue(run.route.first() != "a")
        assertEquals(RunPhase.Ringing, run.phase)
    }
}
