package io.github.ar3ac.c4rds.utils

import io.github.ar3ac.c4rds.data.model.CardEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class ShortcutSelectionTest {

    private fun card(id: Long, favorite: Boolean = false) =
        CardEntity(id = id, name = "Card $id", barcodeValue = "1", barcodeFormat = "CODE_128", favorite = favorite)

    @Test
    fun favoritesComeFirstThenListOrder() {
        val cards = listOf(card(1), card(2), card(3), card(4), card(5, favorite = true))
        assertEquals(listOf(5L, 1L, 2L, 3L), ShortcutHelper.selectShortcutCards(cards).map { it.id })
    }
}
