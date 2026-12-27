package io.github.ar3ac.c4rds.utils

import io.github.ar3ac.c4rds.data.model.CardEntity
import io.github.ar3ac.c4rds.ui.navigation.UriUtil

/**
 * Web links used to share a card. The card data goes in the fragment (after "#"), which browsers
 * never send to the server hosting the page.
 */
object ShareLink {
    private const val PAGE_URL = "https://ar3ac.github.io/c4rds-share/create"

    fun create(card: CardEntity): String =
        "$PAGE_URL/#name=${UriUtil.encode(card.name)}" +
            "&barcode=${UriUtil.encode(card.barcodeValue)}" +
            "&format=${UriUtil.encode(card.barcodeFormat)}" +
            "&owner=${UriUtil.encode(card.owner)}"

    /** Converts a share link to the c4rds:// form known by the navigation graph, or returns null. */
    fun toDeepLink(url: String): String? {
        val page = url.substringBefore('#').trimEnd('/')
        val data = url.substringAfter('#', "")
        return if (page == PAGE_URL && data.isNotEmpty()) "c4rds://create?$data" else null
    }
}
