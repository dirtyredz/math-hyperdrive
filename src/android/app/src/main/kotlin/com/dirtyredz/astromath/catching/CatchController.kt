package com.dirtyredz.astromath.catching

import com.dirtyredz.astromath.hub.Station
import androidx.compose.runtime.*
import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.ProblemGenerator
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.*

internal class CatchController(
    val player: Player,
    foreground: Boolean,
    private val now: () -> Long,
    private val reduced: () -> Boolean,
    private val play: (Cue) -> Unit,
    private val complete: (RunCommit) -> Unit,
) : ActiveGame {
    private val launch = PatrolLaunch(player, station = Station.CATCH)
    val engine = CatchEngine(RunEngine(ProblemGenerator().rankedPatrol(player.savedPatrols)), reduced())
    private var last: Long? = null
    private var saved = false
    var frame by mutableLongStateOf(0L)
        private set

    init {
        if (foreground) resume()
        play(Cue.START)
    }

    override fun resume() {
        if (last != null || engine.done) return
        engine.motionOff(reduced())
        last = now()
        frame++
    }

    override fun pause() {
        advanceFrame()
        update { settle() }
        engine.release()
        last = null
    }

    fun advanceFrame() = update {}
    fun begin(x: Float) = update { begin(x) }
    fun drag(x: Float) = update { drag(x) }
    fun release() = update { release() }
    fun cancel() = update { cancel() }
    fun select(lane: Int) = update { select(lane) }
    fun submit() = update { submit() }
    fun proceed() = update { proceed() }

    private inline fun update(input: CatchEngine.() -> Unit) {
        val previous = last ?: return
        val time = now()
        last = time
        val before = engine.outcome
        engine.tick(time - previous)
        if (!engine.done && before == engine.outcome) engine.input()
        frame++
        if (engine.done) {
            last = null
            complete(RunCommit(launch, engine.run.score))
        } else if (before != engine.outcome && engine.outcome != null) {
            play(if (engine.solved) Cue.BOLT else Cue.KNOCK)
        }
    }

    override fun saveSucceeded() {
        if (!engine.done || saved) return
        saved = true
        play(Cue.COMPLETE)
    }
}
