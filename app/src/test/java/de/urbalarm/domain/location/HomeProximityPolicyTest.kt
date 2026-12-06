package de.urbalarm.domain.location

import de.urbalarm.domain.location.HomeProximityPolicy.Decision
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeProximityPolicyTest {

    // Kölner Dom und Hamburger Rathaus, gut 350 km auseinander
    private val cologne = GeoPoint(50.9413, 6.9583)
    private val hamburg = GeoPoint(53.5503, 9.9926)
    private val home = HomeLocation(cologne)

    @Test
    fun `distance is computed in meters`() {
        val distance = HomeProximityPolicy.distanceMeters(cologne, hamburg)
        assertEquals(357_000.0, distance, 5_000.0)
    }

    @Test
    fun `far away with a good fix skips the alarm`() {
        assertEquals(Decision.SkipAway, HomeProximityPolicy.decide(home, LocationFix(hamburg, 30.0, isMock = false)))
    }

    @Test
    fun `at home the alarm rings`() {
        val nearby = GeoPoint(50.9450, 6.9600)
        assertEquals(Decision.Ring, HomeProximityPolicy.decide(home, LocationFix(nearby, 20.0, isMock = false)))
    }

    @Test
    fun `every doubt leads to ringing`() {
        assertEquals(Decision.Ring, HomeProximityPolicy.decide(null, LocationFix(hamburg, 30.0, false)))
        assertEquals(Decision.Ring, HomeProximityPolicy.decide(home, null))
        assertEquals(Decision.Ring, HomeProximityPolicy.decide(home, LocationFix(hamburg, 30.0, isMock = true)))
        assertEquals(Decision.Ring, HomeProximityPolicy.decide(home, LocationFix(hamburg, 2_000.0, isMock = false)))
    }

    @Test
    fun `accuracy counts in favour of being at home`() {
        // 1,2 km entfernt, aber 300 m ungenau: könnte noch innerhalb von 1 km sein
        val justOutside = GeoPoint(50.9521, 6.9583)
        assertEquals(Decision.Ring, HomeProximityPolicy.decide(home, LocationFix(justOutside, 300.0, isMock = false)))
    }
}
