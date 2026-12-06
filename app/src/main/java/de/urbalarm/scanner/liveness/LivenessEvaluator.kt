package de.urbalarm.scanner.liveness

// Zwei Wege, je nachdem ob das Einfrieren der Belichtung auf dem Gerät greift:
// - Die Lampe macht das Bild deutlich heller: Reflexionstest, Weiß muss viel stärker zulegen als
//   Schwarz.
// - Die Automatik gleicht die Lampe aus (manche Geräte ignorieren die Belichtungssperre): Dann
//   zählt, ob der Kontrast erhalten bleibt. Papier behält ihn, ein Display verliert ihn durch die
//   spiegelnde Glasscheibe.
// "Unklar" gibt es nur, wenn der Code schon ohne Lampe kaum Kontrast hat (zu dunkel, unscharf).
object LivenessEvaluator {

    fun evaluate(measurement: LivenessMeasurement, thresholds: LivenessThresholds): LivenessVerdict = when {
        measurement.contrastOff < LivenessThresholds.MIN_BASE_CONTRAST -> LivenessVerdict.Inconclusive(measurement)
        measurement.texture > thresholds.maxTexture ->
            LivenessVerdict.ScreenSuspected(measurement, LivenessVerdict.ScreenSuspected.Reason.PixelPattern)
        measurement.lightGain >= thresholds.minLightGain && measurement.contrastRatio < thresholds.minContrastRatio ->
            LivenessVerdict.ScreenSuspected(measurement, LivenessVerdict.ScreenSuspected.Reason.Reflection)
        measurement.lightGain < thresholds.minLightGain && measurement.contrastDrop > thresholds.maxContrastDrop ->
            LivenessVerdict.ScreenSuspected(measurement, LivenessVerdict.ScreenSuspected.Reason.Reflection)
        else -> LivenessVerdict.Genuine(measurement)
    }

    fun evaluate(sample: LivenessSample, thresholds: LivenessThresholds): LivenessVerdict =
        evaluate(LivenessMeasurement.from(sample), thresholds)
}
