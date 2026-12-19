package com.example.photostudio

import com.ykz.photostudio.Anchor
import com.ykz.photostudio.CropBox
import com.ykz.photostudio.PhotoFilter
import com.ykz.photostudio.coverScale
import com.ykz.photostudio.cropBox
import com.ykz.photostudio.nearestAnchor
import com.ykz.photostudio.outputSize
import com.ykz.photostudio.withBrightness
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EditorMathTest {
    // Crop
    @Test fun fullCropKeepsEverything() =
        assertEquals(CropBox(0, 0, 4000, 3000), cropBox(4000, 3000, null, 0))

    @Test fun squareCropOfLandscapeIsCentred() =
        assertEquals(CropBox(500, 0, 3000, 3000), cropBox(4000, 3000, 1f, 0))

    @Test fun cropRatioFlipsAfterQuarterTurn() =
        // A wide (2:1) result from a photo turned 90 degrees must be cut tall (1:2) from the source.
        assertEquals(CropBox(1250, 0, 1500, 3000), cropBox(4000, 3000, 2f, 1))

    @Test fun tallPhotoIsCutFromTopAndBottom() =
        assertEquals(CropBox(0, 500, 3000, 3000), cropBox(3000, 4000, 1f, 0))

    // Rotate
    @Test fun quarterTurnSwapsSize() {
        val box = CropBox(0, 0, 1500, 3000)
        assertEquals(1500 to 3000, outputSize(box, 0))
        assertEquals(3000 to 1500, outputSize(box, 1))
        assertEquals(1500 to 3000, outputSize(box, 2))
        assertEquals(3000 to 1500, outputSize(box, 3))
    }

    @Test fun noTiltNeedsNoEnlargement() =
        assertEquals(1f, coverScale(0f, 400f, 300f), 1e-4f)

    @Test fun squareAtFortyFiveDegrees() =
        assertEquals(1.4142f, coverScale(45f, 100f, 100f), 1e-3f)

    @Test fun tiltDirectionDoesNotMatter() =
        assertEquals(coverScale(20f, 400f, 300f), coverScale(-20f, 400f, 300f), 1e-4f)

    // Brightness
    @Test fun brightnessAddsOffsetToColourChannelsOnly() {
        val original = FloatArray(20)
        val result = withBrightness(original, 0.5f)
        assertEquals(127.5f, result[4], 1e-3f)
        assertEquals(127.5f, result[9], 1e-3f)
        assertEquals(127.5f, result[14], 1e-3f)
        assertEquals(0f, result[19], 1e-3f)   // alpha untouched
    }

    @Test fun brightnessDoesNotChangeTheOriginalFilter() {
        val before = PhotoFilter.SEPIA.matrix.copyOf()
        withBrightness(PhotoFilter.SEPIA.matrix, 0.4f)
        assertArrayEquals(before, PhotoFilter.SEPIA.matrix, 0f)
    }

    // Moving stickers
    @Test fun picksTheClosestItem() {
        val items = listOf(Anchor(1, 0.2f, 0.2f), Anchor(2, 0.8f, 0.8f))
        assertEquals(1, nearestAnchor(items, 0.25f, 0.25f))
        assertEquals(2, nearestAnchor(items, 0.7f, 0.9f))
    }

    @Test fun touchingEmptySpaceSelectsNothing() =
        assertNull(nearestAnchor(listOf(Anchor(1, 0.1f, 0.1f)), 0.9f, 0.9f))

    @Test fun overlappingItemsPickTheTopOne() =
        assertEquals(2, nearestAnchor(listOf(Anchor(1, 0.5f, 0.5f), Anchor(2, 0.5f, 0.5f)), 0.5f, 0.5f))

    @Test fun noItemsSelectsNothing() =
        assertNull(nearestAnchor(emptyList(), 0.5f, 0.5f))
}
