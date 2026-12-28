package com.dirtyredz.astromath.catching

import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.*

internal class CatchController(
    player: Player,
    foreground: Boolean,
    now: () -> Long,
    reduced: () -> Boolean,
    play: (Cue) -> Unit,
    complete: (RunCommit) -> Unit,
) : StationController<CatchEngine>(Station.CATCH, ::CatchEngine, player, foreground, now, reduced, play, complete) {
    fun begin(x: Float) = update { begin(x) }
    fun drag(x: Float) = update { drag(x) }
    fun release() = update { release() }
    fun cancel() = update { cancel() }
    fun select(lane: Int) = update { select(lane) }
    fun submit() = update { submit() }
    fun proceed() = update { proceed() }
}
