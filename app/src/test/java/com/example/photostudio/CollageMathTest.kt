package com.example.photostudio

import com.ykz.photostudio.CellBox
import com.ykz.photostudio.MAX_COLLAGE_PHOTOS
import com.ykz.photostudio.PixelRect
import com.ykz.photostudio.cellRects
import com.ykz.photostudio.collageLayouts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class CollageMathTest {
    private fun area(c: CellBox) = (c.right - c.left) * (c.bottom - c.top)

    private fun overlap(a: CellBox, b: CellBox): Float {
        val w = min(a.right, b.right) - max(a.left, b.left)
        val h = min(a.bottom, b.bottom) - max(a.top, b.top)
        return max(0f, w) * max(0f, h)
    }

    @Test fun everyCountHasLayouts() {
        for (count in 1..MAX_COLLAGE_PHOTOS) assertTrue("count $count", collageLayouts(count).isNotEmpty())
    }

    @Test fun noLayoutsForUnsupportedCounts() {
        assertTrue(collageLayouts(0).isEmpty())
        assertTrue(collageLayouts(MAX_COLLAGE_PHOTOS + 1).isEmpty())
    }

    @Test fun eachLayoutHasOneCellPerPhoto() {
        for (count in 1..MAX_COLLAGE_PHOTOS) for (layout in collageLayouts(count)) {
            assertEquals("${layout.name} / $count", count, layout.cells.size)
        }
    }

    @Test fun cellsStayInsideTheCanvas() {
        for (count in 1..MAX_COLLAGE_PHOTOS) for (layout in collageLayouts(count)) for (c in layout.cells) {
            assertTrue(layout.name, c.left >= 0f && c.top >= 0f && c.right <= 1.0001f && c.bottom <= 1.0001f)
            assertTrue(layout.name, c.right > c.left && c.bottom > c.top)
        }
    }

    @Test fun cellsFillTheCanvasExactly() {
        for (count in 1..MAX_COLLAGE_PHOTOS) for (layout in collageLayouts(count)) {
            assertEquals(layout.name, 1f, layout.cells.sumOf { area(it).toDouble() }.toFloat(), 1e-4f)
        }
    }

    @Test fun cellsNeverOverlap() {
        for (count in 1..MAX_COLLAGE_PHOTOS) for (layout in collageLayouts(count)) {
            val cells = layout.cells
            for (i in cells.indices) for (j in i + 1 until cells.size) {
                assertTrue("${layout.name} $i/$j", overlap(cells[i], cells[j]) < 1e-5f)
            }
        }
    }

    @Test fun noGapMeansCellsTouchTheEdges() {
        val rects = cellRects(collageLayouts(2).first(), 1000f, 500f, 0f)
        assertEquals(PixelRect(0f, 0f, 500f, 500f), rects[0])
        assertEquals(PixelRect(500f, 0f, 1000f, 500f), rects[1])
    }

    @Test fun gapSeparatesNeighboursAndKeepsHalfAtTheEdge() {
        val rects = cellRects(collageLayouts(2).first(), 1000f, 500f, 20f)
        assertEquals(20f, rects[1].left - rects[0].right, 1e-3f)
        assertEquals(10f, rects[0].left, 1e-3f)
        assertEquals(10f, rects[0].top, 1e-3f)
        assertEquals(990f, rects[1].right, 1e-3f)
    }
}
