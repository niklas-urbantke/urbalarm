package de.urbalarm.scanner.liveness

import kotlin.random.Random

// Erzeugt künstliche QR-ähnliche Schachbrettmuster für die Tests.
internal object SyntheticPatches {

    const val SIZE = 64
    private const val MODULE = 8

    fun checkerboard(light: Int, dark: Int, noise: Int = 0, stripes: Int = 0, seed: Int = 1): LumaPatch {
        val random = Random(seed)
        val values = IntArray(SIZE * SIZE) { i ->
            val x = i % SIZE
            val y = i / SIZE
            val isLight = ((x / MODULE) + (y / MODULE)) % 2 == 0
            var v = if (isLight) light else dark
            if (noise > 0) v += random.nextInt(-noise, noise + 1)
            // Feine Streifen im Pixelabstand, wie Moiré bei einem abfotografierten Display
            if (stripes > 0 && isLight && x % 2 == 0) v -= stripes
            v.coerceIn(0, 255)
        }
        return LumaPatch(SIZE, SIZE, values)
    }
}
