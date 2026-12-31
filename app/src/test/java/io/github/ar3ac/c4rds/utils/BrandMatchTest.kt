package io.github.ar3ac.c4rds.utils

import io.github.ar3ac.c4rds.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

    @Test
    fun recognizesBritishAndAmericanBrands() {
        mapOf(
            "Tesco Clubcard" to R.drawable.ic_brand_tesco,
            "Sainsbury's" to R.drawable.ic_brand_sainsburys,
            "Sainsbury\u2019s Nectar" to R.drawable.ic_brand_sainsburys,
            "Boots Advantage" to R.drawable.ic_brand_boots,
            "kroger" to R.drawable.ic_brand_kroger,
            "CVS Pharmacy" to R.drawable.ic_brand_cvs,
            "Walgreens" to R.drawable.ic_brand_walgreens
        ).forEach { (name, logo) -> assertEquals(name, logo, BrandHelper.getBrandInfo(name).iconResId) }
    }

    @Test
    fun similarNamesDoNotGetTheWrongLogo() {
        listOf("Tescoma", "Bootstrap", "CVSX").forEach { assertNull(it, BrandHelper.getBrandInfo(it).iconResId) }
    }
}
