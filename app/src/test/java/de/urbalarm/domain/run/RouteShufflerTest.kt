package de.urbalarm.domain.run

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.random.Random

class RouteShufflerTest {

    private val rooms = listOf("kueche", "wohnzimmer", "bad", "balkon")

    @Test
    fun `route contains every station exactly once`() {
        repeat(50) { seed ->
            val route = RouteShuffler.shuffle(rooms, avoidFirst = null, random = Random(seed))
            assertEquals(rooms.sorted(), route.sorted())
        }
    }

    @Test
    fun `first station differs from yesterday`() {
        repeat(200) { seed ->
            val route = RouteShuffler.shuffle(rooms, avoidFirst = "bad", random = Random(seed))
            assertNotEquals("bad", route.first())
        }
    }

    @Test
    fun `order actually varies between mornings`() {
        val routes = (0 until 30).map { RouteShuffler.shuffle(rooms, null, Random(it)) }.toSet()
        assert(routes.size > 10)
    }
}
