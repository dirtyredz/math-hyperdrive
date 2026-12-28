package com.dirtyredz.astromath.catching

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
import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.GameViewModel

private fun Modifier.slider(controller: CatchController) = pointerInput(controller) {
    awaitEachGesture {
        val down = awaitFirstDown()
        val unit = size.width / 380f
        down.consume()
        controller.begin(16f + down.position.x / unit)
        try {
            while (true) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                if (change.isConsumed) break
                change.consume()
                controller.drag(16f + change.position.x / unit)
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
internal fun CatchScreen(controller: CatchController, vm: GameViewModel, paused: Boolean = false) {
    val game = controller.engine
    val foreground = vm.foreground && !paused
    val companion = vm.session.shop.equipped
    val animate by remember(controller) {
        derivedStateOf {
            controller.frame
            game.solved || (game.dropping && !game.still)
        }
    }
    if (foreground && animate) LaunchedEffect(controller) {
        while (true) withFrameNanos { controller.advanceFrame() }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val field = remember(maxWidth, maxHeight) { CatchField(412f * maxHeight.value / maxWidth.value) }
        val controls by remember(controller) {
            derivedStateOf {
                controller.frame
                Triple(game.run.index, game.outcome, game.selected)
            }
        }
        val (index, outcome, selected) = controls
        if (game.done) return@BoxWithConstraints
        val question = game.run.current
        val detail = when {
            game.teaching -> "You chose ${game.run.wrong}. ${question.steps.joinToString(". ")}"
            game.solved -> question.display(true)
            else -> "${question.display(false)}. ${question.choices.joinToString()}"
        }
        Illustration(Modifier.fillMaxSize().semantics {
            if (!paused) contentDescription = "Planet Catch, question ${index + 1}. $detail"
        }, field.height) {
            controller.frame
            catchScene(field, game, controller.player, companion)
        }
        if (!foreground) return@BoxWithConstraints
        Box(place(337f, 10f, 62f, 62f).semantics { contentDescription = "Pause" }
            .clickable(role = Role.Button, onClick = vm::pause))
        when {
            game.teaching -> {
                val action = if (outcome == Attempt.RETRY) "Try again" else "Continue"
                Box(place(46f, field.actionY, 320f, 58f).semantics { contentDescription = action }
                    .clickable(role = Role.Button, onClick = controller::proceed))
            }
            game.dropping && game.still -> {
                question.choices.forEachIndexed { lane, value ->
                    Box(place(CatchField.laneX(lane) - 56, 324f, 112f, field.rim - 304)
                        .semantics { contentDescription = "Choose $value" }
                        .clickable(role = Role.Button) { controller.select(lane) })
                }
                val title = if (selected == null) "Catch" else "Catch ${question.choices[selected]}"
                PilotButton(field.height - 91, title, primary = true, enabled = selected != null,
                    action = controller::submit)
            }
            game.dropping -> Box(place(16f, field.strip, 380f, 75f)
                .semantics { contentDescription = "Slide to catch" }.slider(controller))
        }
    }
}

@Composable
internal fun CatchPause(controller: CatchController, vm: GameViewModel) {
    CatchScreen(controller, vm, paused = true)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val height = 412f * maxHeight.value / maxWidth.value
        val top = (height - 470f) / 2
        Illustration(Modifier.fillMaxSize(), height) {
            box(0f, 0f, 412f, height, 0f, 0xbc050921.toInt())
            panel(top, 470f, MINT)
            label("Paused", 206f, top + 48, 32f, GOLD)
            label("Planet Catch", 206f, top + 91, 19f)
        }
        val settings = vm.settings
        PilotButton(top + 133, if (settings.muted) "Sound   OFF" else "Sound   ON", 51f, 310f) {
            vm.configure(settings.copy(muted = !settings.muted))
        }
        PilotButton(top + 208, if (settings.reduced) "Motion   OFF" else "Motion   ON", 51f, 310f) {
            vm.configure(settings.copy(reduced = !settings.reduced))
        }
        PilotButton(top + 296, "Resume", 51f, 310f, primary = true, action = vm::resume)
        PilotButton(top + 371, "Back to hub", 51f, 310f, action = vm::hub)
    }
}
