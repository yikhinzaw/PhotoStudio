package com.ykz.photostudio

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

// Pure functions with no Android classes, so they can be unit tested on a laptop.

data class CropBox(val left: Int, val top: Int, val width: Int, val height: Int)

/** [ratio] is width / height of the finished picture, or null to keep the whole photo. */
enum class CropAspect(val label: String, val ratio: Float?) {
    FULL("Full", null),
    SQUARE("1:1", 1f),
    FOUR_THREE("4:3", 4f / 3f),
    THREE_FOUR("3:4", 3f / 4f),
    WIDE("16:9", 16f / 9f),
}

/** Centre crop of the source photo. Quarter turns swap width and height afterwards, so the ratio is flipped here. */
fun cropBox(width: Int, height: Int, outputRatio: Float?, quarterTurns: Int): CropBox {
    if (outputRatio == null) return CropBox(0, 0, width, height)
    val sourceRatio = if (quarterTurns % 2 != 0) 1f / outputRatio else outputRatio
    val current = width.toFloat() / height
    val cropW: Int
    val cropH: Int
    if (current > sourceRatio) {
        cropW = (height * sourceRatio).toInt().coerceAtLeast(1)
        cropH = height
    } else {
        cropW = width
        cropH = (width / sourceRatio).toInt().coerceAtLeast(1)
    }
    return CropBox((width - cropW) / 2, (height - cropH) / 2, cropW, cropH)
}

/** Size of the finished picture (before any scaling for the preview). */
fun outputSize(box: CropBox, quarterTurns: Int): Pair<Int, Int> =
    if (quarterTurns % 2 != 0) box.height to box.width else box.width to box.height

/** How much to enlarge the photo so a small tilt leaves no empty corners. */
fun coverScale(angleDegrees: Float, width: Float, height: Float): Float {
    val rad = Math.toRadians(angleDegrees.toDouble())
    val c = abs(cos(rad))
    val s = abs(sin(rad))
    return (c + s * max(width / height, height / width)).toFloat()
}

/** Adds [brightness] (-1..1) as a colour offset after the filter. Returns a copy. */
fun withBrightness(matrix: FloatArray, brightness: Float): FloatArray {
    val out = matrix.copyOf()
    val offset = brightness * 255f
    out[4] += offset
    out[9] += offset
    out[14] += offset
    return out
}

data class Anchor(val id: Int, val x: Float, val y: Float)

/** The item closest to a touch point (positions are fractions of the picture). Later items win ties. */
fun nearestAnchor(anchors: List<Anchor>, x: Float, y: Float, maxDistance: Float = 0.2f): Int? {
    val best = anchors.asReversed().minByOrNull { hypot(it.x - x, it.y - y) } ?: return null
    return if (hypot(best.x - x, best.y - y) <= maxDistance) best.id else null
}
