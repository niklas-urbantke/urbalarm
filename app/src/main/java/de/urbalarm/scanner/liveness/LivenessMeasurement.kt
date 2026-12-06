package de.urbalarm.scanner.liveness

// Ein Paar Aufnahmen desselben Codes: Lampe aus und Lampe an.
data class LivenessSample(val torchOff: LumaPatch, val torchOn: LumaPatch)

// Kennzahlen aus einem LivenessSample.
data class LivenessMeasurement(
    // Wie viel heller die weißen Module durch die Lampe werden
    val lightGain: Double,
    // Wie viel heller die schwarzen Module durch die Lampe werden
    val darkGain: Double,
    // Feinstruktur der weißen Flächen ohne Lampe
    val texture: Double,
    // Kontrast zwischen weißen und schwarzen Modulen ohne und mit Lampe, (Weiß - Schwarz) / Weiß.
    // 0 bei gespeicherten Kalibrierwerten, dort werden sie nicht gebraucht.
    val contrastOff: Double = 0.0,
    val contrastOn: Double = 0.0,
) {
    // Papier: Weiß reflektiert viel, Schwarz fast nichts, Wert nahe 1.
    // Display: Die Glasscheibe spiegelt überall gleich, Wert nahe 0 oder darunter.
    val contrastRatio: Double get() = if (lightGain <= 0.0) 0.0 else (lightGain - darkGain) / lightGain

    // Wie stark der Kontrast mit Lampe einbricht. Papier behält ihn, auch wenn die
    // Belichtungsautomatik nachregelt. Bei einem Display hellt die spiegelnde Scheibe Schwarz auf.
    val contrastDrop: Double get() = if (contrastOff <= 0.0) 0.0 else (contrastOff - contrastOn) / contrastOff

    companion object {
        fun from(sample: LivenessSample): LivenessMeasurement {
            val off = LumaStats.split(sample.torchOff)
            val on = LumaStats.split(sample.torchOn)
            return LivenessMeasurement(
                lightGain = on.lightMean - off.lightMean,
                darkGain = on.darkMean - off.darkMean,
                texture = LumaStats.texture(sample.torchOff, off),
                contrastOff = contrast(off),
                contrastOn = contrast(on),
            )
        }

        private fun contrast(split: LumaSplit): Double =
            if (split.lightMean <= 0.0) 0.0 else (split.lightMean - split.darkMean) / split.lightMean
    }
}
