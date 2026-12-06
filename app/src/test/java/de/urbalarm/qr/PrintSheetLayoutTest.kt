package de.urbalarm.qr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrintSheetLayoutTest {

    private fun mm(v: Float) = PrintSheetLayout.mm(v)

    // Gleiche Maße wie PrintSheetStyle: 70 mm Code, 4 mm Ruhezone, Beschriftung, 8 mm Seitenrand
    private val layout = PrintSheetLayout(
        pageWidth = 595f,
        pageHeight = 842f,
        margin = mm(8f),
        minCellWidth = mm(70f) + 2 * mm(4f),
        minCellHeight = 16f + mm(2.5f) + mm(70f) + mm(2.5f) + 8f + 2 * mm(4f),
    )

    @Test
    fun `a4 fits six 7cm codes`() {
        assertEquals(2, layout.columns)
        assertEquals(3, layout.rows)
        assertEquals(6, layout.perPage)
    }

    @Test
    fun `four rooms plus master fit on one page`() {
        assertEquals(1, layout.pageCount(5))
        assertEquals(2, layout.pageCount(7))
        assertEquals(0, layout.pageCount(0))
    }

    @Test
    fun `cells stay inside the page margins`() {
        (0 until layout.perPage).map(layout::cell).forEach { cell ->
            assertTrue(cell.left >= mm(8f) - 0.01f)
            assertTrue(cell.left + cell.width <= 595f - mm(8f) + 0.01f)
            assertTrue(cell.top + cell.height <= 842f - mm(8f) + 0.01f)
            assertTrue("Zelle zu schmal für 7 cm", cell.width >= mm(70f))
        }
    }

    @Test
    fun `seventh item starts a new page at the top left`() {
        val cell = layout.cell(6)
        assertEquals(1, cell.page)
        assertEquals(layout.cell(0).left, cell.left, 0.01f)
        assertEquals(layout.cell(0).top, cell.top, 0.01f)
    }

    @Test
    fun `cut lines sit between columns and rows`() {
        assertEquals(1, layout.verticalCuts().size)
        assertEquals(2, layout.horizontalCuts().size)
    }
}
