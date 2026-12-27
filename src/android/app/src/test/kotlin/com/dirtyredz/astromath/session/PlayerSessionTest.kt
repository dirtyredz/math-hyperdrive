package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.players.Picture
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.shop.Shop
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerSessionTest {
    @Test
    fun `old bests follow roster then grade order and stay out of ranked standings`() {
        val ada = Player("Ada", Picture.SUN, id = "z")
        val ben = Player("Ben", Picture.MOON, id = "a")
        val benSecond = HistoricalBest(ben.id, 2, 40)
        val adaFifth = HistoricalBest(ada.id, 5, 72)
        val adaKindergarten = HistoricalBest(ada.id, 0, 20)
        val session = PlayerSession(ada, listOf(ada, ben), emptyMap(), listOf(benSecond, adaFifth, adaKindergarten), Shop())

        assertEquals(listOf(ada to adaKindergarten, ada to adaFifth, ben to benSecond), session.beforeRanks())
        assertEquals(null, session.best(ada))
    }
}
