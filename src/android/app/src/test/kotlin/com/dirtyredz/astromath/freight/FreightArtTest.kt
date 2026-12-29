package com.dirtyredz.astromath.freight

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import com.dirtyredz.astromath.drawing.Art
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FreightArtTest {
    private val bitmap = Bitmap.createBitmap(720, 1600, Bitmap.Config.ARGB_8888)
    private val phone = FreightLayout(360f, 800f, false, false)
    private val board = FreightLayout(1080f, 1725f, true, false)
    private val cream = 0xfffff9dd.toInt()
    private fun game(expression: Expression = Arithmetic(6, Op.ADD, 7)): FreightEngine {
        val q = RankedProblem(PatrolMix.forPatrol(0).first(), expression, emptyList())
        return FreightEngine(RunEngine(List(6) { q }), false)
    }

    private fun draw(g: FreightEngine, view: FreightLayout = phone) {
        bitmap.eraseColor(0)
        Art().render(Canvas(bitmap)) { freightScene(view, g) }
        g.presented(g.token)
    }

    private fun bounds(color: Int, x: Int, y: Int, w: Int, h: Int): Rect {
        val result = Rect()
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, x, y, w, h)
        for (i in pixels.indices) if (pixels[i] == color) {
            val a = x + i % w
            val b = y + i / w
            result.union(a, b, a + 1, b + 1)
        }
        return result
    }

    private fun FreightEngine.submit(wrong: Boolean) {
        board.path(wrong = wrong).forEach { move(it) }
        deliver()
    }

    private fun FreightEngine.play(ms: Int) {
        presented(token)
        repeat(ms / 50) { tick(50) }
        tick((ms % 50).toLong())
    }

    @Test fun entireLoadFallsBeforeTrainReversesAndLessonReplacesIt() {
        val g = game()
        repeat(2) {
            g.submit(true)
            draw(g)
            assertEquals("10 + 3 + 2 = 15", g.loadLine())
            for (x in listOf(153, 295, 437)) assertFalse(bounds(cream, x - 38, 808, 76, 74).isEmpty)
            g.play(900)
            g.play(780)
            draw(g)
            for (x in listOf(282, 424, 566)) assertFalse(bounds(cream, x - 44, 945, 88, 90).isEmpty)
            assertTrue(bounds(cream, 90, 805, 400, 77).isEmpty)
            g.play(220)
            g.play(800)
            draw(g)
            val outside = phone.point(g.train.behind(2))
            assertFalse(bounds(aqua, outside.x.toInt() - 55, outside.y.toInt() - 55, 110, 110).isEmpty)
            assertTrue(bounds(cream, 170, 945, 380, 90).isEmpty)
            g.play(400)
        }
        draw(g)
        assertEquals(FreightPhase.LESSON, g.phase)
        assertTrue(g.explanation().contains("Split 7 into 4 and 3. 6 + 4 = 10. 10 + 3 = 13"))
        repeat(13) {
            assertEquals(if (it < 6) aqua else amber, bitmap.getPixel(108 + it % 10 * 56, 689 + it / 10 * 62))
        }
        assertEquals(aqua, bitmap.getPixel(110, 1120))
        assertTrue(bounds(cream, 0, 0, 720, 1600).isEmpty)
    }

    @Test fun twoLinePromptsAndLargeNumbersStayInsideTheirPanels() {
        for (view in listOf(phone, board, FreightLayout(320f, 569f, false, true))) {
            val g = game(Quadratic(4, -9, -5))
            draw(g, view)
            val y = view.equation.toInt()
            val upper = bounds(snow, 30, y - 47, 440, 47)
            val lower = bounds(snow, 30, y, 440, 47)
            assertFalse(upper.isEmpty || lower.isEmpty)
            assertTrue(upper.bottom < lower.top && upper.left > 30 && lower.right < 470)
            val large = game(Arithmetic(990, Op.ADD, 9))
            draw(large, view)
            val center = view.point(large.board.crates.entries.first { it.value == 990 }.key)
            val digits = bounds(cream, center.x.toInt() - 44, center.y.toInt() - 40, 88, 80)
            assertTrue(digits.width() > 42 && digits.width() <= 78)
            large.submit(false)
            large.play(900)
            draw(large, view)
            assertFalse(bounds(aqua, 493, y - 43, 179, 86).isEmpty)
            assertEquals(FreightPhase.LOCKED, large.phase)
        }
    }

    @Test fun sevenCratesKeepTheirNumbersAndTheSharedLessonExplainsTheSubmittedSum() {
        val g = game(Arithmetic(990, Op.ADD, 9))
        val left = g.board.path()[1]
        val right = g.board.path()[5]
        repeat(2) {
            fun drive(d: Direction, count: Int) = repeat(count) { assertTrue(g.train.move(d)) }
            drive(Direction.UP, 1)
            drive(left, 2)
            drive(Direction.UP, 5)
            drive(right, 4)
            drive(Direction.DOWN, 5)
            drive(left, 2)
            drive(Direction.UP, 3)
            g.board.path(wrong = true).takeLast(4).forEach { g.move(it) }
            assertEquals(g.board.dock, g.train.head)
            assertTrue(g.train.crates.isEmpty())
            draw(g)
            val line = bounds(aqua, 0, 1252, 720, 45)
            assertTrue(line.width() > 400 && line.left > 10 && line.right < 710)
            g.deliver()
            draw(g)
            repeat(7) { i -> assertFalse(bounds(cream, 83 + i * 64, 830, 61, 55).isEmpty) }
            g.play(900)
            g.play(1000)
            g.play(1200)
        }
        draw(g, board)
        assertNull(g.makeTen())
        assertTrue(g.explanation().contains("990 + 9 = 999"))
        assertFalse(bounds(com.dirtyredz.astromath.drawing.GOLD, 80, 235, 560, 100).isEmpty)
    }

    @Test fun fiveCarsFollowIndividualTurnsAndWinCouplesTheSixth() {
        val g = game()
        repeat(5) {
            g.submit(false)
            g.play(900)
            g.play(1400)
        }
        g.board.path().take(7).forEach { g.move(it) }
        draw(g, board)
        for (i in 1..5) {
            val p = board.point(g.train.behind(i))
            val lights = bounds(aqua, p.x.toInt() - 39, p.y.toInt() - 39, 78, 78)
            assertFalse(lights.isEmpty)
            val horizontal = g.train.behind(i).row == g.train.behind(i + 1).row
            assertEquals(horizontal, lights.height() > lights.width())
            fun pixel(x: Int, y: Int) = bitmap.getPixel(
                (p.x + x * board.scale).toInt(), (p.y + y * board.scale).toInt())
            for (side in listOf(-40, 40)) for (along in listOf(-20, 20)) {
                assertEquals("car $i side $side along $along", aqua,
                    if (horizontal) pixel(along, side) else pixel(side, along))
                assertNotEquals("car $i rotated", aqua,
                    if (horizontal) pixel(side, along) else pixel(along, side))
            }
        }
        g.board.path().drop(7).forEach { g.move(it) }
        g.deliver()
        g.play(900)
        draw(g, board)
        assertEquals(6, g.cars)
        assertEquals(60, g.run.score)
        assertFalse(bounds(aqua, 220, 525, 280, 80).isEmpty)
    }
}
