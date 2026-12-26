package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.game.RunEngine
import kotlin.math.abs

internal const val MUZZLE_X = 206f

data class Asteroid(val x: Float, val y: Float, val scale: Float, val tilt: Float) {
    val radius get() = 59f * scale
}

class FlightGeometry(width: Float, height: Float) {
    val unit = width / 412f
    val height = height / unit
    val field = this.height - 246f
    val focus = field * .41f
    val impact = Asteroid(147f, field - 137f, 1.73f, -32f)
    val cardTop = maxOf(72f, (field - 420f + 32f) / 2)
    val actionY = minOf(cardTop + 361f, field - 85f)
    val cardScale = (actionY - cardTop) / 361f

    fun project(choice: Int, approach: Float, reduced: Boolean): Asteroid {
        val t = if (reduced) 0f else approach.coerceIn(0f, 1f)
        val row = if (choice == 1) .32f else .63f
        return Asteroid(83f + choice * 123, field * (row + .04f * t), 1f + .12f * t, choice * 23f - 19)
    }

    fun incoming(choice: Int, scale: Float): Asteroid {
        val end = project(choice, 0f, false)
        if (scale == 1f) return end
        return Asteroid(MUZZLE_X + (end.x - MUZZLE_X) * scale,
            focus + (end.y - focus) * scale, scale, end.tilt)
    }

    fun targetAt(x: Float, y: Float, approach: Float, reduced: Boolean): Int? {
        for (i in 0..2) {
            val rock = project(i, approach, reduced)
            val reach = maxOf(29f, rock.radius * unit)
            if (abs(x - rock.x * unit) <= reach && abs(y - rock.y * unit) <= reach) return i
        }
        return null
    }
}

enum class Chain { BEAM, SPLIT, CLEAR }

fun CockpitEngine.chain(): Chain? = when {
    phase != Phase.HIT && phase != Phase.CORRECTED -> null
    age * 3 < phase.duration -> Chain.BEAM
    age * 3 < phase.duration * 2 -> Chain.SPLIT
    else -> Chain.CLEAR
}

val CockpitEngine.displayScore get() =
    if (phase == Phase.HIT && chain() != Chain.CLEAR) run.score - RunEngine.HIT_POINTS else run.score

fun fragmentTarget(fired: Int, branch: Int) = (fired + branch + 1) % 3
