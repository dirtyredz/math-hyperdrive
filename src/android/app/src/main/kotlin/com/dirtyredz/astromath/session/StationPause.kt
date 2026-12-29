package com.dirtyredz.astromath.session

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.players.*

@Composable
internal fun StationPause(title: String, vm: GameViewModel, leaveLabel: String = "Back to hub") {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val height = 412f * maxHeight.value / maxWidth.value
        val top = (height - 470f) / 2
        Illustration(Modifier.fillMaxSize(), height) {
            box(0f, 0f, 412f, height, 0f, 0xbc050921.toInt())
            panel(top, 470f, MINT)
            label("Paused", 206f, top + 48, 32f, GOLD)
            label(title, 206f, top + 91, 19f)
        }
        val settings = vm.settings
        PilotButton(top + 133, if (settings.muted) "Sound   OFF" else "Sound   ON", 51f, 310f) {
            val current = vm.settings
            vm.configure(current.copy(muted = !current.muted))
        }
        PilotButton(top + 208, if (settings.reduced) "Motion   OFF" else "Motion   ON", 51f, 310f) {
            val current = vm.settings
            vm.configure(current.copy(reduced = !current.reduced))
        }
        PilotButton(top + 296, "Resume", 51f, 310f, primary = true, action = vm::resume)
        PilotButton(top + 371, leaveLabel, 51f, 310f, action = vm::hub)
    }
}
