package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.drawing.*
import androidx.compose.runtime.*
import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.ProblemGenerator
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.ActiveGame
import com.dirtyredz.astromath.session.PatrolLaunch
import com.dirtyredz.astromath.session.RunCommit
import com.dirtyredz.astromath.shop.Sidekick

internal class PatrolController(
    player: Player,
    foreground: Boolean,
    private val now: () -> Long,
    private val reduced: () -> Boolean,
    private val play: (Cue) -> Unit,
    private val onComplete: (RunCommit) -> Unit,
) : ActiveGame {
    private val launch = PatrolLaunch(player)
    private val level = player.rank.level
    private val engine = CockpitEngine(
        RunEngine(ProblemGenerator().rankedPatrol(player.savedPatrols)), level, reduced()
    )
    private var resumed = false
    private var saved = false
    var phase by mutableStateOf(engine.phase)
        private set
    var frame by mutableLongStateOf(0)
        private set

    init {
        if (foreground) resume()
        play(Cue.START)
    }

    val current get() = engine.run.current
    val score get() = engine.run.score
    val age get() = engine.age
    val deadline get() = engine.deadline
    val shield get() = engine.shield
    val viewToken get() = engine.viewToken
    val teaching get() = engine.teaching
    val description get() = engine.description(reduced())

    override fun resume() {
        if (resumed || phase == Phase.DONE) return
        engine.resume(now())
        resumed = true
    }

    override fun pause() {
        if (!resumed) return
        advanceFrame()
        update { engine.settle() }
        if (phase == Phase.DONE) return
        resumed = false
        engine.pause()
    }

    fun targetAt(geometry: FlightGeometry, x: Float, y: Float) =
        if (resumed && phase == Phase.AIM) geometry.targetAt(x, y, engine.approach, reduced()) else null

    fun press(id: Long, choice: Int) {
        if (resumed) engine.down(id, choice)
    }

    fun cancel() = engine.cancel()
    fun release(id: Long) = update { engine.up(id) }
    fun proceed() = update { engine.proceed(reduced()) }
    fun advanceFrame() = update {}

    fun viewPresented(token: Int, agoMs: Long) {
        val shownAt = now() - agoMs
        update { engine.viewPresented(token, shownAt, reduced()) }
    }

    fun draw(art: Art, cache: FlightRenderCache, geometry: FlightGeometry, companion: Sidekick, refreshRate: Float): Int? {
        engine.refreshRate = refreshRate
        art.flightView(cache, engine, reduced(), geometry, level, companion)
        if (phase == Phase.AIM) engine.aimDrawn()
        if (phase == Phase.MISS) missDrawn()
        return if (engine.unpresented) viewToken else null
    }

    fun missDrawn() {
        if (resumed) engine.missDrawn(now())
    }

    private inline fun update(action: () -> Unit) {
        if (!resumed) return
        engine.tick(now(), reduced())
        action()
        frame++
        if (phase == engine.phase) return
        phase = engine.phase
        when (phase) {
            Phase.HIT, Phase.CORRECTED -> play(Cue.BOLT)
            Phase.MISS -> if (engine.missKind == MissKind.WRONG_SHOT) play(Cue.MISS)
            Phase.RETRY, Phase.REVEAL, Phase.GAME_OVER -> play(Cue.KNOCK)
            Phase.DONE -> {
                resumed = false
                onComplete(RunCommit(launch, score))
            }
            Phase.ARRIVAL, Phase.AIM, Phase.JUMP -> Unit
        }
    }

    override fun saveSucceeded() {
        if (phase != Phase.DONE || saved) return
        saved = true
        play(Cue.COMPLETE)
    }
}
