package com.dirtyredz.astromath.bonus

import androidx.compose.runtime.*
import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.ActiveGame
import com.dirtyredz.astromath.storage.BonusReceipt

internal class RushController(
    val player: Player,
    foreground: Boolean,
    private val now: () -> Long,
    private val reduced: () -> Boolean,
    private val play: (Cue) -> Unit,
    private val complete: () -> Unit,
) : ActiveGame {
    val receipt = BonusReceipt(player.id)
    val engine = RushEngine(RingCourse(player.rank.level), reduced())
    private var last: Long? = if (foreground) now() else null
    private var saved = false
    var frame by mutableLongStateOf(0L)
        private set
    val selectedLane by derivedStateOf(structuralEqualityPolicy<Int?>()) {
        frame
        engine.lane
    }
    var gesture by mutableLongStateOf(0L)
        private set

    override fun resume() {
        if (last != null || engine.phase == Wave.DONE) return
        last = now()
        update { motionOff(reduced()) }
    }

    override fun pause() {
        gesture++
        update { settle() }
        last = null
    }

    private fun update(input: RushEngine.() -> Unit) {
        val previous = last ?: return
        val time = now()
        last = time
        val before = engine.phase
        engine.tick(time - previous)
        engine.input()
        frame++
        if (before == engine.phase) return
        when (engine.phase) {
            Wave.DONE -> {
                last = null
                complete()
            }
            Wave.MATCH -> play(Cue.BOLT)
            Wave.WRONG -> {
                if (engine.lane == null) gesture++
                play(Cue.KNOCK)
            }
            Wave.APPROACH -> if (before == Wave.INTRO) play(Cue.START)
            else -> Unit
        }
    }

    fun advanceFrame() = update {}
    fun startFlight() = update { start() }
    fun steer(lane: Int, token: Long) {
        if (token == gesture) update { steer(lane) }
    }
    fun fly() {
        if (!engine.steering || engine.lane == null) return
        gesture++
        update { fly() }
    }
    fun retry() = update { retry() }

    override fun saveSucceeded() {
        if (saved || engine.phase != Wave.DONE) return
        saved = true
        play(Cue.COMPLETE)
    }
}
