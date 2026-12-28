package com.dirtyredz.astromath.catching

import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.session.StationEngine
import kotlin.math.abs

internal class CatchField(val height: Float) {
    val rim = height - 260f
    val strip = height - 95f
    val actionY = minOf(520f, height - 268f)
    val teachingRim = maxOf(rim, actionY + 158f)
    fun planetY(progress: Float) = 315f + (rim - RADIUS - 315f) * progress

    companion object {
        const val RADIUS = 44f
        const val HALF_OPENING = 55f
        const val PARK = 141f
        fun laneX(lane: Int) = 76f + lane * 130f
    }
}

internal class CatchEngine(override val run: RunEngine, reduced: Boolean) : StationEngine {
    companion object {
        const val TURN = 7200L
        const val RETURN = 900L
        const val HOLD = 1200L
    }

    var still = reduced
        private set
    var basket = CatchField.PARK
        private set
    var selected: Int? = null
        private set
    override var outcome: Attempt? = null
        private set
    override var done = false
        private set
    private var elapsed = 0L
    private var held = 0L
    private var dragging = false
    val teaching get() = outcome == Attempt.RETRY || outcome == Attempt.REVEAL
    val dropping get() = !done && outcome == null
    val solved get() = outcome == Attempt.FIRST || outcome == Attempt.CORRECTED

    // The start of the return interval is the exact bottom-to-rim crossing.
    private fun phase(lane: Int): Long {
        val firstCrossing = 1400L + ((lane + 1) % 3) * (TURN / 3)
        return (elapsed + TURN - firstCrossing) % TURN
    }

    val firstReturn get() = dropping && !still && run.index == 0 && !run.canRetry &&
        elapsed < TURN / 3 && returning(2)

    fun returning(lane: Int) = phase(lane) < RETURN
    fun progress(lane: Int) = (phase(lane) - RETURN).coerceAtLeast(0L).toFloat() / (TURN - RETURN)

    override fun tick(ms: Long) {
        if (done || ms <= 0) return
        if (solved) {
            held += ms
            if (held >= HOLD) advance()
            return
        }
        if (!dropping || still) return
        // Openings are narrower than lane spacing, so at most one lane can intersect.
        for (lane in 0..2) {
            if (abs(CatchField.laneX(lane) - basket) > CatchField.HALF_OPENING) continue
            val until = TURN - phase(lane)
            if (ms >= until) {
                elapsed += until
                resolve(lane)
                return
            }
        }
        elapsed += ms
    }

    fun begin(x: Float) {
        dragging = dropping && !still
        drag(x)
    }

    fun drag(x: Float) {
        if (dragging) basket = x.coerceIn(60f, 352f)
    }

    fun release() { dragging = false }

    fun cancel() {
        if (dragging) basket = CatchField.PARK
        release()
    }

    override fun motionOff(value: Boolean) {
        if (still == value) return
        still = value
        if (dropping) resetDrop()
    }

    fun select(lane: Int) {
        if (!still || !dropping || lane !in 0..2) return
        selected = lane
        basket = CatchField.laneX(lane)
    }

    fun submit() {
        if (still && dropping) selected?.let(::resolve)
    }

    private fun resolve(lane: Int) {
        release()
        selected = lane
        outcome = run.answer(run.current.choices[lane])
    }

    fun proceed() {
        when (outcome) {
            Attempt.RETRY -> resetDrop()
            Attempt.REVEAL -> if (!done) advance()
            else -> Unit
        }
    }

    // Leaving must not wait for the last catch display or Continue to make the round saveable.
    override fun settle() {
        release()
        val last = run.index == RankCatalog.QUESTIONS_PER_PATROL - 1
        if (!done && last && (solved || outcome == Attempt.REVEAL)) advance()
    }

    private fun advance() {
        done = run.advance()
        if (!done) resetDrop()
    }

    private fun resetDrop() {
        release()
        selected = null
        basket = CatchField.PARK
        outcome = null
        elapsed = 0
        held = 0
    }
}
