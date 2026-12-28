package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.game.RunEngine
import kotlin.math.abs
import com.dirtyredz.astromath.learning.CardBounds

internal const val MUZZLE_X = 206f

data class Asteroid(val x: Float, val y: Float, val scale: Float, val tilt: Float) {
    val radius get() = 59f * scale
}

internal data class ControlBounds(val left: Float, val top: Float, val width: Float, val height: Float)

class FlightGeometry(width: Float, height: Float) {
    val unit = width / 412f
    val height = height / unit
    val deckY = this.height * .6f
    val deckScale = (this.height - deckY) / 350f
    val field = deckY - 69f * deckScale
    // Round four lifts the incoming layer from flight.mjs seven units above its original projection.
    private val projection = this.height - 246f
    val focus = projection * .41f - 7f
    private val impacts = listOf(
        Asteroid(62f, field - 46f, 1.55f, -42f),
        Asteroid(MUZZLE_X, field - 98f, 1.73f, -32f),
        Asteroid(350f, field - 46f, 1.55f, 50f),
    )

    internal fun closing(choice: Int, approach: Float, reduced: Boolean, travel: Float): Asteroid {
        val end = impacts[choice]
        if (travel == 1f) return end
        val start = project(choice, approach, reduced)
        fun move(a: Float, b: Float) = a + (b - a) * travel
        return Asteroid(move(start.x, end.x), move(start.y, end.y),
            move(start.scale, end.scale), move(start.tilt, end.tilt))
    }

    val cardTop = maxOf(72f, (field - 420f + 32f) / 2)
    val actionY = minOf(cardTop + 361f, field - 85f)
    val cardScale = (actionY - cardTop) / 361f

    val card = CardBounds(cardTop, actionY, cardScale)
    internal val pauseButton = control(375f, 7f, 46f, 46f)
    internal val teachingButton = control(206f, actionY, 320f, 58f)

    private fun control(x: Float, y: Float, w: Float, h: Float): ControlBounds {
        val width = maxOf(48f, w * unit)
        val height = maxOf(48f, h * unit)
        val left = (x * unit - width / 2).coerceIn(0f, 412f * unit - width)
        val top = y * unit
        return ControlBounds(left, top, width, height)
    }

    fun project(choice: Int, approach: Float, reduced: Boolean): Asteroid {
        val row = if (choice == 1) .32f else .63f
        val ready = minOf(projection * row - 7f, field - 69f)
        val tilt = choice * 23f - 19
        if (reduced) return Asteroid(83f + choice * 123, ready, 1f, tilt)
        val t = approach.coerceIn(0f, 1f)
        // The deck bounds the near pose. The far pose sits a set climb above it.
        val near = if (choice == 1) maxOf(ready + minOf(projection * .04f, field - 68f - ready), 180f)
            else minOf(projection * .67f - 7f, field - 68f)
        val climb = if (choice == 1) 42f else 72f
        return Asteroid(206f + (choice - 1) * (103f + 20f * t), near - climb * (1f - t),
            .68f + .44f * t, tilt)
    }

    // Progress runs from the focus point to the pose that answering starts from.
    fun incoming(choice: Int, progress: Float): Asteroid {
        val end = project(choice, 0f, false)
        if (progress == 1f) return end
        return Asteroid(MUZZLE_X + (end.x - MUZZLE_X) * progress,
            focus + (end.y - focus) * progress, end.scale * progress, end.tilt)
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

enum class Chain {
    BEAM, SPLIT, CLEAR;

    internal fun progress(f: CockpitEngine, reduced: Boolean) =
        if (reduced) 1f else f.age * entries.size.toFloat() / f.phase.duration - ordinal
}

fun CockpitEngine.chain(): Chain? = when {
    phase != Phase.HIT && phase != Phase.CORRECTED -> null
    age * Chain.entries.size < phase.duration -> Chain.BEAM
    age * Chain.entries.size < phase.duration * 2 -> Chain.SPLIT
    else -> Chain.CLEAR
}

val CockpitEngine.displayScore get() =
    if (phase == Phase.HIT && chain() != Chain.CLEAR) run.score - RunEngine.HIT_POINTS else run.score

fun fragmentTarget(fired: Int, branch: Int) = (fired + branch + 1) % 3
