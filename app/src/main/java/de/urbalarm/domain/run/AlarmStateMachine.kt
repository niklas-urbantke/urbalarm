package de.urbalarm.domain.run

import java.time.Instant
import kotlin.random.Random

// Ablauf eines Morgens als reine Funktion: alter Zustand + Ereignis = neuer Zustand + Ergebnis.
// Keine Android-Abhängigkeit, alle Übergänge sind unit-getestet.
class AlarmStateMachine(
    private val config: RunConfig = RunConfig(),
    private val random: Random = Random.Default,
) {

    data class Transition(val run: ActiveRun, val outcome: Outcome)

    sealed interface Outcome {
        data object Accepted : Outcome
        data object Completed : Outcome
        data class WrongStation(val expected: String) : Outcome
        data class NotEnoughSteps(val required: Int, val counted: Long) : Outcome
        data class PenaltyAdded(val station: String) : Outcome
        data object BackToRinging : Outcome
        data object EndedByMaster : Outcome
        data object Ignored : Outcome
    }

    fun start(
        alarmId: Long,
        stationIds: List<String>,
        previousFirst: String?,
        now: Instant,
        isTrial: Boolean = false,
        neverFirst: Set<String> = emptySet(),
    ): ActiveRun = ActiveRun(
        alarmId = alarmId,
        startedAt = now,
        route = RouteShuffler.shuffle(stationIds, previousFirst, neverFirst, random),
        isTrial = isTrial,
        neverFirst = neverFirst,
    )

    // totalSteps: aktueller Stand des Schrittzählers, null wenn keiner verfügbar ist
    fun onStationScanned(run: ActiveRun, stationId: String, totalSteps: Long?, now: Instant): Transition {
        val target = run.currentTarget
        if (run.isFinished || target == null) return Transition(run, Outcome.Ignored)
        if (stationId != target) return Transition(run, Outcome.WrongStation(target))

        // Ab dem zweiten Code muss man sich dazwischen bewegt haben
        val reference = run.stepsAtLastScan
        if (run.position > 0 && reference != null && totalSteps != null) {
            val counted = totalSteps - reference
            if (counted < config.minStepsBetweenScans) {
                return Transition(run, Outcome.NotEnoughSteps(config.minStepsBetweenScans, counted))
            }
        }

        val nextPosition = run.position + 1
        val advanced = run.copy(position = nextPosition, stepsAtLastScan = totalSteps)
        return if (nextPosition >= run.route.size) {
            Transition(advanced.copy(phase = RunPhase.Finished(now)), Outcome.Completed)
        } else {
            Transition(advanced.copy(phase = RunPhase.Cooldown(now.plus(config.cooldown))), Outcome.Accepted)
        }
    }

    // Cooldown vorbei, ohne dass der nächste Code gescannt wurde: es klingelt wieder und
    // bis zur Obergrenze kommt ein bereits gescannter Ort als Strafe dazu.
    fun onCooldownExpired(run: ActiveRun, now: Instant): Transition {
        val phase = run.phase
        if (phase !is RunPhase.Cooldown || now.isBefore(phase.endsAt)) return Transition(run, Outcome.Ignored)

        val ringing = run.copy(phase = RunPhase.Ringing)
        if (run.penaltiesAdded >= config.maxPenalties) return Transition(ringing, Outcome.BackToRinging)

        val penalty = choosePenalty(run) ?: return Transition(ringing, Outcome.BackToRinging)
        val route = run.route.take(run.position) + penalty + run.route.drop(run.position)
        return Transition(ringing.copy(route = route, penaltiesAdded = run.penaltiesAdded + 1), Outcome.PenaltyAdded(penalty))
    }

    fun onMasterScanned(run: ActiveRun, now: Instant): Transition =
        if (run.isFinished) {
            Transition(run, Outcome.Ignored)
        } else {
            Transition(run.copy(phase = RunPhase.Finished(now), endedByMaster = true), Outcome.EndedByMaster)
        }

    // Strafe ist ein schon gescannter Ort, möglichst nicht der zuletzt gescannte (dort steht man
    // vielleicht noch) und nie der eigentlich nächste. Orte mit "nie als erster Ort" scheiden aus,
    // weil man zum Strafcode läuft, während es klingelt.
    private fun choosePenalty(run: ActiveRun): String? {
        val scanned = run.route.take(run.position).distinct().filterNot { it in run.neverFirst }
        val next = run.currentTarget
        val lastScanned = run.route.getOrNull(run.position - 1)
        val preferred = scanned.filter { it != next && it != lastScanned }
        val fallback = scanned.filter { it != next }
        return (preferred.ifEmpty { fallback }).randomOrNull(random)
    }
}
