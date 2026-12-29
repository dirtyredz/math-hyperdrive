package com.dirtyredz.astromath.drawing

private val recess = 0xff030912.toInt()
private val steelEdge = 0xffb5cbd7.toInt()

internal fun Art.stationPanel(x: Float, y: Float, w: Float, h: Float, accent: Int = 0) = group(x, y) {
    box(1f, 1f, w - 2, h - 2, 10f, steelEdge, recess, 2f, 0xff465768.toInt())
    box(3f, 3f, w - 6, h - 6, 8f, 0xff263b50.toInt(), recess, 1.5f, 0xff060e1a.toInt())
    box(12f, 4f, w - 24, 1f, .5f, 0x91bbdeff.toInt())
    if (accent != 0) c.drawRoundRect(3f, 3f, w - 3, h - 3, 8f, 8f, brush(accent, 2f))
}

internal fun Art.pauseBars(x: Float, y: Float) = group(x, y) {
    mirror(0f) { box(4f, -11f, 6f, 22f, 1f, ICE) }
}
