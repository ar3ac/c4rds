package io.github.ar3ac.c4rds.ui.home

import io.github.ar3ac.c4rds.data.model.CardEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class MergeReorderedCardsTest {

    private fun card(id: Long) =
        CardEntity(id = id, name = "Card $id", barcodeValue = "$id", barcodeFormat = "CODE_128")

    private val all = (1L..5L).map(::card)

    @Test
    fun fullReorderIsApplied() {
        val result = mergeReorderedCards(all, all.reversed())
        assertEquals(listOf(5L, 4L, 3L, 2L, 1L), result.map { it.id })
        assertEquals(listOf(0, 1, 2, 3, 4), result.map { it.displayOrder })
    }

    @Test
    fun filteredReorderKeepsHiddenCardsInPlace() {
        val result = mergeReorderedCards(all, listOf(card(4), card(2)))
        assertEquals(listOf(1L, 4L, 3L, 2L, 5L), result.map { it.id })
        assertEquals(listOf(0, 1, 2, 3, 4), result.map { it.displayOrder })
    }

    @Test
    fun cardsNoLongerPresentAreIgnored() {
        val result = mergeReorderedCards(all, listOf(card(3), card(99), card(1)))
        assertEquals(listOf(3L, 2L, 1L, 4L, 5L), result.map { it.id })
    }
}
