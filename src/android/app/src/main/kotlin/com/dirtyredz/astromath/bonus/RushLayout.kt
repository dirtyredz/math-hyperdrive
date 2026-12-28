package com.dirtyredz.astromath.bonus

internal class RushLayout(widthDp: Float, heightDp: Float) {
    val height = 412f * heightDp / widthDp
    val touch = maxOf(60f, 58f * 412 / widthDp)
    val bottom = height - touch - 24
    val rail = bottom - touch - 14
    val pause = 388f - touch
    val railTop = rail - 46
    val fighterScale = ((railTop - 400) / 400).coerceIn(.25f, 412f / 720)
    val ship = railTop - 8 - 164 * fighterScale
    val fighterTop = ship - 136 * fighterScale
    val fighterBottom = ship + 164 * fighterScale
    val near = minOf(fighterTop - 80, bottom - 282)
    val cardTop = near + 80
    // Reserve headroom for the trail and at least 40 units of approach on short boards.
    private val far = minOf(near - 40, 260 + (near - 260) * .54f)
    val horizon = far - 14
    val cometScale = ((far - 214) / 340).coerceIn(0f, .54f)
    val cometY = far - 46 - 94 * cometScale
    val cometTop = cometY - 246 * cometScale
    val cometBottom = cometY + 94 * cometScale
    val tunnelScale = maxOf(412f / 720, horizon / 618, (height - horizon) / 982)

    fun hoopRadius(depth: Float) = 71 * hoopScale(depth)
    fun hoopY(depth: Float) = far + (near - far) * depth
    fun hoopScale(depth: Float) = .58f + .42f * depth
    fun center(lane: Int) = 206f + (lane - 1) * 124
    fun lane(fraction: Float) = (fraction * 3).toInt().coerceIn(0, 2)
}
