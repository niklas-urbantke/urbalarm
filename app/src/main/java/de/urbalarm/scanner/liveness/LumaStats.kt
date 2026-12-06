package de.urbalarm.scanner.liveness

import kotlin.math.abs

// Helle und dunkle QR-Module getrennt betrachtet.
data class LumaSplit(
    val lightMean: Double,
    val darkMean: Double,
    val threshold: Int,
)

object LumaStats {

    private const val LEVELS = 256

    // Otsu-Verfahren: findet die Schwelle, die helle und dunkle Pixel am saubersten trennt.
    // Jedes Bild bekommt seine eigene Schwelle, dadurch stört leichtes Verwackeln zwischen den
    // Aufnahmen mit und ohne Lampe nicht.
    fun split(patch: LumaPatch): LumaSplit {
        val histogram = IntArray(LEVELS)
        patch.values.forEach { histogram[it.coerceIn(0, LEVELS - 1)]++ }

        val total = patch.values.size.toDouble()
        val weightedSum = histogram.indices.sumOf { it.toDouble() * histogram[it] }

        var darkCount = 0.0
        var darkSum = 0.0
        var bestThreshold = 0
        var bestVariance = -1.0
        for (t in 0 until LEVELS) {
            darkCount += histogram[t]
            darkSum += t.toDouble() * histogram[t]
            val lightCount = total - darkCount
            if (darkCount == 0.0 || lightCount == 0.0) continue
            val darkMean = darkSum / darkCount
            val lightMean = (weightedSum - darkSum) / lightCount
            val variance = darkCount * lightCount * (lightMean - darkMean) * (lightMean - darkMean)
            if (variance > bestVariance) {
                bestVariance = variance
                bestThreshold = t
            }
        }

        var lightSum = 0.0
        var lightCount = 0
        var darkTotal = 0.0
        var darkPixels = 0
        patch.values.forEach { v ->
            if (v > bestThreshold) {
                lightSum += v; lightCount++
            } else {
                darkTotal += v; darkPixels++
            }
        }
        return LumaSplit(
            lightMean = if (lightCount > 0) lightSum / lightCount else 0.0,
            darkMean = if (darkPixels > 0) darkTotal / darkPixels else 0.0,
            threshold = bestThreshold,
        )
    }

    // Feinstruktur innerhalb der hellen Flächen. Papier ist dort fast glatt, ein abfotografiertes
    // Display zeigt Pixelraster oder Moiré-Streifen. Gemessen wird die mittlere Abweichung jedes
    // Pixels von seinen vier Nachbarn, bezogen auf die Grundhelligkeit.
    fun texture(patch: LumaPatch, split: LumaSplit = split(patch)): Double {
        if (patch.width < 3 || patch.height < 3 || split.lightMean <= 0.0) return 0.0
        var sum = 0.0
        var count = 0
        for (y in 1 until patch.height - 1) {
            for (x in 1 until patch.width - 1) {
                val center = patch[x, y]
                val neighbors = intArrayOf(patch[x - 1, y], patch[x + 1, y], patch[x, y - 1], patch[x, y + 1])
                // Nur Pixel mitten in hellen Flächen, Modulkanten würden das Ergebnis verfälschen
                if (center <= split.threshold || neighbors.any { it <= split.threshold }) continue
                sum += abs(center - neighbors.average())
                count++
            }
        }
        return if (count == 0) 0.0 else sum / count / split.lightMean
    }
}
