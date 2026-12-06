package de.urbalarm.qr

import kotlin.math.floor

// Rasterberechnung für den Druck, rein rechnerisch und ohne Android-Abhängigkeit.
// Alle Maße in PostScript-Punkten (1/72 Zoll).
data class PrintCell(val page: Int, val left: Float, val top: Float, val width: Float, val height: Float)

class PrintSheetLayout(
    private val pageWidth: Float,
    private val pageHeight: Float,
    private val margin: Float,
    private val minCellWidth: Float,
    private val minCellHeight: Float,
) {
    val columns: Int = floor((pageWidth - 2 * margin) / minCellWidth).toInt().coerceAtLeast(1)
    val rows: Int = floor((pageHeight - 2 * margin) / minCellHeight).toInt().coerceAtLeast(1)
    val perPage: Int get() = columns * rows

    // Übriger Platz wird gleichmäßig auf die Zellen verteilt, so liegen die Schnittlinien mittig
    private val cellWidth = (pageWidth - 2 * margin) / columns
    private val cellHeight = (pageHeight - 2 * margin) / rows

    fun pageCount(items: Int): Int = if (items == 0) 0 else (items + perPage - 1) / perPage

    fun cell(index: Int): PrintCell {
        val page = index / perPage
        val slot = index % perPage
        return PrintCell(
            page = page,
            left = margin + (slot % columns) * cellWidth,
            top = margin + (slot / columns) * cellHeight,
            width = cellWidth,
            height = cellHeight,
        )
    }

    // Schnittlinien zwischen den belegten Spalten und Zeilen einer Seite
    fun verticalCuts(): List<Float> = (1 until columns).map { margin + it * cellWidth }

    fun horizontalCuts(): List<Float> = (1 until rows).map { margin + it * cellHeight }

    companion object {
        const val POINTS_PER_MM = 72f / 25.4f
        fun mm(value: Float): Float = value * POINTS_PER_MM
    }
}
