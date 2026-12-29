package com.dirtyredz.astromath.freight

import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.math.ProblemGenerator
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.RunCommit
import com.dirtyredz.astromath.session.StationController

internal class FreightController(
    player: Player,
    foreground: Boolean,
    now: () -> Long,
    reduced: () -> Boolean,
    private val cue: (Cue) -> Unit,
    complete: (RunCommit) -> Unit,
    private val protect: (RunCommit) -> Unit,
) : StationController<FreightEngine>(
    Station.FREIGHT, { run, still -> FreightEngine(run, still) },
    player, foreground, now, reduced, cue, complete,
    RunEngine(ProblemGenerator().rankedPatrol(player.savedPatrols, nonnegative = true)),
) {
    private var protectedScore = false

    override fun pause() {
        freezePresentation()
        if (engine.finalResolved && !protectedScore) {
            protectedScore = true
            protect(receipt)
        }
    }

    fun presented(token: Long) {
        if (!engine.drawn && token == engine.token) update { this.presented(token) }
    }

    private fun input(rendered: Long, action: FreightEngine.() -> Unit) = update {
        if (token == rendered) action()
    }

    fun begin(token: Long) = input(token) { this.begin() }
    fun move(direction: Direction, token: Long) = input(token) { this.move(direction) }
    fun release(token: Long) = input(token) { this.release() }
    fun next(token: Long) = input(token) { this.next() }
    fun tryAgain(token: Long) = input(token) { this.tryAgain() }
    fun deliver(token: Long) = input(token) {
        if (canDeliver) {
            this.deliver()
            if (assisted) cue(if (checkNotNull(submitted).correct) Cue.BOLT else Cue.KNOCK)
        }
    }
}
