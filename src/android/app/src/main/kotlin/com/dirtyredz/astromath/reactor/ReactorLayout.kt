package com.dirtyredz.astromath.reactor

import com.dirtyredz.astromath.learning.CardBounds

internal data class Target(val x: Float, val y: Float, val w: Float, val h: Float) {
    val cx = x + w / 2
    val cy = y + h / 2
}

internal class ReactorLayout(widthDp: Float, heightDp: Float, teaching: Boolean = false) {
    val height = 412f * heightDp / widthDp
    private val touch = maxOf((height - 777f).coerceIn(58f, 68f), 58f * 412 / widthDp)
    val pause = Target(399f - touch, 7f, touch, touch)
    private val bottom = height - touch - 15f
    val undo = Target(18f, bottom, 106f, touch)
    val reset = Target(133f, bottom, 106f, touch)
    val submit = Target(248f, bottom, 146f, touch)
    private val rowSpace = (bottom - 5f - 262f - 240f) / 3
    private val chipHeight = if (teaching) touch else
        (rowSpace - 11f).coerceIn(maxOf(40f, 58f * 412 / widthDp), touch)
    private val pitch = chipHeight + 11f
    val tray = bottom - 5f - 3 * pitch
    val deck = tray - 262f
    val chamberHeight = (deck - pause.y - pause.h).coerceAtLeast(0f)
    val coreScale = minOf(1.04f, chamberHeight / 248f)
    val action = Target(46f, bottom - touch - 6f, 320f, touch)
    private val cardTop = deck + 197f
    private val cardBottom = action.y - 12f
    val card = CardBounds(cardTop, action.cy - 29f, minOf(1f, (cardBottom - cardTop) / 268f), cardBottom)

    fun chip(socket: Socket, index: Int, single: Boolean): Target {
        val col = if (single) index else socket.ordinal
        val row = if (single) 0.8f else index.toFloat()
        return Target(35f + col * 124f, tray + row * pitch, 94f, chipHeight)
    }

    fun slot(socket: Socket, puzzle: EquationPuzzle): Target {
        if (puzzle.signs.isEmpty()) {
            val x = if (puzzle.request.startsWith("?")) 84f else 215f
            return Target(x, deck + 116f, 76f, 49f)
        }
        val x = when (socket) {
            Socket.SIGN -> 97f
            Socket.NUMBER -> 175f
            Socket.ANSWER -> 287f
        }
        return Target(x, deck + 84f, 70f, 72f)
    }
}
