package de.urbalarm.qr

import android.graphics.Color

// Maße und Farben für Ausdruck und QR-Grafik. QR-Codes sind unabhängig vom App-Theme immer
// schwarz auf weiß, sonst lesen manche Kameras sie schlecht.
internal object PrintSheetStyle {
    const val QR_DARK = Color.BLACK
    const val QR_LIGHT = Color.WHITE
    const val TEXT = Color.BLACK
    const val MUTED_TEXT = Color.DKGRAY
    const val CUT_LINE = Color.GRAY

    // A4 in PostScript-Punkten (1/72 Zoll)
    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842
    const val PAGE_MARGIN = 48f

    const val QR_SIZE = 280
    const val QR_MARGIN_MODULES = 1
    const val TITLE_SIZE = 30f
    const val HINT_SIZE = 12f
    const val BODY_SIZE = 14f
    const val TITLE_GAP = 16f
    const val HINT_GAP = 14f
    const val CUT_LINE_WIDTH = 1f
    const val CUT_DASH = 6f
}
