package com.ykz.photostudio

// Pure functions with no Android classes, so they can be unit tested on a laptop.

/** A cell as fractions (0..1) of the collage. */
data class CellBox(val left: Float, val top: Float, val right: Float, val bottom: Float)

data class CollageLayout(val name: String, val cells: List<CellBox>)

data class PixelRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top
}

const val MAX_COLLAGE_PHOTOS = 6

/** Equal columns and rows. */
private fun grid(cols: Int, rows: Int): List<CellBox> = buildList {
    for (r in 0 until rows) for (c in 0 until cols) {
        add(CellBox(c / cols.toFloat(), r / rows.toFloat(), (c + 1) / cols.toFloat(), (r + 1) / rows.toFloat()))
    }
}

/** Rows of equal height; each entry says how many equal cells that row holds. */
private fun rowsOf(vararg counts: Int): List<CellBox> = buildList {
    counts.forEachIndexed { r, n ->
        for (c in 0 until n) {
            add(CellBox(c / n.toFloat(), r / counts.size.toFloat(), (c + 1) / n.toFloat(), (r + 1) / counts.size.toFloat()))
        }
    }
}

/** Columns of equal width; each entry says how many equal cells that column holds. */
private fun columnsOf(vararg counts: Int): List<CellBox> = buildList {
    counts.forEachIndexed { c, n ->
        for (r in 0 until n) {
            add(CellBox(c / counts.size.toFloat(), r / n.toFloat(), (c + 1) / counts.size.toFloat(), (r + 1) / n.toFloat()))
        }
    }
}

/** The layouts on offer for [count] photos (1 to 6). Cells fill the whole canvas with no overlap. */
fun collageLayouts(count: Int): List<CollageLayout> = when (count) {
    1 -> listOf(CollageLayout("Single", grid(1, 1)))
    2 -> listOf(
        CollageLayout("Side by side", columnsOf(1, 1)),
        CollageLayout("Stacked", rowsOf(1, 1)),
        CollageLayout("Wide left", listOf(CellBox(0f, 0f, .65f, 1f), CellBox(.65f, 0f, 1f, 1f))),
    )
    3 -> listOf(
        CollageLayout("Columns", columnsOf(1, 1, 1)),
        CollageLayout("Rows", rowsOf(1, 1, 1)),
        CollageLayout("Big left", listOf(CellBox(0f, 0f, .6f, 1f), CellBox(.6f, 0f, 1f, .5f), CellBox(.6f, .5f, 1f, 1f))),
        CollageLayout("Big top", listOf(CellBox(0f, 0f, 1f, .6f), CellBox(0f, .6f, .5f, 1f), CellBox(.5f, .6f, 1f, 1f))),
    )
    4 -> listOf(
        CollageLayout("Grid", grid(2, 2)),
        CollageLayout(
            "Big top",
            listOf(CellBox(0f, 0f, 1f, .55f)) + columnsOf(1, 1, 1).map { it.copy(top = .55f + it.top * .45f, bottom = .55f + it.bottom * .45f) },
        ),
        CollageLayout(
            "Big left",
            listOf(CellBox(0f, 0f, .6f, 1f)) + rowsOf(1, 1, 1).map { it.copy(left = .6f, right = 1f) },
        ),
    )
    5 -> listOf(
        CollageLayout("2 over 3", rowsOf(2, 3)),
        CollageLayout("3 over 2", rowsOf(3, 2)),
    )
    6 -> listOf(
        CollageLayout("3 by 2", grid(3, 2)),
        CollageLayout("2 by 3", grid(2, 3)),
    )
    else -> emptyList()
}

/** Pixel rectangles for each cell. [gap] is the space between cells; half of it is also kept at the edges. */
fun cellRects(layout: CollageLayout, width: Float, height: Float, gap: Float): List<PixelRect> =
    layout.cells.map {
        PixelRect(
            it.left * width + gap / 2f,
            it.top * height + gap / 2f,
            it.right * width - gap / 2f,
            it.bottom * height - gap / 2f,
        )
    }
