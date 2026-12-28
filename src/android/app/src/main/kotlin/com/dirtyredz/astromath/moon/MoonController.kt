package com.dirtyredz.astromath.moon

import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.*

internal class MoonController(
    player: Player,
    foreground: Boolean,
    now: () -> Long,
    reduced: () -> Boolean,
    play: (Cue) -> Unit,
    complete: (RunCommit) -> Unit,
) : StationController<MoonEngine>(Station.MOON, ::MoonEngine, player, foreground, now, reduced, play, complete) {
    fun begin() = update { begin() }
    fun aim(lane: Int?) = update { aim(lane) }
    fun release() = update { release() }
    fun cancel() = update { cancel() }
    fun select(lane: Int) = update { select(lane) }
    fun submit() = update { submit() }
    fun proceed() = update { proceed() }
}
