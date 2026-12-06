package de.urbalarm.qr

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.TextPaint
import android.text.TextUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import de.urbalarm.R
import de.urbalarm.domain.model.MasterCode
import de.urbalarm.domain.model.Station
import java.io.OutputStream
import javax.inject.Inject

// Erzeugt das Druck-PDF: QR-Codes in exakt 7 x 7 cm, so viele pro A4-Seite wie hineinpassen,
// jeweils mit Ortsname darüber und Hinweis darunter. Der Master-Code kommt als letzter Eintrag
// dazu und ist an seiner Beschriftung erkennbar. Gestrichelte Linien zeigen, wo geschnitten wird.
class PrintSheetExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val qrRenderer: QrBitmapRenderer,
) {

    private data class PrintItem(val title: String, val hint: String, val payload: String)

    // Was gedruckt werden soll: alles oder ein einzelner Code, immer im selben Format
    sealed interface Selection {
        data class All(val stations: List<Station>, val masterCode: MasterCode) : Selection
        data class SingleStation(val station: Station) : Selection
        data class SingleMaster(val masterCode: MasterCode) : Selection
    }

    private val layout = PrintSheetLayout(
        pageWidth = PrintSheetStyle.PAGE_WIDTH.toFloat(),
        pageHeight = PrintSheetStyle.PAGE_HEIGHT.toFloat(),
        margin = PrintSheetStyle.PAGE_MARGIN,
        minCellWidth = PrintSheetStyle.CELL_MIN_WIDTH,
        minCellHeight = PrintSheetStyle.CELL_MIN_HEIGHT,
    )

    private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PrintSheetStyle.TEXT
        textSize = PrintSheetStyle.TITLE_SIZE
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    private val hintPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PrintSheetStyle.MUTED_TEXT
        textSize = PrintSheetStyle.HINT_SIZE
        textAlign = Paint.Align.CENTER
    }
    private val cutPaint = Paint().apply {
        color = PrintSheetStyle.CUT_LINE
        strokeWidth = PrintSheetStyle.CUT_LINE_WIDTH
        pathEffect = DashPathEffect(floatArrayOf(PrintSheetStyle.CUT_DASH, PrintSheetStyle.CUT_DASH), 0f)
    }

    // Ohne Glättung, damit die Modulkanten scharf bleiben
    private val qrPaint = Paint().apply { isFilterBitmap = false }

    // Schreibt direkt in eine vom Nutzer gewählte Datei (Storage Access Framework).
    fun exportTo(uri: Uri, selection: Selection) {
        val output = context.contentResolver.openOutputStream(uri) ?: error("Datei lässt sich nicht öffnen: $uri")
        output.use { export(selection, it) }
    }

    fun export(selection: Selection, output: OutputStream) {
        val items = when (selection) {
            is Selection.All -> selection.stations.map(::stationItem) + masterItem(selection.masterCode)
            is Selection.SingleStation -> listOf(stationItem(selection.station))
            is Selection.SingleMaster -> listOf(masterItem(selection.masterCode))
        }

        val document = PdfDocument()
        for (pageIndex in 0 until layout.pageCount(items.size)) {
            val pageInfo = PdfDocument.PageInfo.Builder(PrintSheetStyle.PAGE_WIDTH, PrintSheetStyle.PAGE_HEIGHT, pageIndex + 1).create()
            val page = document.startPage(pageInfo)
            drawCutLines(page.canvas)
            items.indices
                .filter { layout.cell(it).page == pageIndex }
                .forEach { drawItem(page.canvas, layout.cell(it), items[it]) }
            document.finishPage(page)
        }
        document.writeTo(output)
        document.close()
    }

    private fun stationItem(station: Station) =
        PrintItem(station.name, context.getString(R.string.print_station_hint), QrPayloadCodec.encode(station))

    private fun masterItem(masterCode: MasterCode) = PrintItem(
        context.getString(R.string.print_master_title),
        context.getString(R.string.print_master_hint),
        QrPayloadCodec.encode(masterCode),
    )

    private fun drawCutLines(canvas: Canvas) {
        val pageWidth = PrintSheetStyle.PAGE_WIDTH.toFloat()
        val pageHeight = PrintSheetStyle.PAGE_HEIGHT.toFloat()
        layout.verticalCuts().forEach { x -> canvas.drawLine(x, 0f, x, pageHeight, cutPaint) }
        layout.horizontalCuts().forEach { y -> canvas.drawLine(0f, y, pageWidth, y, cutPaint) }
    }

    private fun drawItem(canvas: Canvas, cell: PrintCell, item: PrintItem) {
        val centerX = cell.left + cell.width / 2f
        val qrSize = PrintSheetStyle.QR_SIZE
        val contentHeight = PrintSheetStyle.TITLE_SIZE + PrintSheetStyle.TITLE_GAP + qrSize +
            PrintSheetStyle.HINT_GAP + PrintSheetStyle.HINT_SIZE
        val textWidth = cell.width - 2 * PrintSheetStyle.QUIET_ZONE
        var y = cell.top + (cell.height - contentHeight) / 2f

        y += PrintSheetStyle.TITLE_SIZE
        canvas.drawText(ellipsize(item.title, titlePaint, textWidth), centerX, y, titlePaint)
        y += PrintSheetStyle.TITLE_GAP

        val bitmap = qrRenderer.renderForPrint(item.payload, PrintSheetStyle.PIXELS_PER_MODULE)
        canvas.drawBitmap(bitmap, null, RectF(centerX - qrSize / 2f, y, centerX + qrSize / 2f, y + qrSize), qrPaint)
        bitmap.recycle()
        y += qrSize + PrintSheetStyle.HINT_GAP + PrintSheetStyle.HINT_SIZE

        canvas.drawText(ellipsize(item.hint, hintPaint, textWidth), centerX, y, hintPaint)
    }

    private fun ellipsize(text: String, paint: TextPaint, width: Float): String =
        TextUtils.ellipsize(text, paint, width, TextUtils.TruncateAt.END).toString()
}
