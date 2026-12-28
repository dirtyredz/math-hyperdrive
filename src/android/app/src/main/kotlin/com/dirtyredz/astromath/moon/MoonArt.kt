package com.dirtyredz.astromath.moon

import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.players.*

private fun Art.crater(x: Float, y: Float, radius: Float) = group(x, y, radius / 40f) {
    c.drawOval(-40f, -11f, 40f, 11f, brush(0xffdce3f5.toInt()))
    c.drawOval(-38f, -13f, 38f, 7f, brush(0xff606888.toInt()))
    c.drawOval(-29f, -5f, 29f, 7f, brush(0xff939db7.toInt()))
    path("M-41 3q8 10 37 11", ICE, 2f)
}

internal fun Art.lunarSurface(ground: Float) {
    box(0f, 0f, 412f, ground + 182, 0f, INK)
    repeat(97) { i ->
        dot(i * 173 % 412f, i * i * 37 % 683f, if (i % 5 == 0) 2f else 1f, SOFT)
    }
    group(69f, 252f, .87f) {
        glow(0f, 0f, 81f, BLUE)
        dot(0f, 0f, 49f, 0xff2286ea.toInt())
        dot(0f, 0f, 49f, MINT, 2f)
        path("M-46 -14L-34 -33L-15 -45L-8 -34L8 -32L-1 -20L-17 -18L-22 -6L-12 5L-27 2Z " +
            "M-10 4L3 5L17 16L4 26L-4 42L-9 24L-15 17Z M28 -37L42 -16L26 -10L20 4L13 -13Z",
            0xff85d985.toInt())
        path("M-41 -19Q-22 -27 4 -23M-26 9Q0 -3 36 4M16 30L28 26", ICE, 4f)
        path("M-31 36Q32 49 28 -39A48 48 0 0 1 -31 36", 0x99101751.toInt())
    }
    group(0f, ground) {
        val horizon = "M-10 12Q200 -150 422 -5V198H-10Z"
        path(horizon, 0xffbac5de.toInt())
        path(horizon, ICE, 4f)
        path("M0 -12L45 -56L72 -42L118 -77L187 -49L266 -65L343 -105L377 -78L412 -89V64H0Z",
            0xff737e9c.toInt())
        path("M0 -12L45 -56L27 -18L118 -77L90 -27L194 -45L266 -65L343 -105L295 -41L377 -78L412 -89V12H0Z",
            0xffd5dded.toInt())
        path("M0 -4Q131 -45 412 -26V190H0Z", 0xffa2acc7.toInt())
        path("M0 -4Q131 -45 412 -26", ICE, 3f)
        crater(353f, 12f, 48f)
        crater(75f, -6f, 24f)
        crater(33f, 61f, 70f)
        crater(280f, 69f, 33f)
        repeat(35) { i ->
            dot(i * 71 % 412f, i * i * 13 % 105f, 1f + i % 3, if (i % 3 == 0) ICE else STEEL)
        }
        val stones = "M8 35L18 12L40 6L60 31L31 39Z M344 70L354 45L382 38L411 65L385 76Z"
        path(stones, 0xff555f81.toInt())
        path(stones, INK, 2f)
        path("M8 35L18 12L40 6L30 23Z M344 70L354 45L382 38L365 59Z", ICE)
    }
}

private val outlines = listOf(
    "M-54 18L-43 1L22 -3L49 4L57 32L35 62L8 82L-31 68L-56 43Z",
    "M-57 29L-44 4L-14 -2L41 1L57 23L46 61L18 72L-23 78L-51 53Z",
    "M-59 24L-40 0L28 -2L52 8L56 43L21 79L-13 73L-46 53Z"
)

internal fun Art.ledge(lane: Int, value: Int?, edge: Int = INK) {
    path(outlines[lane], 0xff535979.toInt())
    path(outlines[lane], edge, 5f)
    path("M-53 20L-40 1L25 -2L49 6L28 20L-15 25Z", 0xffe5ecff.toInt())
    path("M-53 20L-15 25L-24 49L-43 52Z M28 20L49 6L34 42L13 57Z", 0xff949eb9.toInt())
    path("M-24 49L-9 64L24 54L9 73L-19 68Z M33 43L53 26L47 48L26 62Z", 0xff333753.toInt())
    crater(-19f, 10f, 13f)
    dot(-38f, 34f, 5f, STEEL)
    if (value != null) label(value.toString().replace('-', '−'), 0f, 42f, 41f,
        if (edge == INK) ICE else edge, 90f, outline = true)
}

internal fun Art.jumper(cadet: Cadet, feet: Footing, tilt: Float) = group(feet.x, feet.y, .88f, tilt) {
    mirror(0f) {
        box(3f, -25f, 25f, 25f, 7f, ICE, INK, 4f, SOFT)
        val arm = if (tilt != 0f) "M18 -39L43 -67" else "M18 -39L36 -27"
        path(arm, INK, 18f)
        path(arm, ICE, 11f)
    }
    box(-22f, -60f, 44f, 43f, 13f, ICE, INK, 4f, SOFT)
    box(-13f, -39f, 26f, 13f, 4f, GOLD, INK, 2f, ORANGE)
    group(0f, -69f, 1.08f) { helmet(cadet) }
}
