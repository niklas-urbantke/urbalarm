package de.urbalarm.domain.stats

import java.time.ZoneId

// Serie: aufeinanderfolgende Morgen ohne Notausgang. "Unterwegs" ist neutral, unterbricht die
// Serie also nicht, zählt aber auch nicht mit. Pro Tag zählt nur der letzte Eintrag.
object StreakCalculator {

    data class Streaks(val current: Int, val best: Int)

    fun compute(records: List<MorningRecord>, zone: ZoneId): Streaks {
        val perDay = records
            .groupBy { it.startedAt.atZone(zone).toLocalDate() }
            .mapValues { (_, list) -> list.maxBy { it.finishedAt } }
            .toSortedMap()
            .values
            .filter { it.outcome != MorningRecord.Outcome.Away }

        var best = 0
        var running = 0
        perDay.forEach { record ->
            running = if (record.outcome == MorningRecord.Outcome.EmergencyExit) 0 else running + 1
            best = maxOf(best, running)
        }
        return Streaks(current = running, best = best)
    }
}
