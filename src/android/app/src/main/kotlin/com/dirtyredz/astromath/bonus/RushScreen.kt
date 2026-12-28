package com.dirtyredz.astromath.bonus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.GameViewModel
import com.dirtyredz.astromath.shop.sidekick

@Composable
private fun BoxWithConstraintsScope.Action(
    layout: RushLayout, y: Float, title: String, primary: Boolean = true, enabled: Boolean = true,
    x: Float = 24f, width: Float = 364f, results: Boolean = false, action: () -> Unit,
) {
    val lit = primary && enabled
    Illustration(place(x, y, width, layout.touch).semantics { contentDescription = title }
        .clickable(enabled = enabled, role = Role.Button, onClick = action), layout.touch, width) {
        if (results) {
            box(1f, 1f, width - 2, layout.touch - 2, 15f, if (lit) 0xfffff99d.toInt() else GLASS,
                if (lit) ICE else STEEL, 2f, if (lit) 0xffff961a.toInt() else INK)
            label(title, width / 2, layout.touch / 2, 21f, if (lit) INK else ICE, width - 16)
        } else {
            stationPanel(0f, 0f, width, layout.touch)
            if (title == "Pause") pauseBars(width / 2, layout.touch / 2)
            else label(title, width / 2, layout.touch / 2, 22f,
                if (lit) rushLight else if (enabled) ICE else 0xffb6c7db.toInt(), width - 16)
        }
    }
}

internal fun SemanticsPropertyReceiver.laneChoice(controller: RushController, index: Int, number: Int, token: Long) {
    contentDescription = "Choose ${number.ringLabel()}"
    selected = index == controller.selectedLane
    // Compose reports selected (not checked) to Android only for tabs.
    role = Role.Tab
    onClick {
        controller.steer(index, token)
        true
    }
}

@Composable
private fun BoxWithConstraintsScope.Rail(controller: RushController, layout: RushLayout) {
    val token = controller.gesture
    val game = controller.engine
    Box(place(20f, layout.rail, 372f, layout.touch).selectableGroup().pointerInput(token, layout) {
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            controller.steer(layout.lane(down.position.x / size.width), token)
            while (true) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                if (change.isConsumed) break
                change.consume()
                controller.steer(layout.lane(change.position.x / size.width), token)
                if (!change.pressed) break
            }
        }
    }) {
        game.ring.choices.forEachIndexed { i, n ->
            Box(this@Rail.place(layout.center(i) - 78, 0f, 116f, layout.touch).semantics {
                laneChoice(controller, i, n, token)
            })
        }
    }
}

private data class Controls(val phase: Wave, val choice: Int?, val locked: Boolean, val still: Boolean)

@Composable
internal fun RushScreen(controller: RushController, vm: GameViewModel, paused: Boolean = false) {
    val game = controller.engine
    val art = rememberRush()
    val active = vm.foreground && !paused
    val controls by remember(controller) {
        derivedStateOf {
            controller.frame
            Controls(game.phase, game.chosen, game.locked, game.still)
        }
    }
    val (phase, choice, locked) = controls
    if (phase == Wave.DONE) return
    if (active && game.animated) LaunchedEffect(controller) {
        while (true) withFrameNanos { controller.advanceFrame() }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val layout = remember(maxWidth, maxHeight) { RushLayout(maxWidth.value, maxHeight.value) }
        val detail = when (phase) {
            Wave.INTRO -> if (game.still) "Fly through the matching ring. Collect eight rings."
                else "Tap Fly through before the rings pass. Collect eight rings."
            Wave.WRONG -> "${game.failureHeading} ${game.ring.working}"
            Wave.MATCH -> "Ring collected!"
            else -> game.ring.choices.joinToString()
        }
        val prompt = game.ring.prompt + " ●".repeat(game.ring.dots)
        Illustration(Modifier.fillMaxSize().semantics {
            if (!paused) contentDescription = "Comet Rush. ${game.matches} of 8. $prompt. $detail"
        }, layout.height) {
            controller.frame
            rushScene(layout, game, controller.player.rank.level, art)
        }
        if (!active) return@BoxWithConstraints
        if (phase == Wave.INTRO) {
            Action(layout, layout.rail, "Start flight", action = controller::startFlight)
            Action(layout, layout.bottom, "Back to hub", false, action = vm::back)
            return@BoxWithConstraints
        }
        Action(layout, layout.bottom, "Pause", false, x = layout.pause, width = layout.touch, action = vm::pause)
        val width = layout.pause - 34
        if (phase == Wave.WRONG) {
            Action(layout, layout.bottom, "Try again", width = width, action = controller::retry)
        } else if (phase != Wave.MATCH) {
            if (!locked) Rail(controller, layout)
            val title = if (choice == null) "Fly through" else "Fly through ${choice.ringLabel()}"
            Action(layout, layout.bottom, title, enabled = !locked && choice != null, width = width, action = controller::fly)
        }
    }
}

@Composable
internal fun RushResults(vm: GameViewModel) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val layout = RushLayout(maxWidth.value, maxHeight.value)
        val session = vm.session
        val total = "${session.displayName(vm.player)} · ${session.bonusStars} stars total"
        val balance = "Shop points stay at ${session.shop.balance}."
        Illustration(Modifier.fillMaxSize().semantics {
            contentDescription = "Comet Rush. All 8 rings collected! +8 stars. $total. $balance"
        }, layout.height) {
            sky()
            group(0f, layout.height - 915) { city() }
            label("COMET RUSH", 206f, 46f, 29f, GOLD)
            val top = layout.rail - 390
            val scale = minOf(1f, (top - 70) / 200f)
            group(206f, (top + 70) / 2, scale) {
                glow(0f, 0f, 130f, BLUE)
                group(0f, 0f, 2.2f) { helmet(vm.player.cadet) }
                group(102f, 10f, .9f) { sidekick(session.shop.equipped) }
            }
            panel(top, 364f, MINT)
            label("All 8 rings collected!", 206f, top + 48, 27f, ICE, 336f)
            repeat(8) { label("★", 69.5f + it * 39, top + 115, 32f, GOLD) }
            label("+8 stars", 206f, top + 178, 45f, GOLD)
            label(total, 206f, top + 235, 21f, MINT, 330f)
            box(48f, top + 271, 316f, 2f, 1f, STEEL)
            label("Stars are for fun!", 206f, top + 304, 20f)
            label(balance, 206f, top + 336, 17f, SOFT, 324f)
        }
        Action(layout, layout.rail, "Play again", results = true, action = vm::start)
        Action(layout, layout.bottom, "Back to hub", false, results = true, action = vm::hub)
    }
}
