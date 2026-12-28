package com.dirtyredz.astromath.players

import com.dirtyredz.astromath.drawing.*

fun Art.badge(picture: Picture, x: Float, y: Float, scale: Float = 1f) = group(x, y, scale) {
    val rim = when (picture) {
        Picture.SUN -> GOLD
        Picture.MOON -> 0xffcfacff.toInt()
        Picture.SHIP -> MINT
        Picture.ROCK -> 0xfffc95ed.toInt()
        Picture.BOLT -> HOT
        Picture.ORBIT -> 0xff88ceff.toInt()
    }
    dot(0f, 0f, 31f, INK)
    dot(0f, 0f, 31f, rim, 3f)
    when (picture) {
        Picture.SUN -> {
            repeat(8) { group(0f, 0f, angle = it * 45f) { path("M-5 -16L0 -26L5 -16Z", GOLD) } }
            box(-14f, -14f, 28f, 28f, 14f, GOLD, bottom = ORANGE)
            dot(-5f, -2f, 2f, INK)
            dot(5f, -2f, 2f, INK)
            path("M-5 5Q0 10 5 5", INK, 2f)
        }
        Picture.MOON -> {
            box(-24f, -24f, 48f, 48f, 24f, ICE, bottom = 0xff86bcff.toInt())
            path("M12 -21Q-10 12 20 14L28 0L23 -17Z", INK)
            path("M15 -14L17 -8L22 -6L17 -4L15 2L13 -4L8 -6L13 -8Z", ICE)
        }
        Picture.SHIP -> group(0f, -2f, .29f, -17f) { jet(Cadet()) }
        Picture.ROCK -> group(0f, 0f, .38f, 24f) { rock() }
        Picture.BOLT -> {
            val bolt = "M-1 -22H15L4 -5H17L-12 24L-4 4H-16Z"
            path(bolt, ORANGE)
            path(bolt, GOLD, 2f)
        }
        Picture.ORBIT -> {
            box(-17f, -17f, 34f, 34f, 17f, SOFT, ICE, 1.5f, STEEL)
            path("M-17 -3Q-41 18 0 6T17 -8", MINT, 3f)
        }
    }
}
