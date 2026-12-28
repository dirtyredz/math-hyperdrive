package com.dirtyredz.astromath.reactor

import com.dirtyredz.astromath.math.spoken
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import com.dirtyredz.astromath.drawing.Illustration
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.players.place
import com.dirtyredz.astromath.session.GameViewModel

@Composable
private fun BoxWithConstraintsScope.Control(
    target: Target, title: String, enabled: Boolean = true, action: () -> Unit,
) {
    Box(place(target.x, target.y, target.w, target.h).semantics { contentDescription = title }
        .clickable(enabled = enabled, role = Role.Button, onClick = action))
}

private data class Controls(
    val puzzle: EquationPuzzle, val draft: Draft, val outcome: Attempt?, val canUndo: Boolean, val done: Boolean,
)

@Composable
internal fun ReactorScreen(controller: ReactorController, vm: GameViewModel, paused: Boolean = false) {
    val game = controller.engine
    val foreground = vm.foreground && !paused
    val state by remember(controller) {
        derivedStateOf {
            controller.frame
            Controls(game.puzzle, game.draft, game.outcome, game.canUndo, game.done)
        }
    }
    val (puzzle, draft, outcome) = state
    if (state.done) return
    if (foreground) LaunchedEffect(controller) {
        while (true) withFrameNanos { controller.advanceFrame() }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val layout = remember(maxWidth, maxHeight, game.teaching) {
            ReactorLayout(maxWidth.value, maxHeight.value, game.teaching)
        }
        val description = buildString {
            append("Reactor Repair, ${game.circuitHeading}. ")
            if (puzzle.lines.size > 1) append(puzzle.lines.first() + ". ")
            append(puzzle.row(game.displayed))
            if (game.teaching) append(". ${game.heading}. ${puzzle.problem.steps.spoken()}")
        }
        Illustration(Modifier.fillMaxSize().semantics {
            if (!paused) contentDescription = description
        }, layout.height) {
            controller.frame
            if (!game.done) reactorScene(layout, game, controller.player.rank.level)
        }
        if (!foreground) return@BoxWithConstraints
        Control(layout.pause, "Pause", action = vm::pause)
        if (game.teaching) {
            Control(layout.action, if (outcome == Attempt.RETRY) "Try again" else "Continue",
                action = controller::proceed)
        } else if (outcome == null) {
            key(puzzle) {
                for (socket in puzzle.sockets) repeat(puzzle.count(socket)) { i ->
                    val label = puzzle.fit(draft, socket, i).label(socket)
                    val mark = if (draft.label(socket) == label) ", selected" else ""
                    Control(layout.chip(socket, i, puzzle.signs.isEmpty()), "${socket.name} $label$mark") {
                        controller.select(socket, i)
                    }
                }
            }
            Control(layout.undo, "Undo", state.canUndo, controller::undo)
            Control(layout.reset, "Reset", draft != Draft(), controller::reset)
            Control(layout.submit, "Submit", game.complete, controller::submit)
        }
    }
}
