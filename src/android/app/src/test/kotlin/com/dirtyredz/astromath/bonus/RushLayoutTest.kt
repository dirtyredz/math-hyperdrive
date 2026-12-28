package com.dirtyredz.astromath.bonus

import org.junit.Assert.*
import org.junit.Test

class RushLayoutTest {
    @Test fun approachAndExpiryKeepTheCometShipAndPanelClear() {
        for ((width, height) in listOf(320f to 569f, 360f to 800f, 412f to 915f, 1080f to 1700f, 1080f to 1920f)) {
            val layout = RushLayout(width, height)
            val game = RushEngine(RingCourse(1), false)
            game.start()
            with(layout) {
                assertTrue(cometTop > 164)
                assertTrue(cometScale > 0f)
                assertEquals(minOf(near - 40, 260 + (near - 260) * .54f), hoopY(0f), .001f)
                assertEquals(.58f, hoopScale(0f), .001f)
                var previous = 164f
                repeat(4400) {
                    val y = hoopY(game.depth)
                    assertTrue(y > previous)
                    previous = y
                    val radius = hoopRadius(game.depth)
                    assertTrue(cometBottom < y - radius)
                    assertTrue(y + radius < fighterTop)
                    assertTrue(y + radius < railTop)
                    game.tick(1)
                }
                assertEquals(Wave.WRONG, game.phase)
                game.tick(50000)
                assertEquals(near, hoopY(game.depth), .001f)
                assertEquals(1f, hoopScale(game.depth), .001f)
            }
        }
    }

    @Test fun railPauseAndConfirmationStayDistinctBelowTheRings() {
        for ((width, height) in listOf(320f to 569f, 360f to 800f, 412f to 915f, 1080f to 1700f, 1080f to 1920f)) {
            val layout = RushLayout(width, height)
            with(layout) {
                assertTrue(minOf(touch, pause - 34, 114f) * width / 412 >= 57.99f)
                assertTrue(rail + touch < bottom)
                assertTrue(bottom + touch < this.height)
                assertTrue(near + hoopRadius(1f) < fighterTop)
                assertTrue(fighterBottom < railTop)
                assertTrue(near + hoopRadius(1f) < cardTop)
                assertTrue(cardTop + 190 < bottom)
                for (lane in 0..2) for (dx in listOf(-57, 0, 57)) {
                    assertEquals(lane, layout.lane((center(lane) + dx - 20) / 372))
                }
            }
        }
    }
}
