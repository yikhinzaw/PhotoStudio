package com.ykz.photostudio

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import kotlin.math.min

/** Draws the collage into a canvas of [outW] x [outH]. The preview and the saved file both use this. */
fun Canvas.drawCollage(state: CollageState, outW: Float, outH: Float) {
    drawColor(state.background.color)
    val layout = state.layout ?: return
    val rects = cellRects(layout, outW, outH, state.spacing * outW)
    val radius = state.corners * min(outW, outH)
    val paint = Paint(Paint.FILTER_BITMAP_FLAG)

    rects.forEachIndexed { index, cell ->
        val photo: Bitmap = state.photos.getOrNull(index) ?: return@forEachIndexed
        // Fill the cell, cutting the photo from the centre.
        val source = cropBox(photo.width, photo.height, cell.width / cell.height, 0)
        val target = RectF(cell.left, cell.top, cell.right, cell.bottom)
        save()
        clipPath(Path().apply { addRoundRect(target, radius, radius, Path.Direction.CW) })
        drawBitmap(
            photo,
            Rect(source.left, source.top, source.left + source.width, source.top + source.height),
            target,
            paint,
        )
        restore()
    }
}
