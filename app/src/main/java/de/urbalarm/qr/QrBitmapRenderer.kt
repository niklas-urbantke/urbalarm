package de.urbalarm.qr

import android.graphics.Bitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import javax.inject.Inject

class QrBitmapRenderer @Inject constructor() {

    // Für die Anzeige in der App: quadratisch in etwa der gewünschten Größe, mit schmalem Rand
    fun render(content: String, sizePx: Int): Bitmap = toBitmap(encode(content, sizePx, DISPLAY_MARGIN_MODULES))

    // Für den Druck: ohne Rand und mit ganzzahligen Pixeln pro Modul. So füllt der Code die
    // vorgesehene Fläche exakt aus, ZXing würde sonst bei krummen Größen innen auffüllen.
    fun renderForPrint(content: String, pixelsPerModule: Int): Bitmap {
        val modules = encode(content, 0, 0).width
        return toBitmap(encode(content, modules * pixelsPerModule, 0))
    }

    // Fehlerkorrektur Q, damit auch ein etwas zerknitterter oder nass gewordener Ausdruck noch geht.
    private fun encode(content: String, sizePx: Int, marginModules: Int): BitMatrix {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.Q,
            EncodeHintType.MARGIN to marginModules,
            EncodeHintType.CHARACTER_SET to Charsets.UTF_8.name(),
        )
        return QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    }

    private fun toBitmap(matrix: BitMatrix): Bitmap {
        val bitmap = createBitmap(matrix.width, matrix.height)
        for (x in 0 until matrix.width) {
            for (y in 0 until matrix.height) {
                bitmap[x, y] = if (matrix[x, y]) PrintSheetStyle.QR_DARK else PrintSheetStyle.QR_LIGHT
            }
        }
        return bitmap
    }

    private companion object {
        const val DISPLAY_MARGIN_MODULES = 1
    }
}
