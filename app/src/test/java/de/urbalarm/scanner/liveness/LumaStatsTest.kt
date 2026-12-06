package de.urbalarm.scanner.liveness

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LumaStatsTest {

    @Test
    fun `otsu separates light and dark modules`() {
        val split = LumaStats.split(SyntheticPatches.checkerboard(light = 200, dark = 40))
        assertEquals(200.0, split.lightMean, 0.01)
        assertEquals(40.0, split.darkMean, 0.01)
        assertTrue(split.threshold in 40 until 200)
    }

    @Test
    fun `smooth paper has low texture, stripes raise it`() {
        val smooth = LumaStats.texture(SyntheticPatches.checkerboard(light = 200, dark = 40, noise = 2))
        val striped = LumaStats.texture(SyntheticPatches.checkerboard(light = 200, dark = 40, stripes = 60))
        assertTrue("smooth=$smooth", smooth < 0.03)
        assertTrue("striped=$striped", striped > 0.12)
    }
}
