package de.urbalarm.scanner.liveness

// Grenzwerte für die Bildschirm-Erkennung. Ohne Kalibrierung gelten vorsichtige Standardwerte,
// nach der Kalibrierung richten sie sich nach den Messwerten der echten Ausdrucke.
data class LivenessThresholds(
    val minLightGain: Double,
    val minContrastRatio: Double,
    val maxTexture: Double,
    // Nur wenn die Lampe kaum Wirkung zeigt: höchstens so viel Kontrastverlust (relativ)
    val maxContrastDrop: Double = DEFAULT_MAX_CONTRAST_DROP,
) {
    companion object {
        const val DEFAULT_MAX_CONTRAST_DROP = 0.25

        // Darunter ist der Code zu dunkel oder zu unscharf für eine Aussage
        const val MIN_BASE_CONTRAST = 0.25

        val DEFAULT = LivenessThresholds(minLightGain = 15.0, minContrastRatio = 0.45, maxTexture = 0.12)

        // Untergrenzen, damit eine missratene Kalibrierung die Prüfung nicht aushebelt
        const val FLOOR_LIGHT_GAIN = 10.0
        const val FLOOR_CONTRAST_RATIO = 0.3
        const val FLOOR_TEXTURE = 0.06

        private const val LIGHT_GAIN_FACTOR = 0.35
        private const val CONTRAST_FACTOR = 0.6
        private const val TEXTURE_FACTOR = 3.0

        // Taugt eine Messung als Referenz? Nur wenn sie mit den Standardgrenzen als echt gilt.
        fun isUsableReference(measurement: LivenessMeasurement): Boolean =
            LivenessEvaluator.evaluate(measurement, DEFAULT) is LivenessVerdict.Genuine

        // Kalibrierte Grenzwerte für einen Code, sonst die Standardwerte
        fun resolve(calibrations: Map<String, LivenessMeasurement>, key: String): LivenessThresholds =
            calibrations[key]?.let(::fromCalibration) ?: DEFAULT

        fun fromCalibration(reference: LivenessMeasurement): LivenessThresholds = LivenessThresholds(
            minLightGain = maxOf(FLOOR_LIGHT_GAIN, reference.lightGain * LIGHT_GAIN_FACTOR),
            minContrastRatio = maxOf(FLOOR_CONTRAST_RATIO, reference.contrastRatio * CONTRAST_FACTOR),
            maxTexture = maxOf(FLOOR_TEXTURE, reference.texture * TEXTURE_FACTOR),
        )
    }
}
