package io.github.ar3ac.c4rds.ui.scan

import org.junit.Assert.assertEquals
import org.junit.Test

class SampleSizeTest {

    @Test
    fun smallImagesAreNotDownsampled() = assertEquals(1, calculateSampleSize(1080, 2048, 2048))

    @Test
    fun largePhotosAreBounded() {
        assertEquals(4, calculateSampleSize(8160, 6120, 2048))
        assertEquals(2, calculateSampleSize(8160, 6120, 4096))
    }
}
