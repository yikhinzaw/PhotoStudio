package com.example.photostudio

import com.ykz.photostudio.fitWithin
import org.junit.Assert.assertEquals
import org.junit.Test

class SamplingTest {
    @Test fun smallImageIsUnchanged() = assertEquals(800 to 600, fitWithin(800, 600, 2048))
    @Test fun landscapeIsScaled() = assertEquals(2048 to 1536, fitWithin(4096, 3072, 2048))
    @Test fun portraitIsScaled() = assertEquals(1536 to 2048, fitWithin(3072, 4096, 2048))
    @Test fun thinImageKeepsOnePixel() = assertEquals(2048 to 1, fitWithin(10000, 1, 2048))
}
