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

    // A4 in PostScript-Punkten
    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842
    val PAGE_MARGIN = PrintSheetLayout.mm(8f)

    // Der Code selbst ist exakt 7 x 7 cm, die weiße Ruhezone liegt im Zellenrand
    val QR_SIZE = PrintSheetLayout.mm(70f)
    val QUIET_ZONE = PrintSheetLayout.mm(4f)

    const val TITLE_SIZE = 16f
    const val HINT_SIZE = 8f
    val TITLE_GAP = PrintSheetLayout.mm(2.5f)
    val HINT_GAP = PrintSheetLayout.mm(2.5f)

    // Platzbedarf einer Zelle: Ruhezone rundherum plus Beschriftung oben und unten
    val CELL_MIN_WIDTH = QR_SIZE + 2 * QUIET_ZONE
    val CELL_MIN_HEIGHT = TITLE_SIZE + TITLE_GAP + QR_SIZE + HINT_GAP + HINT_SIZE + 2 * QUIET_ZONE

    // Pixel pro QR-Modul, damit der Druck auch bei 600 dpi scharf bleibt
    const val PIXELS_PER_MODULE = 16

    const val CUT_LINE_WIDTH = 0.5f
    const val CUT_DASH = 4f
}
