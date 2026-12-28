package com.dirtyredz.astromath.reactor

import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.session.StationEngine

internal class ReactorEngine(override val run: RunEngine, still: Boolean, private val onExplosion: () -> Unit = {}) : StationEngine {
    var still = still
        private set
    var clock = ReactorCountdown()
        private set
    val exploding get() = clock.danger == Danger.EXPLOSION
    val editing get() = !done && !exploding && outcome == null
    val repairs get() = run.index + if (!done && closed) 1 else 0
    val bonus get() = outcome == Attempt.FIRST || outcome == Attempt.CORRECTED
    var puzzle = EquationPuzzle(run.current)
        private set
    var draft = Draft()
        private set
    private val history = ArrayDeque<Draft>()
    val canUndo get() = history.isNotEmpty()
    val complete get() = draft.answer != null && (puzzle.signs.isEmpty() ||
        (draft.sign != null && draft.number != null))
    override var outcome: Attempt? = null
        private set
    override var done = false
        private set
    val teaching get() = outcome == Attempt.RETRY || outcome == Attempt.REVEAL
    val closed get() = outcome != null && outcome != Attempt.RETRY
    val displayed get() = if (closed) puzzle.solution else draft
    val circuitHeading get() = (if (still) "Motion OFF \u00b7 " else "") + "Circuit ${run.index + 1} of 6"
    val heading get() = "You tried ${puzzle.row(draft)}"
    var elapsed = 0L
        private set
    private var since = 0L
    var moving: Socket? = null
        private set
    val slide get() = ((elapsed - since) / 190f).coerceAtMost(1f)

    fun select(socket: Socket, index: Int) {
        if (!editing || index !in 0 until puzzle.count(socket)) return
        edit(puzzle.fit(draft, socket, index), socket)
    }

    fun reset() {
        if (editing) edit(Draft(), null)
    }

    private fun edit(next: Draft, socket: Socket?) {
        if (next == draft) return
        history.addLast(draft)
        draft = next
        moving = if (still) null else socket
        since = elapsed
    }

    fun undo() {
        if (!editing || !canUndo) return
        draft = history.removeLast()
        moving = null
    }

    fun submit() {
        if (!editing || !complete) return
        moving = null
        since = elapsed
        outcome = run.answer(if (draft == puzzle.solution) draft.answer else null)
        if (bonus) clock.award()
    }

    fun proceed() {
        if (done || exploding) return
        when (outcome) {
            Attempt.RETRY -> outcome = null
            Attempt.REVEAL -> advance()
            else -> Unit
        }
    }

    override fun tick(ms: Long) {
        if (done || ms <= 0) return
        elapsed += ms
        if (exploding) {
            if (elapsed - since >= 1500) {
                run.restart()
                clock = ReactorCountdown()
                elapsed = 0
                since = 0
                openCircuit()
            }
            return
        }
        if (editing) {
            clock.charge(ms)
            if (exploding) {
                moving = null
                since = elapsed
                onExplosion()
            }
        }
        if (slide >= 1f) moving = null
        if (closed && !teaching && elapsed - since >= 1200) advance()
    }

    override fun settle() {
        if (!done && closed && run.next == null) advance()
    }

    private fun advance() {
        if (done) return
        done = run.advance()
        if (!done) openCircuit()
    }

    private fun openCircuit() {
        puzzle = EquationPuzzle(run.current)
        outcome = null
        draft = Draft()
        history.clear()
    }

    override fun motionOff(value: Boolean) {
        still = value
        if (value) moving = null
    }
}
