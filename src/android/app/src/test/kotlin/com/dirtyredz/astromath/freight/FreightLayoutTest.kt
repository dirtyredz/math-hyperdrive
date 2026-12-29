package com.dirtyredz.astromath.freight

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.dirtyredz.astromath.players.Picture
import com.dirtyredz.astromath.players.Player
import org.junit.Assert.*
import org.junit.Test

class FreightLayoutTest {
    private val phone = FreightLayout(360f, 800f, false, false)
    private val board = FreightLayout(1080f, 1725f, true, false)

    @Test fun matchesApprovedSurfacesAfterFooter() {
        assertEquals(126f, phone.pitch, .01f)
        assertEquals(405f, phone.top, .01f)
        assertEquals(1308f, phone.foot, .01f)
        assertEquals(103f, board.pitch, .01f)
        assertEquals(283f, board.top, .01f)
        assertEquals(1030f, board.foot, .01f)
        assertFalse(board.hints)
        assertTrue(phone.hints)
    }

    @Test fun squareMapAndSeparateControlsOnTallCompactAndBoard() {
        for (still in listOf(true, false)) for (l in listOf(
            FreightLayout(360f, 800f, false, still), FreightLayout(320f, 569f, false, still),
            FreightLayout(412f, 780f, false, still), FreightLayout(1080f, 1846f, true, still),
            FreightLayout(1080f, 1725f, true, still),
        )) with(l) {
            fun checkBounds(rect: Rect) {
                assertTrue("$rect in $height", rect.left >= 0 && rect.top >= 0 && rect.right <= 720 && rect.bottom <= height)
                assertTrue("$rect at $unit", rect.width * unit >= 47.99f && rect.height * unit >= 47.99f)
            }
            assertTrue(equation + equationHalf < top - 68)
            assertTrue(end + 68 < foot - 50)
            assertTrue(lessonTop > pause.bottom && lessonTop + 850 < height)
            assertTrue(sharedY > 0 && sharedRetry.bottom < height)
            checkBounds(button(retry))
            checkBounds(button(sharedRetry))
            for (row in 0..6) for (col in 0..4) {
                val head = Cell(col, row)
                val p = point(head)
                assertEquals(head, cell(p))
                assertEquals(pitch, point(head.adjacent(Direction.RIGHT)).x - p.x, .001f)
                assertEquals(pitch, point(head.adjacent(Direction.DOWN)).y - p.y, .001f)
                val targets = arrows.values + action + pause + Direction.entries.filter {
                    val to = head.adjacent(it)
                    to.column in 0..4 && to.row in 0..6
                }.map {
                    adjacent(head, it).also { rect -> assertTrue(point(head.adjacent(it)) in rect) }
                }
                targets.forEachIndexed { i, rect ->
                    checkBounds(rect)
                    for (other in targets.take(i)) {
                        val w = minOf(rect.right, other.right) - maxOf(rect.left, other.left)
                        val h = minOf(rect.bottom, other.bottom) - maxOf(rect.top, other.top)
                        assertTrue("$rect overlaps $other", w < .001f || h < .001f)
                    }
                }
            }
        }
    }

    @Test fun fastDiagonalCrossingsHaveCardinalOrderAndShortSwipesUseDominantAxis() {
        val steps = mutableListOf<Direction>()
        phone.trace(phone.point(Cell(0, 4)), phone.point(Cell(3, 2)), steps::add)
        assertEquals(listOf(Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.UP, Direction.RIGHT), steps)
        assertEquals(Direction.LEFT, swipe(Offset(-30f, 19f), 16f))
        assertEquals(Direction.DOWN, swipe(Offset(15f, 17f), 16f))
        assertNull(swipe(Offset(3f, -7f), 16f))
    }

    @Test fun heldDragSubmitsOnArrivalAndDiscardsTheRestOfTheTrace() {
        val game = FreightController(Player("Test", Picture.SHIP), true, { 0L }, { false }, {}, {}, {})
        val g = game.engine
        val drag = FreightInput(game, g.token)
        drag.start()
        val path = g.board.path()
        path.forEach { assertTrue(drag.append(it)) }
        assertTrue(drag.append(Direction.DOWN))
        repeat(path.size * 7) { drag.advance(50f) }
        assertEquals(g.board.dock, g.train.head)
        assertEquals(FreightPhase.CHECK, g.phase)
        assertTrue(checkNotNull(g.submitted).correct)
        assertFalse(g.steering)
        assertFalse(drag.moving)
        assertFalse(drag.append(Direction.DOWN))
        drag.lift()
        assertEquals(10, g.run.score)
    }

    @Test fun liftFinishesOnlyCurrentCellAndBumperAndPauseInvalidateQueue() {
        val game = FreightController(Player("Test", Picture.SHIP), true, { 0L }, { false }, {}, {}, {})
        val g = game.engine
        val drag = FreightInput(game, g.token)
        drag.start()
        phone.trace(phone.point(g.board.start), phone.point(g.board.dock), drag::append)
        drag.advance(50f)
        assertEquals(.15f, drag.progress, .001f)
        drag.lift()
        repeat(20) { drag.advance(50f) }
        assertEquals(Cell(2, 5), g.train.head)
        assertFalse(g.steering)
        val pad = FreightInput(game, g.token)
        val aisle = g.board.path()[1]
        pad.steer(aisle)
        pad.steer(Direction.UP)
        pad.steer(aisle)
        repeat(20) { pad.advance(50f) }
        assertEquals(Direction.UP, g.train.bumper)
        assertEquals(Cell(2, 5).adjacent(aisle), g.train.head)
        val stale = FreightInput(game, g.token)
        stale.steer(aisle)
        game.pause()
        game.resume()
        repeat(10) { stale.advance(50f) }
        assertEquals(Cell(2, 5).adjacent(aisle), g.train.head)
    }
}
