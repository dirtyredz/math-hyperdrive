package com.dirtyredz.astromath.reactor

import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.*

internal class ReactorController(
    player: Player,
    foreground: Boolean,
    now: () -> Long,
    reduced: () -> Boolean,
    play: (Cue) -> Unit,
    complete: (RunCommit) -> Unit,
) : StationController<ReactorEngine>(
    Station.REPAIR, { run, still -> ReactorEngine(run, still) { play(Cue.KNOCK) } },
    player, foreground, now, reduced, play, complete,
) {
    fun select(socket: Socket, index: Int) = update { select(socket, index) }
    fun undo() = update { undo() }
    fun reset() = update { reset() }
    fun submit() = update { submit() }
    fun proceed() = update { proceed() }
}
