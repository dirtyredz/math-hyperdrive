package com.dirtyredz.astromath.moon

import com.dirtyredz.astromath.math.spoken
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.dirtyredz.astromath.drawing.Illustration
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.GameViewModel

private fun Modifier.boots(controller: MoonController, route: MoonRoute) = pointerInput(controller, route) {
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        controller.begin()
        val unit = size.width / route.bootsWidth
        try {
            while (true) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                if (change.isConsumed) break
                change.consume()
                val delta = (change.position - down.position) / unit
                controller.aim(route.aim(delta.x, delta.y))
                if (!change.pressed) {
                    controller.release()
                    break
                }
            }
        } finally {
            controller.cancel()
        }
    }
}

@Composable
internal fun MoonScreen(controller: MoonController, vm: GameViewModel, paused: Boolean = false) {
    val game = controller.engine
    val foreground = vm.foreground && !paused
    val companion = vm.session.shop.equipped
    val controls by remember(controller) {
        derivedStateOf {
            controller.frame
            Triple(game.phase, game.selected, game.still)
        }
    }
    val (phase, selected, still) = controls
    if (phase == Hop.DONE) return
    if (foreground && phase.duration > 0) LaunchedEffect(controller) {
        while (true) withFrameNanos { controller.advanceFrame() }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val route = remember(maxWidth, maxHeight) { MoonRoute(412f * maxHeight.value / maxWidth.value) }
        val question = game.run.current
        val detail = when {
            phase == Hop.TEACH -> "You chose ${game.run.wrong}. ${question.steps.spoken()}"
            game.collected -> question.display(true)
            else -> "${question.display(false)}. ${question.choices.joinToString()}"
        }
        Illustration(Modifier.fillMaxSize().semantics {
            if (!paused) contentDescription = "Moon Hop, question ${game.run.index + 1}. $detail"
        }, route.height) {
            controller.frame
            moonScene(route, game, controller.player, companion)
        }
        if (!foreground) return@BoxWithConstraints
        Box(place(337f, 10f, 62f, 62f).semantics { contentDescription = "Pause" }
            .clickable(role = Role.Button, onClick = vm::pause))
        when {
            phase == Hop.TEACH -> {
                val action = if (game.outcome == Attempt.RETRY) "Try again" else "Continue"
                Box(place(46f, route.actionY, 320f, 58f).semantics { contentDescription = action }
                    .clickable(role = Role.Button, onClick = controller::proceed))
            }
            phase == Hop.READY && still -> {
                route.rocks.forEachIndexed { lane, rock ->
                    Box(place(rock.x - 60f, rock.y - 6f, 120f, 92f)
                        .semantics { contentDescription = "Choose ${question.choices[lane]}" }
                        .clickable(role = Role.Button) { controller.select(lane) })
                }
                val title = if (selected == null) "Hop" else "Hop to ${question.choices[selected]}"
                PilotButton(route.actionY, title, 196f, 193f, primary = true, enabled = selected != null,
                    action = controller::submit)
            }
            phase == Hop.READY -> Box(place(route.boots.x, route.boots.y, route.bootsWidth, 110f)
                .semantics { contentDescription = "Drag from your boots" }.boots(controller, route))
        }
    }
}
