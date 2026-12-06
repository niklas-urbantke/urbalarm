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
            val route = RouteShuffler.shuffle(rooms, avoidFirst = null, neverFirst = emptySet(), random = Random(seed))
            assertEquals(rooms.sorted(), route.sorted())
        }
    }

    @Test
    fun `first station differs from yesterday`() {
        repeat(200) { seed ->
            val route = RouteShuffler.shuffle(rooms, avoidFirst = "bad", neverFirst = emptySet(), random = Random(seed))
            assertNotEquals("bad", route.first())
        }
    }

    @Test
    fun `order actually varies between mornings`() {
        val routes = (0 until 30).map { RouteShuffler.shuffle(rooms, null, emptySet(), Random(it)) }.toSet()
        assert(routes.size > 10)
    }

    @Test
    fun `balcony marked as never first is never first`() {
        repeat(200) { seed ->
            val route = RouteShuffler.shuffle(rooms, avoidFirst = null, neverFirst = setOf("balkon"), random = Random(seed))
            assertNotEquals("balkon", route.first())
            assertEquals(rooms.sorted(), route.sorted())
        }
    }

    @Test
    fun `never first wins over yesterday's first station`() {
        // Nur Bad und Balkon: Balkon darf nie vorne stehen, also bleibt Bad trotz gestern vorne
        repeat(50) { seed ->
            val route = RouteShuffler.shuffle(listOf("bad", "balkon"), avoidFirst = "bad", neverFirst = setOf("balkon"), random = Random(seed))
            assertEquals("bad", route.first())
        }
    }

    @Test
    fun `if every station is marked the marking is ignored`() {
        val route = RouteShuffler.shuffle(rooms, null, rooms.toSet(), Random(3))
        assertEquals(rooms.sorted(), route.sorted())
    }
}
