package com.dirtyredz.astromath.freight

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.SystemClock
import android.view.MotionEvent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.dirtyredz.astromath.ComposeHost
import com.dirtyredz.astromath.Routes
import com.dirtyredz.astromath.players.Picture
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Wider than 9:16, so the play area has side margins.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w600dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FreightSwipeTest {
    @get:Rule val compose = ComposeHost()

    @Test fun onlySquaresOnTheBoardNextToTheEngineAreTapTargets() {
        val head = Cell(2, 6)
        assertEquals(Direction.UP, tap(Cell(2, 5), head))
        assertEquals(Direction.LEFT, tap(Cell(1, 6), head))
        assertEquals(Direction.RIGHT, tap(Cell(3, 6), head))
        assertEquals(Direction.DOWN, tap(Cell(2, 1), Cell(2, 0)))
        for (cell in listOf(head, Cell(1, 5), Cell(2, 4), Cell(2, 7))) assertNull("$cell", tap(cell, head))
        assertNull(tap(Cell(-1, 3), Cell(0, 3)))
        assertNull(tap(Cell(5, 3), Cell(4, 3)))
    }

    @Test fun queuedTapsAreJudgedFromWhereTheEngineThenStands() {
        val game = FreightController(Player("Test", Picture.SHIP), true, { 0L }, { false }, {}, {}, {})
        val g = game.engine
        val start = g.board.start
        val next = start.adjacent(Direction.UP)
        val input = FreightInput(game, g.token)
        fun arrive() = repeat(60) { input.advance(50f) }

        input.steerTo(next)
        input.steerTo(start.adjacent(Direction.LEFT))
        input.steer(Direction.DOWN)
        assertEquals(listOf(Direction.UP), input.lead)
        arrive()
        assertEquals("unreachable tap skipped, swipe kept", start, g.train.head)

        input.steerTo(next)
        input.steerTo(start)
        arrive()
        assertEquals("tap, then tap back", start, g.train.head)
        assertFalse(g.steering)
    }

    private inner class Stage {
        val vm = GameViewModel(GameViewModelTest.Guest(), { 0L }, Dispatchers.Unconfined,
            CoroutineScope(Dispatchers.Unconfined))
        val controller: FreightController
        val g: FreightEngine

        init {
            vm.visibility(true)
            vm.startFreight()
            controller = vm.game as FreightController
            g = controller.engine
            compose.show { Routes(Modifier.fillMaxSize(), vm, board = false, onTextInput = {}) }
        }

        private val view = compose.view
        private val canvas = Canvas(Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888))
        // The 450 dp wide play area is centred, leaving 75 dp on each side.
        val layout = FreightLayout(450f, 800f, false, false)

        init {
            frames(2)
        }

        fun frames(count: Int) = repeat(count) { compose.nodes { view.draw(canvas) } }
        fun px(x: Float, y: Float) = x * view.width / 600 to y * view.height / 800
        fun inside(x: Float, y: Float) = px(75 + x * layout.unit, y * layout.unit)
        fun square(cell: Cell) = layout.point(cell).let { inside(it.x, it.y) }

        fun send(from: Pair<Float, Float>, dy: Float = 0f) {
            val down = SystemClock.uptimeMillis()
            fun send(action: Int, y: Float) {
                val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, from.first, y, 0)
                view.dispatchTouchEvent(event)
                event.recycle()
            }
            send(MotionEvent.ACTION_DOWN, from.second)
            send(MotionEvent.ACTION_MOVE, from.second + dy)
            send(MotionEvent.ACTION_UP, from.second + dy)
        }

        fun touch(from: Pair<Float, Float>, dy: Float) {
            send(from, dy)
            frames(30)
        }
    }

    @Test fun aSecondTapOnTheSameSquareDoesNotStepPastIt() {
        with(Stage()) {
            val token = g.token
            controller.begin(token)
            g.board.path().dropLast(2).forEach { controller.move(it, token) }
            controller.release(token)
            frames(2)
            val below = g.board.dock.adjacent(Direction.DOWN)
            assertEquals(below.adjacent(Direction.DOWN), g.train.head)

            send(square(below))
            send(square(below))
            frames(60)

            assertEquals(below, g.train.head)
            assertNull(g.submitted)
        }
    }

    @Test fun swipesAndTapsSteerAndPauseStillTaps() = with(Stage()) {
        val start = g.board.start
        val next = start.adjacent(Direction.UP)

        touch(px(30f, 400f), -100f)
        assertEquals("margin", next, g.train.head)

        val cell = layout.point(Cell(0, 1))
        touch(inside(cell.x, cell.y), 100f)
        assertEquals("map, tracing back", start, g.train.head)

        touch(inside(layout.pad.center.x, layout.pad.center.y), -100f)
        assertEquals("pad", next, g.train.head)

        fun tapSquare(cell: Cell) = touch(square(cell), 0f)

        tapSquare(next)
        assertEquals("tap next square", next, g.train.head)

        tapSquare(start.adjacent(Direction.LEFT))
        assertEquals("diagonal tap", next, g.train.head)

        tapSquare(start)
        assertEquals("tap, tracing back", start, g.train.head)

        val pause = inside(layout.pause.center.x, layout.pause.center.y)
        touch(pause, 100f)
        assertEquals("swipe from Pause", start, g.train.head)
        assertEquals(Screen.FLIGHT, vm.screen)

        touch(pause, 0f)
        assertEquals(Screen.PAUSE, vm.screen)
    }
}
