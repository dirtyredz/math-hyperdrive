package com.dirtyredz.astromath.cockpit

import android.graphics.LinearGradient
import android.graphics.Shader
import com.dirtyredz.astromath.cockpit.jump.Jump
import com.dirtyredz.astromath.cockpit.jump.rush
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal const val CORAL = -0x7892
internal const val TRIM = -0xad9560

internal fun faded(color: Int, opacity: Float) =
    (color and 0xffffff) or (((color ushr 24) * opacity).toInt() shl 24)

internal fun flightGradient(x: Float, y: Float, w: Float, h: Float, a: Int, b: Int, d: Int) =
    LinearGradient(x, y, x + .35f * w, y + h,
        intArrayOf(a or -0x1000000, b or -0x1000000, d or -0x1000000),
        floatArrayOf(0f, .56f, 1f), Shader.TileMode.CLAMP)

internal val metal by lazy { flightGradient(0f, 0f, 412f, 700f, 0x7187ba, 0x263865, 0x101831) }
private val dusk by lazy { flightGradient(0f, 0f, 1f, 1f, 0x080e2d, 0x392669, 0x057e97) }
private val sunset by lazy { flightGradient(-62f, -62f, 124f, 124f, 0xfff4ad, 0xff8059, 0x932777) }
private val sea by lazy { flightGradient(-86f, -86f, 172f, 172f, 0xafffff, 0x1993c1, 0x332478) }
private val jade by lazy { flightGradient(-75f, -75f, 150f, 150f, 0xffefa0, 0x27d899, 0x183982) }

internal fun Art.flightBurst(color: Int, opacity: Float) {
    repeat(21) { i ->
        group(0f, 0f, angle = i * 17f) {
            path("M-3 -37L0 -${55 + i * 37 % 65}L4 -39Z", faded(if (i % 2 == 0) ICE else color, opacity))
        }
    }
    repeat(9) { i ->
        group(0f, 0f, angle = i * 40f) { box(7f, -78f, 6f, 11f, 1f, faded(color, opacity)) }
    }
}

private fun Art.planet(index: Int, view: FlightGeometry, scale: Float, opacity: Float) {
    if (opacity <= 0f) return
    group(206f, view.focus, scale) {
        if (index >= 3) c.scale(-1f, 1f)
        c.translate(-206f, -view.focus)
        fun moon(x: Float, y: Float, r: Float) = group(x, y, r) {
            box(-1f, -1f, 2f, 2f, 1f, ICE, bottom = 0xff86bcff.toInt())
        }
        when (index % 3) {
            0 -> c.translate(74f, view.focus - 79)
            1 -> c.translate(368f, 118f)
            else -> c.translate(39f, view.field * .81f)
        }
        if (opacity < 1f) {
            // Limit the cross-fade to the planet and its satellites.
            c.saveLayerAlpha(-152f, -152f, 152f, 152f, (255 * opacity).toInt())
        }
        when (index % 3) {
            0 -> group(0f, 0f, angle = -24f) {
                c.drawCircle(0f, 0f, 62f, brush(ICE, shader = sunset))
                path("M-58 21Q-26 9 56 26Q-9 23 -43 44Z", 0xffffd181.toInt())
                path("M-59 -19C-187 4 -94 40 47 19C129 7 119 -19 60 -19", 0xffffd1a1.toInt(), 7f)
                path("M-67 -22C-206 4 -88 46 49 23C142 7 124 -22 69 -22", ICE, 1.4f)
            }
            1 -> {
                glow(0f, 0f, 138f, 0xff00ebff.toInt())
                c.drawCircle(0f, 0f, 86f, brush(ICE, shader = sea))
                path("M-84 -18Q-22 49 84 14Q47 119 -43 74Q-83 49 -84 -18", 0x99222360.toInt())
                path("M-68 -45Q-48 -78 -8 -80", ICE, 3f)
                moon(-73f, 72f, 14f)
                moon(-90f, 96f, 5f)
            }
            else -> group(0f, 0f, angle = 22f) {
                c.drawCircle(0f, 0f, 75f, brush(ICE, shader = jade))
                path("M-74 1Q10 40 74 -6Q70 63 0 75Q-67 65 -74 1", 0x75312375)
                path("M-67 -25Q0 4 65 -32M-58 -42Q0 -21 50 -51", 0x90fff3ba.toInt(), 5f)
                moon(103f, -28f, 21f)
                moon(132f, -19f, 6f)
                moon(87f, 16f, 10f)
            }
        }
        if (opacity < 1f) c.restore()
    }
}

private fun Art.dust(view: FlightGeometry, scale: Float, opacity: Float) {
    if (opacity <= 0f) return
    group(206f, view.focus, scale) {
        c.translate(-206f, -view.focus)
        repeat(172) { i ->
            dot(i * 137.63f % 412, i * i * 37.23f % view.height, i % 7 * .18f + .35f,
                faded(if (i % 4 == 0) ICE else SOFT, opacity))
        }
        repeat(13) { i ->
            group(i * 173f % 412, 80 + i * 231f % 480, .35f + i % 3 * .22f) {
                path("M0 -10L2 -2L8 0L2 2L0 10L-2 2L-8 0L-2 -2Z", faded(ICE, opacity))
            }
        }
    }
}

private const val TRAIL_SPAN = 221f

internal data class SkyDrift(val x: Float, val y: Float, val trailOffset: Float?)

private fun Art.trails(view: FlightGeometry, offset: Float) {
    repeat(46) { i ->
        val distance = 55 + (i * 73 + offset) % TRAIL_SPAN
        group(206f, view.focus, angle = i * 137.5f) {
            c.drawLine(0f, -distance, 0f, -distance * 1.15f,
                brush(if (i % 3 == 0) 0xaf52ffeb.toInt() else 0x80b9ceff.toInt(), 1.5f))
        }
    }
}

internal fun CockpitEngine.skyDrift(reduced: Boolean): SkyDrift {
    if (reduced) return SkyDrift(0f, 0f, null)
    val angle = elapsed * (2 * PI / 12_000)
    return SkyDrift(18f * sin(angle).toFloat(), 12f * cos(angle).toFloat(),
        (elapsed * 134.0 / 25_000 % TRAIL_SPAN).toFloat())
}

internal fun Art.flightSpace(view: FlightGeometry, index: Int, jump: Jump, drift: SkyDrift) {
    group(0f, 0f) {
        c.scale(412f, view.height)
        c.drawRect(0f, 0f, 1f, 1f, brush(ICE, shader = dusk))
    }
    glow(280f, view.focus, 220f, 0xff00ebff.toInt())
    glow(0f, view.focus + 220, 245f, 0xff743cff.toInt())
    val blend = ((jump.travel - .65f) / .35f).coerceIn(0f, 1f)
    group(drift.x, drift.y) {
        dust(view, jump.dust, 1f - blend)
        dust(view, 1f, blend)
    }
    group(drift.x * .5f, drift.y * .5f) {
        planet(index + 1, view, jump.far, jump.travel)
        planet(index, view, jump.near, 1f - blend)
    }
    drift.trailOffset?.let { trails(view, it) }
    rush(view, jump)
    mirror {
        val hull = "M0 0H105L37 41L9 121V${view.field - 72}L48 ${view.field + 28}H0Z"
        path(hull, ICE, shader = metal)
        path(hull, INK, 4f)
        path("M4 106L30 36L82 4", MINT, 3f)
        group(4f, view.field - 100) { path("M0 0v36l22 53", TRIM, 5f) }
    }
}
