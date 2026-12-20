package de.urbalarm.scanner

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QrFrameDecoderTest {

    private val decoder = QrFrameDecoder()
    private val payload = "urbalarm:4f1c2a90-1111-2222-3333-444455556666:0123456789abcdef0123456789abcdef"

    // Kamerabild nachbauen: grauer Hintergrund, Code an (x, y), Zeilen mit Überhang (rowStride)
    private fun frame(width: Int, height: Int, rowStride: Int, codeX: Int, codeY: Int, codeSize: Int): ByteArray {
        val hints = mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.Q, EncodeHintType.MARGIN to 4)
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, codeSize, codeSize, hints)
        val bytes = ByteArray(rowStride * height) { BACKGROUND }
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                val value = if (matrix[x, y]) DARK else LIGHT
                bytes[(codeY + y) * rowStride + codeX + x] = value
            }
        }
        return bytes
    }

    @Test
    fun `code in a camera frame is decoded with its position`() {
        val decoded = decoder.decode(frame(1280, 720, 1344, 500, 200, 300), 1280, 720, 1344)
        requireNotNull(decoded)
        assertEquals(payload, decoded.text)
        // Der gefundene Bereich liegt um den gezeichneten Code herum
        assertTrue(decoded.region.toString(), decoded.region.left in 480..560 && decoded.region.right in 740..820)
        assertTrue(decoded.region.toString(), decoded.region.top in 180..260 && decoded.region.bottom in 440..520)
    }

    @Test
    fun `frame without code returns null`() {
        assertNull(decoder.decode(ByteArray(640 * 480) { BACKGROUND }, 640, 480, 640))
    }

    private companion object {
        const val BACKGROUND: Byte = 110
        const val LIGHT: Byte = 210.toByte()
        const val DARK: Byte = 30
    }
}
