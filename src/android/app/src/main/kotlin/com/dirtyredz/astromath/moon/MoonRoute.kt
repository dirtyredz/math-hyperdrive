package com.dirtyredz.astromath.moon

import kotlin.math.abs

internal data class Footing(val x: Float, val y: Float)

internal class MoonRoute(val height: Float) {
    val bootsWidth = 116f
    val ground = height - 182f
    val boots = Footing(206f - bootsWidth / 2, ground - 70f)
    val actionY = height - 80f
    private val shelf = minOf(height * .55f, ground - 175f)
    val rocks = List(3) { Footing(68f + 138 * it, shelf - if (it == 1) 71f else 0f) }

    fun aim(dx: Float, dy: Float): Int? = when {
        dy > -20f -> null
        abs(dx) < -dy * .32f -> 1
        dx < 0 -> 0
        else -> 2
    }

    fun arc(lane: Int, fraction: Float): Footing {
        val end = rocks[lane]
        val lift = minOf(244f, (end.y - 293f).coerceAtLeast(0f) * 1.2f)
        val back = 1f - fraction
        return Footing(
            206f + (end.x - 206f) * fraction,
            end.y + back * back * (ground - end.y) - 2 * fraction * back * lift
        )
    }
}
