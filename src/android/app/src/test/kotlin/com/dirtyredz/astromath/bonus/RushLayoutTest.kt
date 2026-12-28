package com.dirtyredz.astromath.bonus

import org.junit.Assert.*
import org.junit.Test

class RushLayoutTest {
    @Test fun approachAndReturnKeepTheCometShipAndPanelClear() {
        for ((width, height) in listOf(320f to 569f, 412f to 915f, 1080f to 1920f)) {
            val layout = RushLayout(width, height)
            val game = RushEngine(RingCourse(1), false)
            game.start()
            with(layout) {
                assertTrue(cometY - 27 * cometScale > 164)
                repeat((Wave.APPROACH.duration + Wave.RETURN.duration).toInt()) {
                    val y = hoopY(game.depth)
                    val scale = hoopScale(game.depth)
                    assertTrue(cometY + 27 * cometScale < y - 61 * scale)
                    assertTrue(y + 77 * scale < ship - 52)
                    assertTrue(y + 77 * scale < rail - 46)
                    game.tick(1)
                }
                assertEquals(Wave.APPROACH, game.phase)
            }
        }
    }

    @Test fun railPauseAndConfirmationStayDistinctBelowTheRings() {
        for ((width, height) in listOf(320f to 569f, 360f to 800f, 412f to 915f, 1080f to 1920f)) {
            val layout = RushLayout(width, height)
            with(layout) {
                assertTrue(minOf(touch, pause - 34, 114f) * width / 412 >= 57.99f)
                assertTrue(rail + touch < bottom)
                assertTrue(bottom + touch < this.height)
                assertTrue(near + 77 < ship - 50)
                assertTrue(ship + 54 < rail - 46)
                assertTrue(near + 276 < bottom)
                for (lane in 0..2) for (dx in listOf(-57, 0, 57)) {
                    assertEquals(lane, layout.lane((center(lane) + dx - 20) / 372))
                }
            }
        }
    }
}
