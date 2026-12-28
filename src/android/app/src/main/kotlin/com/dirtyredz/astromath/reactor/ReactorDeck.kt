package com.dirtyredz.astromath.reactor

import android.graphics.Paint
import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.learning.correction
import com.dirtyredz.astromath.math.Arithmetic
import com.dirtyredz.astromath.math.operand

private val next = listOf("Left coil", "Right coil", "Lower rail", "Upper rail", "Core seal", "Ignition")

internal fun Art.deck(view: ReactorLayout, game: ReactorEngine) {
    val edge = if (game.repairs >= 5) MINT else RIM
    val head = view.equationTop - view.deck
    group(0f, view.deck) {
        box(0f, 22f, 412f, view.height - view.deck - 22, 0f, 0xff0b2142.toInt())
        path("M0 22L26 0H386L412 22Z", 0xff0b2142.toInt())
        path("M0 22L26 0H386L412 22", edge, 3f)
        mirror {
            path("M14 120V67L27 54V33L42 18H61V0M12 152V360L23 371V${view.terminal - 26}L49 ${view.terminal}H63", edge, 3f)
            if (view.lowerRings) {
                dot(63f, view.terminal, 5f, INK)
                dot(63f, view.terminal, 5f, edge, 3f)
            }
        }
        label(game.part, 206f, head * .34f, minOf(21f, head * .44f), if (game.repairs > 0) MINT else GOLD, 278f)
        repeat(6) {
            box(94f + it * 38, head * .71f - 4, 34f, 9f, 5f, if (it < game.repairs) MINT else INK, RIM, 1f)
        }
    }
    box(33f, view.equationTop, 346f, view.equationHeight, 16f, INK, edge, 2f)
    equation(view, game)
    when {
        game.teaching -> correction(view.card, game.puzzle.problem, null,
            game.outcome == Attempt.REVEAL, 1f, showPod = false, rowHeading = game.heading)
        game.exploding || game.bonus -> group(0f, view.equationEnd + 39f) {
            val n = game.repairs
            box(22f, 0f, 368f, 238f, 20f, GLASS, if (game.exploding) HOT else MINT, 2f, INK)
            if (game.exploding) {
                label("Reactor exploded!", 206f, 83f, 28f, HOT)
                label("Restarting round", 206f, 151f, 24f)
            } else {
                label(if (game.outcome == Attempt.FIRST) "Circuit closed!  +10" else "Circuit repaired!",
                    206f, 43f, 24f, GOLD)
                label("$n of 6 circuits online", 206f, 103f, 21f)
                label(if (n == 6) "Power restored!" else "Next up \u00b7 ${next[n]}", 206f, 168f, 26f, MINT, 342f)
            }
        }
        else -> tray(view, game)
    }
}

private val Socket.color get() = when (this) {
    Socket.SIGN -> MINT
    Socket.NUMBER -> SOFT
    Socket.ANSWER -> GOLD
}

private fun Art.equation(view: ReactorLayout, game: ReactorEngine) {
    val puzzle = game.puzzle
    val fact = puzzle.problem.expression as? Arithmetic
    val mid = view.mid
    if (fact != null) {
        label(operand(fact.a), 65f, mid, 35f, max = 54f)
        label("=", 261f, mid, 34f)
    } else {
        val slot = view.slot(Socket.ANSWER, puzzle)
        if (puzzle.lines.size == 2) label(puzzle.lines.first(), 206f, mid - view.equationHeight / 4, 24f, max = 318f)
        else label("ANSWER", 206f, mid - view.equationHeight / 4, 16f, MINT)
        label(puzzle.request.substringBefore('?').trim(), slot.x - 15, slot.cy, 24f,
            max = 153f, align = Paint.Align.RIGHT)
        label(puzzle.request.substringAfter('?').trim(), slot.x + slot.w + 15, slot.cy, 24f,
            max = 186f, align = Paint.Align.LEFT)
    }
    for (socket in puzzle.sockets) with(view.slot(socket, puzzle)) {
        val value = game.displayed.label(socket)
        val filled = value != null && game.moving != socket
        box(x, y, w, h, 11f, if (filled) socket.color else GLASS, socket.color, 2f,
            if (filled) socket.color else INK)
        label(if (filled) value!! else "?", cx, cy, if (fact == null) 27f else 34f,
            if (filled) INK else socket.color, w - 8)
    }
}

private fun Art.tray(view: ReactorLayout, game: ReactorEngine) {
    val puzzle = game.puzzle
    val single = puzzle.signs.isEmpty()
    if (single) {
        val hint = puzzle.lines.last().takeIf { it.startsWith("Find ") } ?: "Find the answer"
        label(hint, 206f, view.hintY, 21f, MINT)
        label("Tap an answer to fit it", 206f, view.tray + 12f, 19f)
    } else {
        val missing = puzzle.sockets.firstOrNull { game.draft.label(it) == null }
        val hint = if (missing == null) "Tap to swap" else "Fit the ${missing.name.lowercase()}"
        label("${game.circuitHeading} \u00b7 $hint", 206f, view.hintY, 18f, max = 350f)
    }
    for (socket in puzzle.sockets) {
        if (!single) label(socket.name, view.chip(socket, 0, false).cx, view.columnY, 15f, socket.color)
        repeat(puzzle.count(socket)) { i ->
            val value = checkNotNull(puzzle.fit(game.draft, socket, i).label(socket))
            val selected = game.draft.label(socket) == value
            val color = socket.color
            with(view.chip(socket, i, single)) {
                repeat(4) {
                    box(x + 17 + 18 * it, y - 3, 7f, h + 6, 2f, GOLD)
                }
                box(x, y, w, h, 12f, if (selected) color else GLASS, color, 2f, if (selected) color else INK)
                label(value, cx, cy, minOf(35f, h * .72f), if (selected) INK else color, w - 16)
                if (selected) group(x + w - 17, y + 13) { path("M-6 0L-2 5L7 -5", INK, 3f) }
                else {
                    box(x + 9, y + 10, 9f, 3f, 1f, color)
                    box(x + w - 18, y + h - 13, 9f, 3f, 1f, color)
                }
            }
        }
    }
    game.moving?.let { socket ->
        val value = game.draft.label(socket)
        val index = (0 until puzzle.count(socket)).first { puzzle.fit(game.draft, socket, it) == game.draft }
        val source = view.chip(socket, index, single)
        val dest = view.slot(socket, puzzle)
        val x = source.cx + (dest.cx - source.cx) * game.slide
        val y = source.cy + (dest.cy - source.cy) * game.slide
        group(x, y) {
            box(-35f, -26f, 70f, 52f, 11f, socket.color, ICE)
            label(checkNotNull(value), 0f, 0f, 30f, INK, 62f)
        }
    }
    fun action(target: Target, text: String, enabled: Boolean, primary: Boolean = false) = with(target) {
        val lit = primary && enabled
        box(x, y, w, h, 16f, if (lit) 0xfffff99d.toInt() else if (enabled) GLASS else INK,
            if (enabled) ICE else RIM, 2f, if (lit) ORANGE else INK)
        label(text, cx, cy, 20f, if (lit) INK else if (enabled) ICE else SOFT)
    }
    action(view.undo, "Undo", game.canUndo)
    action(view.reset, "Reset", game.draft != Draft())
    action(view.submit, "Submit", game.complete, true)
}
