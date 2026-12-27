package io.github.ar3ac.c4rds.utils

import io.github.ar3ac.c4rds.data.model.CardEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ShareLinkTest {

    private val card = CardEntity(name = "Tigotà & Co #1", owner = "A B", barcodeValue = "50%+1", barcodeFormat = "CODE_128")

    @Test
    fun cardDataIsOnlyInTheFragment() {
        val link = ShareLink.create(card)
        assertEquals("https://ar3ac.github.io/c4rds-share/create/", link.substringBefore('#'))
        assertFalse(link.contains("?"))
        assertEquals("name=Tigot%C3%A0%20%26%20Co%20%231&barcode=50%25%2B1&format=CODE_128&owner=A%20B", link.substringAfter('#'))
    }

    @Test
    fun shareLinkBecomesDeepLink() {
        assertEquals("c4rds://create?" + ShareLink.create(card).substringAfter('#'), ShareLink.toDeepLink(ShareLink.create(card)))
        assertEquals("c4rds://create?name=A", ShareLink.toDeepLink("https://ar3ac.github.io/c4rds-share/create#name=A"))
    }

    @Test
    fun otherLinksAreIgnored() {
        assertNull(ShareLink.toDeepLink("https://ar3ac.github.io/c4rds-share/create/"))
        assertNull(ShareLink.toDeepLink("https://example.com/create/#name=A"))
        assertNull(ShareLink.toDeepLink("mycards://card/1"))
    }
}
