package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.hub.Station
import androidx.compose.runtime.*
import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.ProblemGenerator
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.game.Attempt

internal interface StationEngine {
    val run: RunEngine
    val outcome: Attempt?
    val done: Boolean
    fun tick(ms: Long)
    fun settle()
    fun motionOff(value: Boolean)
}

internal abstract class StationController<E : StationEngine>(
    station: Station,
    create: (RunEngine, Boolean) -> E,
    val player: Player,
    foreground: Boolean,
    private val now: () -> Long,
    private val reduced: () -> Boolean,
    private val play: (Cue) -> Unit,
    private val complete: (RunCommit) -> Unit,
    run: RunEngine = RunEngine(ProblemGenerator().rankedPatrol(player.savedPatrols)),
) : ActiveGame {
    private val launch = PatrolLaunch(player, station = station)
    val engine = create(run, reduced())
    protected val receipt by lazy { RunCommit(launch, engine.run.score) }
    private var last: Long? = null
    private var saved = false
    var frame by mutableLongStateOf(0L)
        private set

    init {
        if (foreground) resume()
        play(Cue.START)
    }

    final override fun resume() {
        if (last != null || engine.done) return
        val before = engine.outcome
        engine.motionOff(reduced())
        last = now()
        publish(before)
    }

    override fun pause() {
        update(leaving = true) { settle() }
        last = null
    }

    protected fun freezePresentation() {
        last = null
        engine.settle()
        frame++
    }

    fun advanceFrame() = update {}

    protected fun update(leaving: Boolean = false, input: E.() -> Unit) {
        val previous = last ?: return
        val time = now()
        last = time
        val before = engine.outcome
        engine.tick(time - previous)
        if (!engine.done && (leaving || before == engine.outcome)) engine.input()
        publish(before)
    }

    private fun publish(before: Attempt?) {
        frame++
        if (engine.done) {
            last = null
            complete(receipt)
        } else if (before != engine.outcome && engine.outcome != null) {
            play(if (engine.outcome == Attempt.FIRST || engine.outcome == Attempt.CORRECTED) Cue.BOLT else Cue.KNOCK)
        }
    }

    override fun saveSucceeded() {
        if (!engine.done || saved) return
        saved = true
        play(Cue.COMPLETE)
    }
}
