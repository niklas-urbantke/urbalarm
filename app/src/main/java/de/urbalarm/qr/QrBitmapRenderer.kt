package de.urbalarm.qr

import android.graphics.Bitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import javax.inject.Inject

class QrBitmapRenderer @Inject constructor() {

    // Fehlerkorrektur Q, damit auch ein etwas zerknitterter oder nass gewordener Ausdruck noch geht.
    fun render(content: String, sizePx: Int): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.Q,
            EncodeHintType.MARGIN to PrintSheetStyle.QR_MARGIN_MODULES,
            EncodeHintType.CHARACTER_SET to Charsets.UTF_8.name(),
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bitmap = createBitmap(matrix.width, matrix.height)
        for (x in 0 until matrix.width) {
            for (y in 0 until matrix.height) {
                bitmap[x, y] = if (matrix[x, y]) PrintSheetStyle.QR_DARK else PrintSheetStyle.QR_LIGHT
            }
        }
        return bitmap
    }
}
