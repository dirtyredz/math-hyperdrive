package com.dirtyredz.astromath.cockpit.jump

import com.dirtyredz.astromath.cockpit.CockpitEngine
import com.dirtyredz.astromath.cockpit.Phase
import kotlin.math.PI
import kotlin.math.sin

@JvmInline
internal value class Jump(val ms: Long) {
    private fun ramp(start: Int, end: Int) =
        ((ms - start).toFloat() / (end - start)).coerceIn(0f, 1f)

    val travel get() = ramp(100, 970)
    private val zoom get() = travel * travel
    val near get() = 1f + 3.8f * zoom
    val far get() = .28f + .72f * zoom
    val dust get() = 1f + .8f * zoom
    val rush get() = if (ms >= 1100) 0f else sin(PI * ramp(100, 1100)).toFloat()
    val flash get() = 1f - ramp(0, 370)
    val incoming get() = ms >= 710
    val scale get() = ramp(710, 1100).let { it * it * (3 - 2 * it) }
    val trails get() = 1f - ramp(1000, 1100)
}

internal fun CockpitEngine.jump(reduced: Boolean) =
    Jump(if (phase == Phase.JUMP && !reduced) age else 0L)

internal fun arrival(age: Long) = Jump(Phase.JUMP.duration - Phase.ARRIVAL.duration + age)
