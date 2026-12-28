package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.math.spoken
import com.dirtyredz.astromath.drawing.*
import androidx.activity.compose.LocalActivity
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
import androidx.compose.ui.unit.dp
import com.dirtyredz.astromath.cockpit.jump.jump
import com.dirtyredz.astromath.shop.Sidekick

@Composable
internal fun CockpitScreen(
    flight: PatrolController,
    foreground: Boolean,
    companion: Sidekick,
    onPause: () -> Unit,
) {
    val window = checkNotNull(LocalActivity.current).window
    val cache = remember(flight) { FlightRenderCache() }
    val presented = remember(flight) { PresentedFrame(flight::viewPresented) }
    DisposableEffect(window, presented) {
        val stop = presented.listen(window)
        onDispose { stop() }
    }
    val teaching by remember(flight) {
        derivedStateOf {
            flight.frame
            flight.teaching
        }
    }
    val description by remember(flight) {
        derivedStateOf {
            flight.frame
            flight.description
        }
    }
    if (foreground) LaunchedEffect(flight) {
        while (true) withFrameNanos { flight.advanceFrame() }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val geometry = remember(maxWidth, maxHeight) { FlightGeometry(maxWidth.value, maxHeight.value) }
        Illustration(Modifier.fillMaxSize().pointerInput(flight, geometry) {
            awaitEachGesture {
                val first = awaitFirstDown(requireUnconsumed = false)
                if (first.isConsumed) return@awaitEachGesture
                val id = first.id.value
                val start = first.position
                val x = start.x / density
                val y = start.y / density
                val choice = flight.targetAt(geometry, x, y) ?: return@awaitEachGesture
                first.consume()
                flight.press(id, choice)
                try {
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == first.id } ?: break
                        if (change.isConsumed || (change.position - start).getDistance() > viewConfiguration.touchSlop) break
                        change.consume()
                        if (!change.pressed) {
                            flight.release(id)
                            break
                        }
                    }
                } finally {
                    flight.cancel()
                }
            }
        }.semantics { contentDescription = "$description. Flying with ${companion.title}" }, height = geometry.height) {
            flight.frame
            val refreshRate = window.decorView.display?.refreshRate ?: 0f
            flight.draw(this, cache, geometry, companion, refreshRate)?.let(presented::drawn)
        }
        geometry.pauseButton.control("Pause", onPause)
        if (teaching) {
            val action = if (flight.phase == Phase.RETRY) "Try again" else "Continue"
            geometry.teachingButton.control(action, flight::proceed)
        }
    }
}

@Composable
private fun ControlBounds.control(name: String, action: () -> Unit) {
    Box(Modifier.offset(left.dp, top.dp).size(width.dp, height.dp)
        .semantics { contentDescription = name }
        .clickable(role = Role.Button, onClick = action))
}

internal fun CockpitEngine.description(reduced: Boolean): String {
    if (phase == Phase.DONE) return "Patrol complete."
    val question = run.current
    return when {
        phase == Phase.AIM -> "${question.prompt}. Tap a numbered asteroid within " +
            "${deadline / 1000.0} seconds. ${question.choices.joinToString()}"
        phase == Phase.ARRIVAL -> "Asteroids approaching. ${question.prompt}."
        phase == Phase.GAME_OVER -> "Shields down! Restarting Sum Patrol."
        phase == Phase.MISS -> if (missKind == MissKind.TIMEOUT) "Asteroids incoming!" else "Shot missed. Asteroids incoming!"
        impact -> if (missKind == MissKind.TIMEOUT) "Time’s up! Shield hit!" else "Shield hit!"
        teaching -> "$missMessage. ${question.steps.spoken()}"
        jump(reduced).incoming -> "Next question. ${checkNotNull(run.next).prompt}."
        success == null -> "Next question."
        phase != Phase.JUMP && chain() != Chain.CLEAR -> "Sum Patrol"
        else -> "All clear! ${question.display(true)}"
    }
}
