package de.urbalarm.scanner.liveness

object LivenessEvaluator {

    fun evaluate(measurement: LivenessMeasurement, thresholds: LivenessThresholds): LivenessVerdict = when {
        // Lampe hat kaum Wirkung: zu weit weg, zu hell oder ein selbstleuchtendes Display
        measurement.lightGain < thresholds.minLightGain -> LivenessVerdict.Inconclusive(measurement)
        measurement.contrastRatio < thresholds.minContrastRatio ->
            LivenessVerdict.ScreenSuspected(measurement, LivenessVerdict.ScreenSuspected.Reason.Reflection)
        measurement.texture > thresholds.maxTexture ->
            LivenessVerdict.ScreenSuspected(measurement, LivenessVerdict.ScreenSuspected.Reason.PixelPattern)
        else -> LivenessVerdict.Genuine(measurement)
    }

    fun evaluate(sample: LivenessSample, thresholds: LivenessThresholds): LivenessVerdict =
        evaluate(LivenessMeasurement.from(sample), thresholds)
}
