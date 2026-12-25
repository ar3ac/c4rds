package io.github.ar3ac.c4rds.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class UriUtilTest {

    /** Same semantics as android.net.Uri.decode, used by Navigation: "+" stays literal. */
    private fun decodeOnce(value: String) =
        java.net.URLDecoder.decode(value.replace("+", "%2B"), "UTF-8")

    @Test
    fun valuesSurviveASingleDecode() {
        listOf("ABC+123", "A B", "50% off", "100%", "a&b=c?d#e", "Tigotà", "content://x/a%3Ab%2Fc").forEach {
            assertEquals(it, decodeOnce(UriUtil.encode(it)))
        }
    }

    @Test
    fun routeNeverContainsRawPlus() {
        assertFalse(Screen.Add.createRoute(initialValue = "A B+C").contains("+"))
    }
}
