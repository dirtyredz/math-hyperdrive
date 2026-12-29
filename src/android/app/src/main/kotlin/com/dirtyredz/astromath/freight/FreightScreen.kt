package com.dirtyredz.astromath.freight

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.dirtyredz.astromath.drawing.Illustration
import com.dirtyredz.astromath.session.GameViewModel
import kotlinx.coroutines.CompletableDeferred

private fun Cell.address() = "column ${column + 1} row ${row + 1}"

internal fun FreightEngine.destination(d: Direction): String {
    val cell = train.head.adjacent(d)
    val crate = train.crates[cell]
    val detail = when {
        cell == train.predecessor -> "undo" + (train.trail.last().pickup?.let { " pickup $it" } ?: "")
        cell in board.shelves -> "shelf"
        cell.column !in 0..4 || cell.row !in 0..6 -> "wall"
        !train.canMove(d) -> "car"
        cell == board.dock -> "dock"
        crate != null -> "pick up $crate"
        else -> "open"
    }
    return "${d.name.lowercase()}, $detail"
}

internal fun FreightEngine.description(): String = buildString {
    append("Freight Snake. Question ${run.index + 1} of 6. ${prompt()}. ${run.score} points. ")
    append("$cars cars. Load ${train.load}. ")
    if (phase == FreightPhase.LESSON) append(explanation())
    else if (phase != FreightPhase.DRIVING) {
        append("${verdict()}. ${loadLine()}. ${guidance()}")
    } else {
        append("Engine ${train.head.address()}. Dock ${board.dock.address()}. ")
        append("${guidance()}. ")
        append("Crates: " + train.crates.entries.joinToString { (cell, n) -> "$n at ${cell.address()}" })
        append(". Shelves: " + board.shelves.joinToString { it.address() })
        append(". " + Direction.entries.joinToString(". ") { destination(it) })
    }
}

@Composable
private fun FreightLayout.Control(rect: Rect, title: String, enabled: Boolean = true,
                                  touch: Boolean = true, action: () -> Unit) {
    val bounds = Modifier.offset((rect.left * unit).dp, (rect.top * unit).dp)
        .size((rect.width * unit).dp, (rect.height * unit).dp)
    val target = bounds.semantics {
        contentDescription = title
        if (!touch || !enabled) {
            role = Role.Button
            if (!enabled) disabled() else onClick {
                action()
                true
            }
        }
    }
    Box(if (touch && enabled) target.clickable(role = Role.Button, onClick = action) else target)
}

@Composable
private fun FreightLayout.Actions(controller: FreightController, token: Long, pauseGame: () -> Unit) {
    val g = controller.engine
    if (g.phase == FreightPhase.DRIVING) controller.frame
    Control(pause, "Pause", action = pauseGame)
    when {
        g.phase == FreightPhase.LESSON -> {
            Control(button(if (g.makeTen() == null) sharedRetry else retry), "Try again") {
                controller.tryAgain(token)
            }
        }
        g.needsNext -> Control(action, "Next") { controller.next(token) }
        g.phase == FreightPhase.DRIVING -> {
            Control(action, "Deliver", g.canDeliver) { controller.deliver(token) }
            if (g.steering) return
            val head = g.train.head
            for ((d, rect) in arrows) {
                val detail = g.destination(d)
                val move: () -> Unit = {
                    if (!g.steering && g.train.head == head) controller.move(d, token)
                }
                Control(rect, "Move $detail", touch = g.still, action = move)
                if (g.train.canMove(d)) {
                    Control(adjacent(head, d), "Adjacent $detail", touch = g.still, action = move)
                }
            }
        }
    }
}

@Composable
internal fun FreightScreen(controller: FreightController, vm: GameViewModel, board: Boolean, paused: Boolean = false) {
    val active = vm.foreground && !paused
    val g = controller.engine
    val token by remember(controller) {
        derivedStateOf {
            controller.frame
            g.token
        }
    }
    if (g.done) return
    val input = remember(controller, token) { FreightInput(controller, token) }
    val painted = remember(input, active) { CompletableDeferred<Unit>() }
    if (active) {
        LaunchedEffect(painted) {
            painted.await()
            controller.presented(input.token)
            while (g.token == input.token && g.timed) {
                withFrameNanos { if (g.token == input.token) controller.advanceFrame() }
            }
        }
        if (input.moving) LaunchedEffect(input) {
            var last = withFrameNanos { it }
            while (input.moving && g.token == input.token) {
                withFrameNanos {
                    input.advance((it - last) / 1_000_000f)
                    last = it
                }
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val layout = remember(maxWidth, maxHeight, board, g.still) {
            FreightLayout(maxWidth.value, maxHeight.value, board, g.still)
        }
        val driving = g.phase == FreightPhase.DRIVING
        if (driving) controller.frame
        val description = if (active && !g.done) g.description() else null
        var surface = Modifier.fillMaxSize()
        if (description != null) surface = surface.semantics {
            contentDescription = description
            liveRegion = LiveRegionMode.Polite
        }
        if (active && driving && !g.still) surface = surface.freightGestures(layout, input, g)
        Illustration(surface, layout.height, 720f) {
            controller.frame
            if (input.token == g.token) {
                freightScene(layout, g, input)
                if (active && !painted.isCompleted) painted.complete(Unit)
            }
        }
        if (active && !g.done) key(input) {
            layout.Actions(controller, input.token, vm::pause)
        }
    }
}
