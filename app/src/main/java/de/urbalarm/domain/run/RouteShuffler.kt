package de.urbalarm.domain.run

import kotlin.random.Random

object RouteShuffler {

    // Mischt alle Orte. Für den ersten Platz kommen nur Orte in Frage, die nicht als
    // "nie als erster Ort" markiert sind und nach Möglichkeit nicht schon gestern vorne lagen.
    // Sind alle Orte markiert, wird die Markierung ignoriert, sonst gäbe es keinen Anfang.
    fun shuffle(stationIds: List<String>, avoidFirst: String?, neverFirst: Set<String>, random: Random): List<String> {
        if (stationIds.isEmpty()) return emptyList()
        val allowed = stationIds.filterNot { it in neverFirst }.ifEmpty { stationIds }
        val first = (allowed.filterNot { it == avoidFirst }.ifEmpty { allowed }).random(random)
        return listOf(first) + (stationIds - first).shuffled(random)
    }
}
