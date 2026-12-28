package com.dirtyredz.astromath.learning

import com.dirtyredz.astromath.drawing.*

fun Art.pod(number: Int) {
    glow(0f, 0f, 86f, BLUE)
    path("M-24 -37L0 -90L24 -37Z", 0x4411fffb)
    box(-49f, -19f, 98f, 38f, 5f, GOLD, INK)
    box(-43f, -39f, 86f, 78f, 17f, GOLD, INK, 4f, ORANGE)
    box(-36f, -30f, 72f, 60f, 12f, GLASS, INK, 3f, INK)
    box(-9f, 31f, 18f, 6f, 2f, GOLD)
    label(number.toString(), 0f, -2f, 47f, ICE, 64f)
}
