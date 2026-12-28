package com.dirtyredz.astromath.reactor

import android.graphics.Paint
import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.learning.correction
import com.dirtyredz.astromath.math.Arithmetic
import com.dirtyredz.astromath.math.operand

private const val CYAN = -0x9a4101

internal fun Art.reactorCore(lit: Boolean, pulse: Float) {
    val power = if (lit) MINT else CYAN
    glow(0f, 0f, 176f, if (lit) MINT else BLUE)
    box(-86f, -66f, 172f, 132f, 14f, BLUE, INK, 6f, GLASS)
    glow(0f, 0f, 91f, BLUE)
    mirror(0f) {
        box(-80f, -54f, 18f, 108f, 6f, MINT, power)
        path("M-88 -82H-110L-138 -54V54L-110 82H-88", INK, 32f)
        path("M-88 -82H-110L-138 -54V54L-110 82H-88", STEEL, 21f)
        path("M-88 -82H-110L-138 -54V54L-110 82H-88", power, 6f)
        repeat(5) {
            box(-158f, -45f + 20 * it, 40f, 12f, 5f, GOLD, INK, 4f, ORANGE)
        }
        if (pulse < 1f) {
            val y = 58f - 116 * pulse
            glow(-138f, y, 45f, MINT)
            dot(-138f, y, 8f, ICE)
        }
    }
    repeat(2) { side ->
        group(0f, 0f, angle = side * 180f) {
            val rail = "M-110 -77L-80 -100H80L110 -77V-59L85 -40H-85L-110 -59Z"
            path(rail, ICE)
            path(rail, INK, 6f)
            box(-110f, -82f, 220f, 24f, 10f, GLASS, INK, 5f, INK)
            repeat(11) {
                box(-99f + 18.6f * it, -76f, 12f, 12f, 3f, if (lit || it % 2 == 0) power else STEEL)
            }
            box(-73f, -111f, 146f, 19f, 8f, GOLD, INK, 5f, ORANGE)
            repeat(7) { group(-60f + 19 * it, -101f) { path("M0 7L10 -7", INK, 7f) } }
        }
    }
    repeat(3) { group(0f, 0f, angle = 60f * it) {
        c.drawOval(-63f, -16f, 63f, 16f, brush(power, 2f))
    } }
    dot(0f, 0f, if (lit) 37f else 27f, power)
    dot(0f, 0f, if (lit) 37f else 27f, ICE, 3f)
    path("M8 -32L-19 4H-3L-10 30L19 -6H3Z", INK)
}

internal fun Art.reactorScene(view: ReactorLayout, game: ReactorEngine, level: Int) {
    val edge = if (game.closed) MINT else STEEL
    val n = game.run.index + 1
    val status = when (game.outcome) {
        Attempt.FIRST -> "Circuit closed! +10"
        Attempt.CORRECTED -> "Circuit repaired!"
        Attempt.REVEAL -> "Correct circuit"
        Attempt.RETRY -> "You submitted"
        null -> game.circuitHeading
    }
    box(0f, 0f, 412f, view.height, 0f, GLASS, bottom = INK)
    group(206f, view.deck - view.chamberHeight / 2) {
        box(-43f, -206f, 86f, 412f, 0f, GLASS, STEEL, 5f)
        mirror(0f) {
            path("M22 -206V206", edge, 8f)
            val wall = "M210 -140L144 -88V88L210 140Z"
            path(wall, GLASS)
            path(wall, STEEL, 4f)
            repeat(6) { group(163f, 22f * it - 45) { path("M0 0L34 -17", INK, 10f) } }
            val wire = "M206 1H81M178 1V43L145 76V206"
            path(wire, INK, 18f)
            path(wire, STEEL, 9f)
            path(wire, if (game.closed) MINT else SOFT, 3f)
        }
        group(0f, 0f, view.coreScale) { reactorCore(game.closed, game.pulse) }
    }
    with(view.pause) {
        box(10f, y, x - 20f, h, 16f, GLASS, STEEL, 2f, INK)
        label("Reactor Repair", 26f, y + 22f, 21f, MINT, x - 135f, Paint.Align.LEFT)
        label("Level $level", 26f, y + 47f, 16f, SOFT, align = Paint.Align.LEFT)
        label("${game.run.score} pts", x - 28f, y + 22f, 20f, GOLD, align = Paint.Align.RIGHT)
        val seconds = game.elapsed / 1000
        val time = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
        label("Elapsed $time", x - 28f, y + 47f, 15f, SOFT, 152f, Paint.Align.RIGHT)
        box(x, y, w, h, 16f, GLASS, STEEL, 2f, INK)
        repeat(2) { box(cx - 11 + it * 16, cy - 15, 6f, 30f, 3f, ICE) }
    }
    group(0f, view.deck) {
        box(0f, 0f, 412f, view.height - view.deck, 0f, 0xff0b2142.toInt())
        mirror {
            path("M0 22L26 0H206M12 355V30L32 10H76M12 355L62 405H78", edge, 3f)
            path("M61 -30V18H41L26 33V65L12 79M0 120H36", edge, 3f)
            path("M0 120H18V186H53", edge, 4f)
            dot(53f, 186f, 5f, INK)
            dot(53f, 186f, 5f, edge, 3f)
        }
        label(status, 206f, 24f, 21f, if (game.closed) MINT else GOLD, 278f)
        val count = if (game.closed) n else n - 1
        repeat(6) { box(94f + it * 38, 46f, 34f, 9f, 5f, if (it < count) MINT else INK, STEEL, 1f) }
        box(33f, 72f, 346f, 98f, 16f, INK, edge)
    }
    equation(view, game)
    when {
        game.teaching -> correction(view.card, game.puzzle.problem, null,
            game.outcome == Attempt.REVEAL, 1f, showPod = false, rowHeading = game.heading)
        game.closed -> group(0f, view.deck + 211f) {
            box(22f, 0f, 368f, 216f, 20f, GLASS, MINT, 2f, INK)
            label("Power restored!", 206f, 57f, 30f, MINT)
            label("$n of 6 circuits online", 206f, 111f, 22f)
            label(if (n == 6) "Reactor online!" else "Next up · Circuit ${n + 1}", 206f, 165f, 19f, SOFT)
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
    val mid = view.deck + 120f
    if (fact != null) {
        label(operand(fact.a), 65f, mid, 35f, max = 54f)
        label("=", 261f, mid, 34f)
    } else {
        val slot = view.slot(Socket.ANSWER, puzzle)
        if (puzzle.lines.size == 2) label(puzzle.lines.first(), 206f, mid - 25, 24f, max = 318f)
        else label("ANSWER", 206f, mid - 25, 16f, MINT)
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
        label(hint, 206f, view.deck + 228f, 26f, MINT)
        label("Tap an answer to fit it", 206f, view.deck + 270f, 19f)
    } else {
        label(if (game.complete) "Tap to swap a piece" else "Tap a piece in each column",
            206f, view.tray - 55f, 19f)
    }
    for (socket in puzzle.sockets) {
        if (!single) label(socket.name, view.chip(socket, 0, false).cx, view.tray - 19, 15f, socket.color)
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
            if (enabled) ICE else STEEL, 2f, if (lit) ORANGE else INK)
        label(text, cx, cy, 20f, if (lit) INK else if (enabled) ICE else SOFT)
    }
    action(view.undo, "Undo", game.canUndo)
    action(view.reset, "Reset", game.draft != Draft())
    action(view.submit, "Submit", game.complete, true)
}
