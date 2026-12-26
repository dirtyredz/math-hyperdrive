package com.dirtyredz.astromath.cockpit

import kotlin.math.hypot

internal const val PASS_MS = 1000L
internal const val STILL_MISS_MS = 900L
private const val REACH_MS = 350L
private const val TIP_RADIUS = 7f

internal data class Bolt(val x: Float, val y: Float, val tailX: Float, val tailY: Float)

internal class Miss(private val age: Long, private val reduced: Boolean) {
    val travel: Float get() {
        if (reduced) return 0f
        // Accelerates from the shot itself, while the bolt is still on screen.
        val progress = (age.toFloat() / Phase.MISS.duration).coerceIn(0f, 1f)
        return progress * progress
    }

    fun bolt(view: FlightGeometry, fired: Int, approach: Float): Bolt? {
        if (age >= (if (reduced) STILL_MISS_MS else PASS_MS)) return null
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
        // The rock closes on the shield across the bolt's path. End the bolt before they touch.
        val rock = if (fired == 1) middle else outer
        val gap = distance(along(rock.x, view.impact.x), along(rock.y, view.impact.y) - view.field,
            dx * head, dy * head)
        if (gap < along(rock.radius, view.impact.radius) + TIP_RADIUS) return null
        return Bolt(MUZZLE_X + dx * head, view.field + dy * head, MUZZLE_X, view.field)
    }

    fun along(start: Float, end: Float) = start + (end - start) * travel

    // From a point to the bolt, with height measured from the muzzle.
    private fun distance(x: Float, y: Float, dx: Float, dy: Float): Float {
        val across = x - MUZZLE_X
        val nearest = ((across * dx + y * dy) / (dx * dx + dy * dy)).coerceIn(0f, 1f)
        return hypot(across - dx * nearest, y - dy * nearest)
    }
}
