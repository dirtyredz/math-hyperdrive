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
    val laneTop = 218f
    val laneHeight = rim - laneTop

    fun planetY(question: Int, lane: Int, progress: Float): Float {
        val start = 263f + (question + lane) % 3 * 6f
        return start + (rim - RADIUS - start) * progress
    }

    companion object {
        const val RADIUS = 44f
        const val HALF_OPENING = 55f
        const val PARK = 141f
        fun laneX(question: Int, lane: Int) = 76f + lane * 130f + ((question + lane) % 3 - 1) * 4f
    }
}

internal enum class CatchImpact(val status: String) {
    EMPTY(CatchEngine.MISS), LAND("Pod landed"), MARK("Wrong pod!"), BREAK("Wrong pod!")
}

internal class CatchEngine(override val run: RunEngine, reduced: Boolean) : StationEngine {
    companion object {
        const val DROP = 6300L
        const val CRASH = 450L
        private const val MARK_AT = 180L
        private const val POP = 140L
        private const val BREAK_AT = 680L
        private const val CARD_AT = 1200L
        const val MISS = "Missed the catch!"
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
    private val missed get() = outcome == Attempt.RETRY || outcome == Attempt.REVEAL
    val impact: CatchImpact? get() = when {
        !missed || still || done -> null
        selected == null -> if (held < CRASH) CatchImpact.EMPTY else null
        held < MARK_AT -> CatchImpact.LAND
        held < BREAK_AT -> CatchImpact.MARK
        held < CARD_AT -> CatchImpact.BREAK
        else -> null
    }
    val crashProgress get() = held.toFloat() / CRASH
    val landProgress get() = held.toFloat() / MARK_AT
    val popProgress get() = ((held - MARK_AT).toFloat() / POP).coerceAtMost(1f)
    val breakProgress get() = (held - BREAK_AT).toFloat() / (CARD_AT - BREAK_AT)
    val teaching get() = missed && impact == null
    val dropping get() = !done && outcome == null
    val solved get() = outcome == Attempt.FIRST || outcome == Attempt.CORRECTED

    val progress get() = elapsed.toFloat() / DROP
    fun laneX(lane: Int) = CatchField.laneX(run.index, lane)

    override fun tick(ms: Long) {
        if (done || ms <= 0) return
        if (impact != null) {
            held += ms
            return
        }
        if (solved) {
            held += ms
            if (held >= HOLD) advance()
            return
        }
        if (!dropping || still) return
        elapsed += minOf(ms, DROP - elapsed)
        if (elapsed == DROP) {
            resolve((0..2).firstOrNull { abs(laneX(it) - basket) <= CatchField.HALF_OPENING })
        }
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
        if (missed) held = CARD_AT
        still = value
        if (dropping) resetDrop()
    }

    fun select(lane: Int) {
        if (!still || !dropping || lane !in 0..2) return
        selected = lane
        basket = laneX(lane)
    }

    fun submit() {
        if (still && dropping) selected?.let(::resolve)
    }

    private fun resolve(lane: Int?) {
        release()
        selected = lane
        outcome = run.answer(lane?.let { run.current.choices[it] })
    }

    fun proceed() {
        if (!teaching) return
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
