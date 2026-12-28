package com.dirtyredz.astromath.bonus

internal class RushLayout(widthDp: Float, heightDp: Float) {
    val height = 412f * heightDp / widthDp
    val touch = maxOf(60f, 58f * 412 / widthDp)
    val bottom = height - touch - 24
    val rail = bottom - touch - 14
    val pause = 388f - touch
    val ship = rail - 107
    val near = minOf(164 + (rail - 204) * .62f, ship - 134, bottom - 302)
    val horizon = 164 + (near - 164) * .48f
    private val far = near - (near - horizon) * .64f
    val cometScale = ((far - 164f) / 135f).coerceIn(.4f, .82f)
    val cometY = far - 48f - 27 * cometScale

    fun hoopY(depth: Float) = far + (near - far) * depth
    fun hoopScale(depth: Float) = .68f + .32f * depth
    fun center(lane: Int) = 206f + (lane - 1) * 124
    fun lane(fraction: Float) = (fraction * 3).toInt().coerceIn(0, 2)
}
