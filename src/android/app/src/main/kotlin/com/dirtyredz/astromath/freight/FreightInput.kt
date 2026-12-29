package com.dirtyredz.astromath.freight

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs

// Compare the times at which the segment crosses its next vertical and horizontal grid lines.
internal fun FreightLayout.trace(from: Offset, to: Offset, step: (Direction) -> Boolean) {
    var current = cell(from)
    val end = cell(to)
    val delta = to - from
    val horizontal = if (delta.x > 0) Direction.RIGHT else Direction.LEFT
    val vertical = if (delta.y > 0) Direction.DOWN else Direction.UP
    while (current != end) {
        val center = point(current)
        val x = if (current.column == end.column) Float.POSITIVE_INFINITY
            else (center.x + horizontal.dx * pitch / 2 - from.x) / delta.x
        val y = if (current.row == end.row) Float.POSITIVE_INFINITY
            else (center.y + vertical.dy * pitch / 2 - from.y) / delta.y
        val direction = if (x < y) horizontal else vertical
        if (!step(direction)) return
        current = current.adjacent(direction)
    }
}

internal fun swipe(delta: Offset, threshold: Float): Direction? = when {
    maxOf(abs(delta.x), abs(delta.y)) < threshold -> null
    abs(delta.x) > abs(delta.y) -> if (delta.x > 0) Direction.RIGHT else Direction.LEFT
    else -> if (delta.y > 0) Direction.DOWN else Direction.UP
}

internal fun tap(cell: Cell, head: Cell): Direction? =
    Direction.entries.firstOrNull { head.adjacent(it) == cell && cell.column in 0..4 && cell.row in 0..6 }

internal class FreightInput(private val controller: FreightController, val token: Long) {
    private val game get() = controller.engine
    private val queue = mutableStateListOf<Direction>()
    private var tracing = false
    var progress by mutableFloatStateOf(0f)
        private set
    val direction get() = queue.firstOrNull()
    val lead get() = queue.take(2)
    val moving get() = queue.isNotEmpty()

    fun start() {
        if (game.steering) return
        controller.begin(token)
        tracing = game.steering && game.token == token
    }

    fun append(d: Direction): Boolean {
        if (!tracing || token != game.token) return false
        queue.add(d)
        checkFront()
        return token == game.token
    }

    fun steer(d: Direction) {
        if (tracing || token != game.token) return
        if (!game.steering) controller.begin(token)
        if (game.steering) {
            queue.add(d)
            checkFront()
        }
    }

    private fun checkFront() {
        val next = direction ?: return
        if (!game.train.canMove(next)) {
            queue.clear()
            controller.move(next, token)
        }
    }

    fun lift() {
        if (!tracing) return
        tracing = false
        while (queue.size > 1) queue.removeAt(queue.lastIndex)
        if (!moving) controller.release(token)
    }

    fun advance(ms: Float) {
        if (!moving || token != game.token) return
        progress += ms.coerceIn(0f, 50f) * .003f
        if (progress < 1f) return
        controller.move(queue.removeAt(0), token)
        if (token != game.token) {
            queue.clear()
            tracing = false
            progress = 0f
            return
        }
        progress = if (moving) progress - 1 else 0f
        checkFront()
        if (!tracing && !moving) controller.release(token)
    }
}

// A drag from the resting engine traces a route. From anywhere else, a swipe, or a tap on a square next to
// the engine, steers one square.
// The touch surface also covers the letterbox margins around the rendered stage. It sees events before
// the buttons do and consumes only a swipe, so a tap still clicks and a swipe over a button steers.
internal fun Modifier.freightGestures(
    layout: FreightLayout,
    input: FreightInput,
    game: FreightEngine,
    stage: () -> Rect,
) =
    pointerInput(input, layout) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val bounds = stage()
            val scale = FreightLayout.WIDTH / bounds.width
            val corner = bounds.topLeft
            val origin = (down.position - corner) * scale
            val trace = layout.cell(origin) == game.train.head && !game.steering
            if (trace) input.start()
            var last = origin
            var dragging = trace
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.singleOrNull() ?: break
                    if (change.id != down.id || change.isConsumed || game.token != input.token) break
                    val point = (change.position - corner) * scale
                    val slop = viewConfiguration.touchSlop * scale
                    dragging = dragging || swipe(point - origin, slop) != null
                    if (dragging) change.consume()
                    if (trace) layout.trace(last, point, input::append)
                    last = point
                    if (!change.pressed) {
                        if (!trace) {
                            val direction = if (dragging) swipe(point - origin, slop)
                                else tap(layout.cell(origin), game.train.head)
                            direction?.let(input::steer)
                        }
                        break
                    }
                }
            } finally {
                if (trace) input.lift()
            }
        }
    }
