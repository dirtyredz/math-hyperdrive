package com.dirtyredz.astromath.freight

import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.session.StationEngine
import kotlin.random.Random

internal enum class FreightPhase(val duration: Long = 0) {
    DRIVING, CHECK(900), SPILL(1000), BACK_OUT(1200), LESSON, LOCKED(1400), DONE
}

internal data class Delivery(val crates: List<Int>, val target: Int) {
    val total = crates.sum()
    val correct = total == target
    val tooMuch = total > target
}

internal class FreightEngine(
    override val run: RunEngine,
    reduced: Boolean,
    private val random: Random = Random.Default,
) : StationEngine {
    var phase = FreightPhase.DRIVING
        private set
    override val done get() = phase == FreightPhase.DONE
    override var outcome: Attempt? = null
        private set
    val finalResolved get() = !done && run.next == null && outcome != null && outcome != Attempt.RETRY
    var assisted = false
        private set
    var board = newBoard()
        private set
    var train = TrainRoute(board, run.index)
        private set
    val cars get() = if (phase == FreightPhase.LOCKED) run.index + 1 else run.index
    var submitted: Delivery? = null
        private set
    var still = reduced
        private set
    var elapsed = 0L
        private set
    var token = 0L
        private set
    var drawn = false
        private set
    var steering = false
        private set

    val canDeliver get() = phase == FreightPhase.DRIVING && !steering && train.head == board.dock
    val needsNext get() = still && (phase == FreightPhase.SPILL || phase == FreightPhase.BACK_OUT)
    val timed get() = phase.duration > 0 && !needsNext
    val reverseSteps get() = when (phase) {
        FreightPhase.BACK_OUT -> if (still) 2f else elapsed.coerceAtMost(800L) / 400f
        FreightPhase.LESSON -> 2f
        else -> 0f
    }

    private fun newBoard() = FreightBoard(
        run.current.answer, late = run.index >= 4, reflected = random.nextBoolean(), variant = run.index,
    )

    fun begin() {
        if (!still && phase == FreightPhase.DRIVING) steering = true
    }

    fun move(direction: Direction) {
        if (phase == FreightPhase.DRIVING && !train.move(direction)) release()
    }

    fun release() {
        if (steering) settle()
    }

    fun deliver() {
        if (!canDeliver) return
        val delivery = Delivery(train.trail.mapNotNull { it.pickup }, run.current.answer)
        submitted = delivery
        if (!assisted) outcome = run.answer(delivery.total)
        if (still) showVerdict() else enter(FreightPhase.CHECK)
    }

    private fun showVerdict() {
        enter(if (checkNotNull(submitted).correct) FreightPhase.LOCKED else FreightPhase.SPILL)
    }

    fun presented(rendered: Long) {
        if (rendered == token) drawn = true
    }

    override fun tick(ms: Long) {
        if (!drawn || !timed) return
        elapsed += ms.coerceIn(0L, 50L)
        if (elapsed < phase.duration) return
        when (phase) {
            FreightPhase.CHECK -> showVerdict()
            FreightPhase.SPILL -> enter(FreightPhase.BACK_OUT)
            FreightPhase.BACK_OUT -> afterRejection()
            FreightPhase.LOCKED -> {
                if (run.advance()) enter(FreightPhase.DONE)
                else {
                    assisted = false
                    board = newBoard()
                    resetTrain()
                }
            }
            else -> Unit
        }
    }

    fun next() {
        if (!drawn || !needsNext) return
        if (phase == FreightPhase.SPILL) enter(FreightPhase.BACK_OUT) else afterRejection()
    }

    private fun afterRejection() {
        if (!assisted && outcome == Attempt.REVEAL) enter(FreightPhase.LESSON)
        else resetTrain()
    }

    fun tryAgain() {
        if (phase != FreightPhase.LESSON || !drawn) return
        assisted = true
        resetTrain()
    }

    private fun resetTrain() {
        if (!assisted) outcome = null
        train = TrainRoute(board, run.index)
        submitted = null
        enter(FreightPhase.DRIVING)
    }

    private fun enter(value: FreightPhase) {
        phase = value
        elapsed = 0L
        settle()
    }

    override fun settle() {
        steering = false
        drawn = false
        token++
    }

    override fun motionOff(value: Boolean) {
        if (still == value) return
        still = value
        settle()
        if (still && phase == FreightPhase.CHECK) showVerdict()
        if (still && phase == FreightPhase.BACK_OUT) elapsed = maxOf(elapsed, 800L)
    }
}
