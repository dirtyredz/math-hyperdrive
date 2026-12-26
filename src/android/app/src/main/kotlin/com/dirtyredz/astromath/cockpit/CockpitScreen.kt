package com.dirtyredz.astromath.cockpit

import android.os.Build
import android.view.View
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dirtyredz.astromath.cockpit.jump.jump
import com.dirtyredz.astromath.session.GameViewModel

@Composable
fun CockpitScreen(vm: GameViewModel) {
    val flight = vm.flight
    val view = LocalView.current
    val teaching by remember(flight) {
        derivedStateOf {
            vm.frame
            flight.teaching
        }
    }
    val description by remember(flight) {
        derivedStateOf {
            vm.frame
            flight.description(vm.settings.reduced)
        }
    }
    if (vm.foreground) LaunchedEffect(flight) {
        while (true) withFrameNanos { vm.update() }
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
                if (flight.phase != Phase.AIM) return@awaitEachGesture
                val choice = geometry.targetAt(x, y, flight.approach, vm.settings.reduced)
                    ?: return@awaitEachGesture
                first.consume()
                flight.down(id, choice)
                try {
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == first.id } ?: break
                        if (change.isConsumed || (change.position - start).getDistance() > viewConfiguration.touchSlop) break
                        change.consume()
                        if (!change.pressed) {
                            vm.update { up(id) }
                            break
                        }
                    }
                } finally {
                    flight.cancel()
                }
            }
        }.semantics { contentDescription = description }, height = geometry.height) {
            vm.frame
            flightView(flight, vm.settings.reduced, geometry, vm.cadet.grade)
            if (flight.phase == Phase.MISS) vm.missDrawn()
            if (flight.phase == Phase.AIM && !flight.aimShown) view.afterFrame(vm::aimDrawn)
        }
        geometry.pauseButton.control("Pause", vm::pause)
        if (teaching) {
            val action = if (vm.phase == Phase.RETRY) "Try again" else "Continue"
            geometry.teachingButton.control(action) {
                vm.update { proceed(vm.settings.reduced) }
            }
        }
    }
}

// A slow first draw is still on the render thread when the draw block returns.
private fun View.afterFrame(action: () -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) viewTreeObserver.registerFrameCommitCallback(action)
    else post(action)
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
            "${deadline / 1000} seconds. ${question.choices.joinToString()}"
        phase == Phase.ARRIVAL -> "Asteroids approaching. ${question.prompt}."
        phase == Phase.GAME_OVER -> "Shields down! Restarting Sum Patrol."
        phase == Phase.MISS -> "Shot missed. Asteroid incoming!"
        impact -> if (run.wrong == null) "Time’s up! Shield hit!" else "Shield hit!"
        teaching -> missMessage
        jump(reduced).incoming -> "Next question. ${checkNotNull(run.next).prompt}."
        success == null -> "Next question."
        else -> "All clear! ${question.prompt} = ${question.answer}"
    }
}
