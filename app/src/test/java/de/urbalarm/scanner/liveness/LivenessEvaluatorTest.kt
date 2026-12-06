package de.urbalarm.scanner.liveness

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LivenessEvaluatorTest {

    private val thresholds = LivenessThresholds.DEFAULT

    private fun sample(offLight: Int, offDark: Int, onLight: Int, onDark: Int, stripes: Int = 0) = LivenessSample(
        torchOff = SyntheticPatches.checkerboard(light = offLight, dark = offDark, noise = 2, stripes = stripes),
        torchOn = SyntheticPatches.checkerboard(light = onLight, dark = onDark, noise = 2, stripes = stripes, seed = 2),
    )

    @Test
    fun `paper with locked exposure gets much brighter in white than in black`() {
        val verdict = LivenessEvaluator.evaluate(sample(120, 30, 200, 40), thresholds)
        assertTrue(verdict.toString(), verdict is LivenessVerdict.Genuine)
    }

    @Test
    fun `screen with locked exposure brightens black and white alike`() {
        val verdict = LivenessEvaluator.evaluate(sample(150, 20, 185, 55), thresholds)
        assertEquals(LivenessVerdict.ScreenSuspected.Reason.Reflection, (verdict as LivenessVerdict.ScreenSuspected).reason)
    }

    @Test
    fun `paper with auto exposure keeps its contrast and passes`() {
        // Die Automatik gleicht die Lampe aus, das Bild bleibt praktisch gleich
        val verdict = LivenessEvaluator.evaluate(sample(170, 35, 172, 36), thresholds)
        assertTrue(verdict.toString(), verdict is LivenessVerdict.Genuine)
    }

    @Test
    fun `screen with auto exposure loses contrast through the glare`() {
        // Schwarz hellt durch die Spiegelung stark auf, Weiß kaum
        val verdict = LivenessEvaluator.evaluate(sample(180, 20, 182, 90), thresholds)
        assertEquals(LivenessVerdict.ScreenSuspected.Reason.Reflection, (verdict as LivenessVerdict.ScreenSuspected).reason)
    }

    @Test
    fun `pixel pattern on white areas is detected`() {
        val verdict = LivenessEvaluator.evaluate(sample(120, 30, 200, 40, stripes = 40), thresholds)
        assertEquals(LivenessVerdict.ScreenSuspected.Reason.PixelPattern, (verdict as LivenessVerdict.ScreenSuspected).reason)
    }

    @Test
    fun `code without contrast is inconclusive`() {
        val verdict = LivenessEvaluator.evaluate(sample(90, 80, 92, 81), thresholds)
        assertTrue(verdict.toString(), verdict is LivenessVerdict.Inconclusive)
    }

    @Test
    fun `calibration cannot loosen thresholds below the floor`() {
        val sloppyReference = LivenessMeasurement(lightGain = 5.0, darkGain = 4.0, texture = 0.0)
        val derived = LivenessThresholds.fromCalibration(sloppyReference)
        assertTrue(derived.minLightGain >= 10.0)
        assertTrue(derived.minContrastRatio >= 0.3)
        assertTrue(derived.maxTexture >= 0.06)
    }

    @Test
    fun `auto exposure paper is a usable calibration reference`() {
        assertTrue(LivenessThresholds.isUsableReference(LivenessMeasurement.from(sample(170, 35, 172, 36))))
    }
}
