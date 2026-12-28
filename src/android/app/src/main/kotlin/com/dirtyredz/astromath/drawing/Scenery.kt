package com.dirtyredz.astromath.drawing

import kotlin.math.sin
import kotlin.random.Random

private val stars = Random(712).run { List(144) { nextFloat() * 412 to nextFloat() * 915 } }

fun Art.sky(time: Long = 0) {
    box(0f, 0f, 412f, 915f, 0f, INK, bottom = 0xff322083.toInt())
    glow(376f, 270f, 262f, 0xff743cff.toInt())
    glow(20f, 690f, 233f, BLUE)
    stars.forEachIndexed { i, (x, y) ->
        val pos = (y + (time % 915000) * (1 + i % 4) / 1000f) % 915
        if (i % 12 == 0) group(x, pos, .55f) {
            path("M0 -10L2 -2L8 0L2 2L0 10L-2 2L-8 0L-2 -2Z", ICE)
        } else dot(x, pos, .6f + i % 4 * .21f, if (i % 3 == 0) MINT else SOFT)
    }
    group(365f + 9 * sin(time / 5000f), 202f, angle = -26f) {
        c.drawOval(-156f, -23f, 156f, 23f, brush(0xff8980ff.toInt(), 12f))
        box(-90f, -90f, 180f, 180f, 90f, 0xfffc95ed.toInt(), 0xffffbbfb.toInt(), 3f, 0xff4832b4.toInt())
        path("M-72 -48h144M-60 -28h95M-75 40h150", 0x44fee0ff, 9f)
        path("M-84 30Q-30 -68 74 -47Q112 16 54 71Q-34 124 -84 30", 0x7021138a)
        c.drawArc(-156f, -23f, 156f, 23f, 0f, 180f, false, brush(0xfff6afff.toInt(), 10f))
    }
    dot(38f, 303f, 24f, 0xffde86eb.toInt())
    dot(44f, 308f, 19f, 0xff36268d.toInt())
}

fun Art.rock() {
    val hull = "M-56 -9L-30 -49L12 -56L47 -31L57 13L20 52L-24 47L-49 24Z"
    path(hull, 0xff8274bc.toInt())
    path(hull, INK, 5f)
    path("M-54 -9L-29 -47L11 -54L45 -30L5 -36L-28 -19L-46 21Z", 0xffdbc1ff.toInt())
    path("M-45 23L-15 28L20 11L45 -29L54 12L19 50L-23 45Z", 0xff413570.toInt())
    fun crater(x: Float, y: Float, r: Float) {
        dot(x, y + 3, r, 0xffc4a4ed.toInt())
        dot(x, y, r, 0xff48386f.toInt())
    }
    crater(-18f, -9f, 13f)
    crater(15f, -25f, 7f)
    crater(19f, 19f, 10f)
    crater(-22f, 24f, 5f)
}

fun Art.city() {
    repeat(14) { i ->
        group(i * 31f, 720f - i * 37 % 94) {
            box(-6f, 0f, 34f, 265f, 5f, INK, STEEL, 2f)
            path("M2 0v-22", STEEL, 2f)
            dot(2f, -22f, 3f, GOLD)
            repeat(5) { box(0f, it * 13f + 11, 20f, 5f, 2f, if (it % 2 == 0) MINT else GOLD) }
        }
    }
    box(0f, 822f, 412f, 100f, 0f, INK, MINT)
}
