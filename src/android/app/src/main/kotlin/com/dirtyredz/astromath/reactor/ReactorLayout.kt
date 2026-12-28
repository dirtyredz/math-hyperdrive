package com.dirtyredz.astromath.reactor

import com.dirtyredz.astromath.learning.CardBounds

internal data class Target(val x: Float, val y: Float, val w: Float, val h: Float) {
    val cx = x + w / 2
    val cy = y + h / 2
}

internal class ReactorLayout(widthDp: Float, heightDp: Float) {
    val height = 412f * heightDp / widthDp
    private val tall = ((height - 732f) / 183f).coerceIn(0f, 1f)
    private val minimum = 58f * 412 / widthDp
    private val touch = maxOf(minimum, 50f + 18 * tall)
    val pause = Target(399f - maxOf(70f, touch), 7f, maxOf(70f, touch), maxOf(minimum, 52f + 14 * tall))
    val clockTop = pause.y + pause.h + 5 + 3 * tall
    val clockHeight = 43f + 10 * tall
    val clockEnd = clockTop + clockHeight
    private val bottom = height - touch - 8f - 6 * tall
    val undo = Target(18f, bottom, 106f, touch)
    val reset = Target(133f, bottom, 106f, touch)
    val submit = Target(248f, bottom, 146f, touch)
    private val pitch = touch + 7 + 4 * tall
    val tray = bottom - 3 * pitch - 3 - 5 * tall
    val deck = minOf(clockEnd + 174f + 21 * tall, tray - 151f - 107 * tall)
    val coreScale = minOf(.81f, (deck - clockEnd) / 240f)
    val coreY = (deck + clockEnd) / 2 + 2.5f * tall
    val terminal = minOf(449f, height - deck - 7f)
    // Short layouts put the bottom controls over the lower circuit ends.
    val lowerRings = deck + terminal + 6.5f <= bottom
    private val space = tray - deck
    val equationTop = deck + space * .27f
    val equationHeight = 68f + 30 * tall
    val mid = equationTop + equationHeight / 2
    val equationEnd = equationTop + equationHeight
    val hintY = equationEnd + (tray - equationEnd) * (.28f + .07f * tall)
    val columnY = tray - minOf(19f, (tray - equationEnd) * .28f)
    // The teaching button paints 323 x 61 including its stroke; narrow screens keep the taller minimum.
    private val actionHeight = maxOf(61f, touch)
    val action = Target(44.5f, bottom - (actionHeight - touch) / 2, 323f, actionHeight)
    private val cardTop = equationEnd + 12
    private val cardBottom = action.y - 12f
    val card = CardBounds(cardTop, action.cy - 29f, minOf(1f, (cardBottom - cardTop) / 268f), cardBottom)

    fun chip(socket: Socket, index: Int, single: Boolean): Target {
        val col = if (single) index else socket.ordinal
        val row = if (single) 0.8f else index.toFloat()
        return Target(35f + col * 124f, tray + row * pitch, 94f, touch)
    }

    fun slot(socket: Socket, puzzle: EquationPuzzle): Target {
        if (puzzle.signs.isEmpty()) {
            val x = if (puzzle.request.startsWith("?")) 84f else 215f
            return Target(x, mid - 3, 76f, equationHeight / 2 - 4)
        }
        val x = when (socket) {
            Socket.SIGN -> 97f
            Socket.NUMBER -> 175f
            Socket.ANSWER -> 287f
        }
        return Target(x, mid - 27 - 9 * tall, 70f, 54f + 18 * tall)
    }
}
