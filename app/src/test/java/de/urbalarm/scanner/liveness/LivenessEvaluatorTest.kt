package de.urbalarm.scanner.liveness

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LivenessEvaluatorTest {

    private val thresholds = LivenessThresholds.DEFAULT

    @Test
    fun `paper gets much brighter in white than in black`() {
        // Papier: Weiß 120 -> 200, Schwarz 30 -> 40
        val sample = LivenessSample(
            torchOff = SyntheticPatches.checkerboard(light = 120, dark = 30, noise = 2),
            torchOn = SyntheticPatches.checkerboard(light = 200, dark = 40, noise = 2, seed = 2),
        )
        val verdict = LivenessEvaluator.evaluate(sample, thresholds)
        assertTrue(verdict.toString(), verdict is LivenessVerdict.Genuine)
    }

    @Test
    fun `screen reflection brightens black and white alike`() {
        // Display: Glas spiegelt gleichmäßig, Weiß 150 -> 185, Schwarz 20 -> 55
        val sample = LivenessSample(
            torchOff = SyntheticPatches.checkerboard(light = 150, dark = 20, noise = 2),
            torchOn = SyntheticPatches.checkerboard(light = 185, dark = 55, noise = 2, seed = 2),
        )
        val verdict = LivenessEvaluator.evaluate(sample, thresholds)
        assertEquals(LivenessVerdict.ScreenSuspected.Reason.Reflection, (verdict as LivenessVerdict.ScreenSuspected).reason)
    }

    @Test
    fun `pixel pattern on white areas is detected`() {
        val sample = LivenessSample(
            torchOff = SyntheticPatches.checkerboard(light = 120, dark = 30, stripes = 40),
            torchOn = SyntheticPatches.checkerboard(light = 200, dark = 40, stripes = 40),
        )
        val verdict = LivenessEvaluator.evaluate(sample, thresholds)
        assertEquals(LivenessVerdict.ScreenSuspected.Reason.PixelPattern, (verdict as LivenessVerdict.ScreenSuspected).reason)
    }

    @Test
    fun `no torch effect is inconclusive and never passes`() {
        val sample = LivenessSample(
            torchOff = SyntheticPatches.checkerboard(light = 180, dark = 25),
            torchOn = SyntheticPatches.checkerboard(light = 184, dark = 25),
        )
        assertTrue(LivenessEvaluator.evaluate(sample, thresholds) is LivenessVerdict.Inconclusive)
    }

    @Test
    fun `calibration cannot loosen thresholds below the floor`() {
        val sloppyReference = LivenessMeasurement(lightGain = 5.0, darkGain = 4.0, texture = 0.0)
        val derived = LivenessThresholds.fromCalibration(sloppyReference)
        assertTrue(derived.minLightGain >= 10.0)
        assertTrue(derived.minContrastRatio >= 0.3)
        assertTrue(derived.maxTexture >= 0.06)
    }
}
