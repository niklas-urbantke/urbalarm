package de.urbalarm.domain.run

import kotlin.random.Random

object RouteShuffler {

    // Mischt alle Orte. Der erste Ort ist nach Möglichkeit ein anderer als am Vortag,
    // damit man sich nicht an einen festen ersten Weg gewöhnt.
    fun shuffle(stationIds: List<String>, avoidFirst: String?, random: Random): List<String> {
        val route = stationIds.shuffled(random).toMutableList()
        if (route.size > 1 && route.first() == avoidFirst) {
            val swapWith = 1 + random.nextInt(route.size - 1)
            route[0] = route[swapWith].also { route[swapWith] = route[0] }
        }
        return route
    }
}
