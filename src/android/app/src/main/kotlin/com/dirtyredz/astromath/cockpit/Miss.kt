package com.dirtyredz.astromath.cockpit

internal const val PASS_MS = 1000L
private const val STILL_MISS_MS = 900L
private const val REACH_MS = 450L

internal enum class MissKind(val animatedMs: Long, private val stillMs: Long) {
    WRONG_SHOT(1600L, STILL_MISS_MS),
    TIMEOUT(600L, 0L);

    fun duration(reduced: Boolean) = if (reduced) stillMs else animatedMs

    fun drawLimit(drawn: Long): Long = when {
        this == TIMEOUT -> drawn + 50
        drawn < PASS_MS -> drawn + 100
        else -> Long.MAX_VALUE
    }
}

internal val CockpitEngine.missKind: MissKind
    get() = if (run.wrong == null) MissKind.TIMEOUT else MissKind.WRONG_SHOT

internal data class Bolt(val x: Float, val y: Float, val tailX: Float, val tailY: Float)

internal class Miss(private val age: Long, private val reduced: Boolean, private val kind: MissKind = MissKind.WRONG_SHOT) {
    val travel: Float get() {
        if (reduced) return 0f
        val progress = (age.toFloat() / kind.animatedMs).coerceIn(0f, 1f)
        return progress * progress
    }

    fun bolt(view: FlightGeometry, fired: Int, approach: Float): Bolt? {
        if (kind == MissKind.TIMEOUT || age >= (if (reduced) STILL_MISS_MS else PASS_MS)) return null
        val middle = view.project(1, approach, reduced)
        val outer = view.project(if (fired == 2) 2 else 0, approach, reduced)
        // Bisect the equal-radius pair. The opposite wing is farther from this ray.
        val rise = view.field - if (fired == 1) middle.y else outer.y
        val slope = (outer.x - middle.x) / ((view.field - middle.y) + (view.field - outer.y))
        val dx = rise * slope
        val dy = -rise
        val end = 1f + 130f / -dy
        val progress = if (reduced) 1f else (age.toFloat() / REACH_MS).coerceAtMost(1f)
        val head = end * (.2f + .8f * progress)
        return Bolt(MUZZLE_X + dx * head, view.field + dy * head, MUZZLE_X, view.field)
    }
}
