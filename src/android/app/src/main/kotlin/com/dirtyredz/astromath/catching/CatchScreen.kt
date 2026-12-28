package com.dirtyredz.astromath.catching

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
import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.hub.Station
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

private data class CatchControls(
    val index: Int, val outcome: Attempt?, val selected: Int?, val impact: CatchImpact?, val still: Boolean,
)

@Composable
internal fun CatchScreen(controller: CatchController, vm: GameViewModel, paused: Boolean = false) {
    val game = controller.engine
    val foreground = vm.foreground && !paused
    val art = rememberCargo()
    val animate by remember(controller) {
        derivedStateOf {
            controller.frame
            game.impact != null || game.solved || (game.dropping && !game.still)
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
                CatchControls(game.run.index, game.outcome, game.selected, game.impact, game.still)
            }
        }
        val (index, outcome, selected, impact, still) = controls
        if (game.done) return@BoxWithConstraints
        val question = game.run.current
        val detail = when {
            impact != null -> game.run.wrong?.let { "${impact.status} You caught $it." } ?: impact.status
            game.teaching -> {
                val heading = game.run.wrong?.let { "You chose $it." } ?: CatchEngine.MISS
                "$heading ${question.steps.spoken()}"
            }
            game.solved -> "Pod caught! ${question.display(true)}"
            else -> {
                val hint = if (still) {
                    selected?.let { "Pod ${question.choices[it]} selected. Tap Catch." } ?: "Choose a pod, then tap Catch."
                } else "Slide the net to catch a pod."
                "${question.display(false)}. Pods ${question.choices.joinToString()}. $hint"
            }
        }
        Illustration(Modifier.fillMaxSize().semantics {
            if (!paused) contentDescription = "${Station.CATCH.title}, question ${index + 1}. $detail"
        }, field.height) {
            controller.frame
            catchScene(field, game, controller.player.rank.level, art)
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
            game.dropping && still -> {
                question.choices.forEachIndexed { lane, value ->
                    Box(place(game.laneX(lane) - 56, field.laneTop, 112f, field.laneHeight)
                        .semantics { contentDescription = "Choose pod $value" }
                        .clickable(role = Role.Button) { controller.select(lane) })
                }
                val title = if (selected == null) "Catch" else "Catch ${question.choices[selected]}"
                PilotButton(field.height - 91, title, primary = true, enabled = selected != null,
                    action = controller::submit)
            }
            game.dropping -> Box(place(16f, field.strip, 380f, 75f)
                .semantics { contentDescription = "Slide the net to catch a pod" }.slider(controller))
        }
    }
}
