package com.ykz.photostudio

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import kotlin.math.min

/**
 * Draws the finished picture into a canvas of [outW] x [outH].
 * The preview and the saved file both use this, so what you see is what you get.
 * Order: crop, rotate, filter and brightness, frame, stickers, caption.
 */
fun Canvas.drawEdit(photo: Bitmap, state: EditorState, outW: Float, outH: Float) {
    val box = cropBox(photo.width, photo.height, state.crop.ratio, state.quarterTurns)
    val (naturalW, naturalH) = outputSize(box, state.quarterTurns)
    val k = outW / naturalW

    save()
    clipRect(0f, 0f, outW, outH)

    val photoPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(withBrightness(state.filter.matrix, state.brightness))
    }
    val halfW = box.width * k / 2f
    val halfH = box.height * k / 2f
    val cover = coverScale(state.straighten, naturalW.toFloat(), naturalH.toFloat())
    save()
    translate(outW / 2f, outH / 2f)
    rotate(state.straighten)
    scale(cover, cover)
    rotate(state.quarterTurns * 90f)
    drawBitmap(
        photo,
        Rect(box.left, box.top, box.left + box.width, box.top + box.height),
        RectF(-halfW, -halfH, halfW, halfH),
        photoPaint,
    )
    restore()

    if (state.frame != Frame.NONE) {
        val t = min(outW, outH) * state.frame.thickness
        val framePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = t
            color = state.frame.color
        }
        drawRect(t / 2f, t / 2f, outW - t / 2f, outH - t / 2f, framePaint)
    }

    val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    state.stickers.forEach { sticker ->
        stickerPaint.textSize = sticker.size * outW
        drawText(sticker.emoji, sticker.x * outW, sticker.y * outH + stickerPaint.textSize * 0.35f, stickerPaint)
    }

    if (state.caption.isNotBlank()) {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = outW * 0.08f
            textAlign = Paint.Align.CENTER
            setShadowLayer(textSize * 0.1f, 0f, 0f, Color.BLACK)
        }
        drawText(state.caption, state.captionX * outW, state.captionY * outH, textPaint)
    }
    restore()
}

fun renderEdit(photo: Bitmap, state: EditorState): Bitmap {
    val box = cropBox(photo.width, photo.height, state.crop.ratio, state.quarterTurns)
    val (w, h) = outputSize(box, state.quarterTurns)
    val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    Canvas(result).drawEdit(photo, state, w.toFloat(), h.toFloat())
    return result
}
