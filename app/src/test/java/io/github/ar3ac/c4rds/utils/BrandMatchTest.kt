package io.github.ar3ac.c4rds.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandMatchTest {

    @Test
    fun shortBrandsMatchWholeWordsOnly() {
        assertTrue(BrandHelper.containsWord("pam", "pam"))
        assertTrue(BrandHelper.containsWord("carta pam-panorama", "pam"))
        assertFalse(BrandHelper.containsWord("pamela", "pam"))
        assertFalse(BrandHelper.containsWord("craig", "crai"))
    }
}
