package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.game.RunEngine
import kotlin.math.roundToLong

enum class Phase(val duration: Long = Long.MAX_VALUE) {
    ARRIVAL(390), AIM, HIT(650), JUMP(1100), MISS(PASS_MS + 600),
    RETRY, REVEAL, CORRECTED(900), GAME_OVER(1500), DONE
}

class CockpitEngine(val run: RunEngine, level: Int, reduced: Boolean) {
    companion object {
        const val MAX_SHIELDS = 3
        const val IMPACT_MS = 500L
        private const val STATIC_HOLD = 360L
    }

    private fun entry(reduced: Boolean) = if (reduced) Phase.AIM else Phase.ARRIVAL

    var phase = entry(reduced)
        private set

    var success: Attempt? = null
        private set
    internal val impact get() =
        (phase == Phase.RETRY || phase == Phase.REVEAL || phase == Phase.GAME_OVER) && age < IMPACT_MS
    val teaching get() = (phase == Phase.RETRY || phase == Phase.REVEAL) && age >= IMPACT_MS
    var fired = 1
        private set
    val deadline = RankCatalog.approachDuration(level)
    private var drawnMissAge: Long? = null
    // The ARRIVAL and AIM clocks hold until that view is reported on screen.
    private var shown = false
    val unpresented get() = (phase == Phase.ARRIVAL || phase == Phase.AIM) && !shown
    // Names one visible stretch of one view, so a late report cannot open another.
    var viewToken = 0
        private set
    private var heldFrom = 0L
    // The display's refreshes per second; 0 when unknown.
    var refreshRate = 0f
    // The AIM frame reaches the screen about two refreshes after the switch, so ARRIVAL ends that early.
    private val arrivalEnd
        get() = Phase.ARRIVAL.duration - if (refreshRate >= 30f) (2_000 / refreshRate).roundToLong() else 0L
    // The flight is drawn over the shortened ARRIVAL, so it still lands on the settled field.
    val arrivalDrawAge get() = age * Phase.ARRIVAL.duration / arrivalEnd
    private var frozenAimAge = 0L
    private val approachAge get() = if (phase == Phase.AIM) age else frozenAimAge
    val approach get() = approachAge.toFloat() / deadline
    var elapsed = 0L
        private set
    private var since = 0L
    val age get() = elapsed - since
    val missMessage get() = with(run.current) {
        val reason = if (run.wrong == null) "Time’s up!" else "Missed!"
        "$reason ${display(true)}"
    }
    var shield = MAX_SHIELDS
        private set
    private var last: Long? = null
    private var target = 0
    private var pointer: Long? = null

    fun resume(now: Long) {
        last = now
        heldFrom = now
    }

    fun pause() {
        last = null
        shown = false
        viewToken++
        cancel()
    }

    fun cancel() { pointer = null }

    private fun enter(next: Phase) {
        cancel()
        drawnMissAge = null
        shown = false
        viewToken++
        heldFrom = last ?: heldFrom
        if (next == Phase.AIM || next == Phase.ARRIVAL) success = null
        if (next == Phase.AIM) frozenAimAge = 0L
        phase = next
        since = elapsed
    }

    // Expiry can happen after a stall. Start from the last field the player saw.
    internal fun aimDrawn() {
        if (phase == Phase.AIM) frozenAimAge = age
    }

    internal fun missDrawn(now: Long) {
        if (phase != Phase.MISS || last == null) return
        // Include time spent waiting for the canvas in elapsed, but start the rush here.
        if (drawnMissAge == null) tick(now)
        drawnMissAge = age
    }

    // The view was on screen from shownAt, so the time held since then is charged here.
    internal fun viewPresented(token: Int, shownAt: Long, reduced: Boolean = false) {
        val now = last ?: return
        if (!unpresented || token != viewToken) return
        since -= (now - maxOf(shownAt, heldFrom)).coerceAtLeast(0)
        shown = true
        tick(now, reduced)
    }

    fun tick(now: Long, reduced: Boolean = false) {
        val previous = last ?: return
        if (now < previous) return
        last = now
        elapsed += now - previous
        if (unpresented) since += now - previous
        when (phase) {
            Phase.ARRIVAL -> if (reduced || age >= arrivalEnd) enter(Phase.AIM)
            Phase.AIM -> if (age >= deadline) {
                fired = 1
                run.answer(null)
                if (reduced) impact() else enter(Phase.MISS)
            }
            Phase.HIT, Phase.CORRECTED -> {
                if (run.next != null && chain() == Chain.CLEAR) enter(Phase.JUMP)
                else if (age >= phase.duration) advance()
            }
            Phase.JUMP -> if (age >= (if (reduced) STATIC_HOLD else phase.duration)) advance()
            Phase.MISS -> {
                val timeout = run.wrong == null
                val drawn = drawnMissAge
                // Ticks between draws share one step. Discard stalls only from MISS.
                if (drawn == null) since = elapsed
                else if (timeout || drawn < PASS_MS) {
                    val limit = drawn + if (timeout) 50 else 100
                    if (age > limit) since = elapsed - limit
                }
                val duration = when {
                    timeout && reduced -> 0L
                    timeout -> TIMEOUT_RUSH_MS
                    reduced -> STILL_MISS_MS
                    else -> phase.duration
                }
                if (age >= duration) impact()
            }
            Phase.GAME_OVER -> if (age >= phase.duration) {
                run.restart()
                shield = MAX_SHIELDS
                enter(entry(reduced))
            }
            else -> Unit
        }
    }

    private fun impact() {
        shield--
        enter(when {
            shield == 0 -> Phase.GAME_OVER
            run.canRetry -> Phase.RETRY
            else -> Phase.REVEAL
        })
    }

    private fun advance() = enter(if (run.advance()) Phase.DONE else Phase.AIM)

    // Leaving must not wait for the last hit display or Continue to make the patrol saveable.
    // A miss that will take the last shield restarts the patrol instead.
    fun settle() {
        val resolved = when (phase) {
            Phase.HIT, Phase.CORRECTED, Phase.REVEAL -> true
            Phase.MISS -> !run.canRetry && shield > 1
            else -> false
        }
        if (resolved && run.next == null) advance()
    }

    fun proceed(reduced: Boolean) {
        if (last == null || !teaching) return
        if (phase == Phase.RETRY) enter(entry(reduced))
        else if (!reduced && run.next != null) enter(Phase.JUMP)
        else advance()
    }

    fun down(id: Long, choice: Int) {
        if (last == null || pointer != null || choice !in 0..2) return
        if (phase != Phase.AIM) return
        pointer = id
        target = choice
    }

    fun up(id: Long) {
        if (pointer != id) return
        cancel()
        fired = target
        frozenAimAge = age
        val attempt = run.answer(run.current.choices[fired])
        success = attempt.takeIf { it == Attempt.FIRST || it == Attempt.CORRECTED }
        enter(when (attempt) {
            Attempt.FIRST -> Phase.HIT
            Attempt.RETRY, Attempt.REVEAL -> Phase.MISS
            Attempt.CORRECTED -> Phase.CORRECTED
        })
    }
}
