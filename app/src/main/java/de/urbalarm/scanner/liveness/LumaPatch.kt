package de.urbalarm.scanner.liveness

// Graustufen-Ausschnitt eines Kamerabilds (Werte 0..255), zeilenweise abgelegt.
class LumaPatch(
    val width: Int,
    val height: Int,
    val values: IntArray,
) {
    init {
        require(width > 0 && height > 0) { "Leerer Ausschnitt" }
        require(values.size == width * height) { "Größe passt nicht zu den Werten" }
    }

    operator fun get(x: Int, y: Int): Int = values[y * width + x]
}
