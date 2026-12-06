package de.urbalarm.scanner.liveness

// Ein Paar Aufnahmen desselben Codes: Lampe aus und Lampe an, bei eingefrorener Belichtung.
data class LivenessSample(val torchOff: LumaPatch, val torchOn: LumaPatch)

// Kennzahlen aus einem LivenessSample.
data class LivenessMeasurement(
    // Wie viel heller die weißen Module durch die Lampe werden
    val lightGain: Double,
    // Wie viel heller die schwarzen Module durch die Lampe werden
    val darkGain: Double,
    // Feinstruktur der weißen Flächen ohne Lampe
    val texture: Double,
) {
    // Papier: Weiß reflektiert viel, Schwarz fast nichts, Wert nahe 1.
    // Display: Die Glasscheibe spiegelt überall gleich, Wert nahe 0 oder darunter.
    val contrastRatio: Double get() = if (lightGain <= 0.0) 0.0 else (lightGain - darkGain) / lightGain

    companion object {
        fun from(sample: LivenessSample): LivenessMeasurement {
            val off = LumaStats.split(sample.torchOff)
            val on = LumaStats.split(sample.torchOn)
            return LivenessMeasurement(
                lightGain = on.lightMean - off.lightMean,
                darkGain = on.darkMean - off.darkMean,
                texture = LumaStats.texture(sample.torchOff, off),
            )
        }
    }
}
