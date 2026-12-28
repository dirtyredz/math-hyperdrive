package com.dirtyredz.astromath.catching

import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import com.dirtyredz.astromath.drawing.*

private val globe by lazy { Path().apply { addCircle(0f, 0f, 42f, Path.Direction.CW) } }
private val sunlight by lazy {
    RadialGradient(-17f, -23f, 68f, intArrayOf(0x8cfffce6.toInt(), 0x00ffffff,
        0x19191360, 0xad100943.toInt(), 0x4d453899), floatArrayOf(0f, .39f, .67f, .91f, 1f),
        Shader.TileMode.CLAMP)
}

private fun Art.rings(front: Boolean) = group(0f, 0f, angle = -32f) {
    val start = if (front) 0f else 180f
    c.drawArc(-53f, -19f, 53f, 19f, start, 180f, false, brush(0xffca632c.toInt(), 11f))
    c.drawArc(-53f, -19f, 53f, 19f, start, 180f, false, brush(GOLD, 8f))
    c.drawArc(-53f, -19f, 53f, 19f, start, 180f, false, brush(ICE, 2f))
}

internal fun Art.impact(lane: Int, progress: Float) {
    val color = when (lane) {
        0 -> ORANGE
        1 -> 0xffab6aff.toInt()
        else -> BLUE
    }
    val fade = 1 - progress
    glow(0f, -12f, 70f * fade, GOLD)
    group(0f, -12f, fade) {
        path("M-55 6L-23 -9L-39 -45L-10 -23L0 -72L12 -23L42 -47L24 -9L55 6Z", GOLD)
        path("M-30 5L-9 -8L0 -40L9 -8L30 5Z", ICE)
    }
    mirror(0f) {
        repeat(4) { i ->
            val x = (12 + i * 13) * (.3f + progress)
            val y = -10 - (110 - i * 23) * progress + 80 * progress * progress
            group(x, y, fade, i * 45f + progress * 210) {
                path("M-10 -5L2 -12L11 3L-5 9Z", color)
                path("M-10 -5L2 -12L11 3", ICE, 3f)
            }
        }
    }
}

internal fun Art.planet(lane: Int, value: Int, falling: Boolean) {
    if (falling) path("M-21 -41V-69M0 -41V-92M21 -41V-69", 0x9963fff6.toInt(), 4f)
    glow(0f, 0f, 66f, MINT)
    if (lane == 1) rings(false)
    dot(0f, 0f, CatchField.RADIUS, INK)
    c.save()
    c.clipPath(globe)
    when (lane) {
        0 -> group(0f, 0f, angle = 14f) {
            dot(0f, 0f, 42f, 0xffff9842.toInt())
            path("M-42 -34Q0 -15 42 -34M-48 -6Q0 10 48 -6M-42 22Q0 36 42 22", 0xffffe8a0.toInt(), 9f)
            path("M-44 -20Q0 -3 44 -20M-45 8Q0 25 45 8M-36 31Q0 44 36 31", 0xffe14b31.toInt(), 6f)
            c.drawOval(13f, 7f, 35f, 19f, brush(0xffc43128.toInt()))
            c.drawOval(13f, 7f, 35f, 19f, brush(0xffffcd75.toInt(), 3f))
        }
        1 -> {
            dot(0f, 0f, 42f, 0xffab6aff.toInt())
            path("M-45 -29Q0 -12 45 -29M-45 6Q0 23 45 6", 0xffe89aff.toInt(), 9f)
            path("M-46 -19Q0 -3 46 -19M-41 25Q0 38 41 25", 0xff7736cf.toInt(), 5f)
        }
        else -> {
            dot(0f, 0f, 42f, 0xff139bff.toInt())
            path("M-40 -23L-16 -43L4 -35L-2 -28L-13 -27L-9 -21L-17 -12L-27 -13L-31 -4L-43 -7Z" +
                "M44 -26L24 -29L19 -20L26 -15L16 -9L19 3L29 7L28 19L36 25L45 12Z" +
                "M-40 4L-28 7L-23 15L-10 20L-13 29L-22 32L-23 42L-31 35L-31 20L-41 15Z", 0xff86ed57.toInt())
            path("M-36 -23Q-30 -20 -21 -21M10 -27Q21 -30 28 -34M-5 31Q5 34 16 30", ICE, 4f)
        }
    }
    c.drawCircle(0f, 0f, 42f, brush(ICE, shader = sunlight))
    c.restore()
    dot(0f, 0f, 42f, if (lane == 0) GOLD else ICE, 1.5f)
    if (lane == 1) rings(true)
    val number = value.toString().replace('-', '−')
    val paint = brush(INK, 7f)
    paint.textSize = 40f
    paint.textSize *= minOf(1f, 72f / paint.measureText(number))
    val baseline = (if (lane == 1) -4f else 0f) - (paint.ascent() + paint.descent()) / 2
    c.drawText(number, 0f, baseline, paint)
    c.drawText(number, 0f, baseline, brush(ICE))
}
