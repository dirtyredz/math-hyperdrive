package com.dirtyredz.astromath.moon

import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.session.StationEngine

internal enum class Hop(val duration: Long = 0) {
    READY, JUMP(950), BOUNCE(640), TEACH, GUIDE(950), LANDED(1100), RECENTER(460), DONE
}

internal class MoonEngine(override val run: RunEngine, reduced: Boolean) : StationEngine {
    var still = reduced
        private set
    var phase = Hop.READY
        private set
    var selected: Int? = null
        private set
    override var outcome: Attempt? = null
        private set
    private var elapsed = 0L
    private var dragging = false
    override val done get() = phase == Hop.DONE
    val progress get() = if (phase.duration == 0L) 0f else elapsed.toFloat() / phase.duration
    val collected get() = phase == Hop.LANDED || phase == Hop.RECENTER
    val cells get() = run.index + if (collected) 1 else 0

    private fun enter(next: Hop) {
        phase = next
        elapsed = 0
    }

    fun begin() {
        dragging = phase == Hop.READY && !still
    }

    fun aim(lane: Int?) {
        if (dragging) selected = lane?.takeIf { it in 0..2 }
    }

    fun cancel() {
        if (dragging) selected = null
        dragging = false
    }

    fun release() {
        if (!dragging) return
        dragging = false
        if (selected != null) enter(Hop.JUMP)
    }

    fun select(lane: Int) {
        if (still && phase == Hop.READY && lane in 0..2) selected = lane
    }

    fun submit() {
        if (still && phase == Hop.READY && selected != null) land()
    }

    private fun land() {
        outcome = run.answer(run.current.choices[checkNotNull(selected)])
        when (outcome) {
            Attempt.RETRY, Attempt.REVEAL -> enter(if (still) Hop.TEACH else Hop.BOUNCE)
            else -> enter(Hop.LANDED)
        }
    }

    fun proceed() {
        if (phase != Hop.TEACH) return
        if (outcome == Attempt.RETRY) reset()
        else {
            selected = run.current.choices.indexOf(run.current.answer)
            enter(if (still) Hop.LANDED else Hop.GUIDE)
        }
    }

    override fun tick(ms: Long) {
        if (phase.duration == 0L || ms <= 0) return
        elapsed += ms
        if (elapsed < phase.duration) return
        when (phase) {
            Hop.JUMP -> land()
            Hop.BOUNCE -> enter(Hop.TEACH)
            Hop.GUIDE -> enter(Hop.LANDED)
            Hop.LANDED -> if (still || run.next == null) advance() else enter(Hop.RECENTER)
            Hop.RECENTER -> advance()
            else -> Unit
        }
    }

    override fun motionOff(value: Boolean) {
        still = value
        if (!value) {
            if (phase == Hop.READY) selected = null
            return
        }
        when (phase) {
            Hop.JUMP -> land()
            Hop.BOUNCE -> enter(Hop.TEACH)
            Hop.GUIDE -> enter(Hop.LANDED)
            Hop.RECENTER -> advance()
            else -> Unit
        }
    }

    override fun settle() {
        cancel()
        if (!done && run.index == RankCatalog.QUESTIONS_PER_PATROL - 1 &&
            outcome != null && outcome != Attempt.RETRY) advance()
    }

    private fun advance() {
        if (run.advance()) enter(Hop.DONE) else reset()
    }

    private fun reset() {
        selected = null
        outcome = null
        enter(Hop.READY)
    }
}
