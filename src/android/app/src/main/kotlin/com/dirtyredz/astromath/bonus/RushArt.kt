package com.dirtyredz.astromath.bonus

import android.graphics.Paint
import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.players.panel
import kotlin.math.sin

private fun Art.tunnel(layout: RushLayout, time: Long) {
    box(0f, 0f, 412f, layout.height, 0f, INK, bottom = 0xff31207d.toInt())
    group(206f, layout.horizon) {
        glow(0f, 0f, 370f, 0xff6236ce.toInt())
        glow(0f, 0f, 116f, BLUE)
        repeat(24) { i ->
            group(0f, 0f, angle = i * 15f) {
                path("M0 20V780", if (i % 3 == 0) 0x887aaaff.toInt() else STEEL, if (i % 3 == 0) 2f else 1f)
                box(-2f, 55 + (i * 47 + time % 4000 / 12f) % 333, 4f, 7f, 2f, ICE)
            }
        }
        repeat(7) { i ->
            val d = (i + time % 1700 / 1700f) / 7
            val r = 24 + d * d * 560
            dot(0f, 0f, r, 0x80596bb5.toInt(), 1 + 6 * d)
            c.drawArc(-r, -r, r, r, i * 97f + d * 45, 32f, false,
                brush(if (i % 2 == 0) MINT else 0xffcb90ff.toInt(), 2 + 5 * d))
        }
        glow(0f, 0f, 80f, 0x9939feff.toInt())
    }
}

private fun Art.comet() {
    path("M-12 -18Q46 -84 198 -95Q92 -62 19 15Z", 0xffff85f8.toInt())
    path("M-10 -12Q52 -77 168 -88L13 14Z", MINT)
    path("M-8 -9Q49 -58 130 -75Q52 -37 12 12Z", ICE)
    path("M-26 -30Q-2 -55 58 -71M70 -22Q95 -45 155 -59", SOFT, 3f)
    glow(0f, 0f, 84f, MINT)
    dot(0f, 0f, 27f, MINT)
    dot(0f, 0f, 23f, ICE)
    box(-18f, -18f, 36f, 36f, 18f, GOLD, bottom = ORANGE)
    dot(-6f, -6f, 6f, ICE)
    dot(9f, 5f, 4f, ORANGE)
}

private fun Art.ship() {
    mirror(0f) {
        path("M0 -50Q-16 -33 -16 -9L-56 14V29L-15 23L0 31Z", ICE)
        path("M-16 -9L-56 14V29L-15 23Z", BLUE)
        path("M-44 9L-56 14V29L-44 27Z", ORANGE)
        path("M0 -50Q-16 -33 -16 -9L-56 14V29L-15 23L0 31", INK, 3f)
        path("M-27 22L-21 54L-16 22Z", MINT)
        box(-28f, -6f, 14f, 37f, 6f, MINT, INK, 3f, BLUE)
    }
    path("M0 -28Q-10 -18 -10 1L0 7L10 1Q10 -18 0 -28Z", INK)
    path("M-2 -16L-5 -6", MINT, 3f)
    box(-10f, 19f, 20f, 12f, 4f, GOLD, INK, 3f, ORANGE)
}

private fun Art.hoop(number: Int, selected: Boolean, matched: Boolean) {
    val rim = if (selected) GOLD else MINT
    dot(0f, 0f, 52f, INK, 18f)
    dot(0f, 0f, 52f, if (selected) ORANGE else BLUE, 12f)
    c.drawArc(-52f, -52f, 52f, 52f, 175f, 190f, false, brush(rim, 12f))
    c.drawArc(-57f, -57f, 57f, 57f, 217f, 109f, false, brush(ICE, 3f))
    repeat(4) {
        group(0f, 0f, angle = it * 90f + 45) {
            box(-9f, -60f, 18f, 16f, 6f, INK)
            box(-5f, -55f, 10f, 5f, 2f, rim)
        }
    }
    if (selected) {
        path("M-12 77L0 62L12 77Z", GOLD)
        if (matched) repeat(12) { group(0f, 0f, angle = it * 30f) { path("M0 -66V-76", GOLD, 4f) } }
    }
    label(number.ringLabel(), 0f, -2f, 43f, ICE, 82f, outline = true)
}

private fun Art.dots(count: Int, y: Float, numbered: Boolean = false) {
    repeat(count) {
        val x = 206f + (it - (count - 1) / 2f) * 38
        dot(x, y, 12f, GOLD)
        dot(x, y, 12f, ICE, 2f)
        if (numbered) label((it + 1).toString(), x, y + 34, 18f, MINT)
    }
}

private fun Art.lines(text: String, y: Float, size: Float) {
    val rows = text.lines()
    rows.forEachIndexed { i, line ->
        label(line, 206f, y + (i - (rows.size - 1) / 2f) * (size + 4), size, ICE, 332f)
    }
}

private fun Art.intro(layout: RushLayout, ring: Ring) {
    val top = layout.rail - 284
    group(118f, (top - 112) * .74f, minOf(1.5f, (top - 112) / 160)) { comet() }
    group(206f, top - 86) {
        val flag = "M-202 -43L0 -66L202 -43L182 6L202 55L0 34L-202 55L-182 6Z"
        path(flag, GOLD)
        path(flag, ICE, 3f)
        label("BONUS FLIGHT", 0f, -27f, 17f, INK)
        label("COMET RUSH", 0f, 8f, 35f, INK)
    }
    panel(top, 250f, MINT)
    if (ring.dots > 0) {
        label(ring.prompt, 206f, top + 38, 27f, GOLD)
        dots(ring.dots, top + 89)
    } else lines(ring.prompt, top + 65, 28f)
    label("Fly through the matching ring.", 206f, top + 138, 20f, ICE, 346f)
    label("Collect 8 rings to finish.", 206f, top + 181, 18f, MINT)
    label("Missed rings come back!", 206f, top + 214, 17f, SOFT)
}

private fun Art.header(game: RushEngine, level: Int) {
    box(17f, 16f, 378f, 148f, 22f, GLASS, STEEL, 2f, INK)
    label("Comet Rush", 38f, 42f, 22f, MINT, align = Paint.Align.LEFT)
    label("Level $level", 374f, 42f, 17f, SOFT, align = Paint.Align.RIGHT)
    val ring = game.ring
    if (ring.dots > 0) {
        label(ring.prompt, 38f, 93f, 19f, ICE, 151f, Paint.Align.LEFT)
        repeat(ring.dots) {
            dot(210f + it * 34, 93f, 10f, GOLD)
            dot(210f + it * 34, 93f, 10f, ICE, 2f)
        }
    } else lines(ring.prompt, 93f, 24f)
    repeat(8) { box(38f + it * 33, 128f, 28f, 11f, 5f, if (it < game.matches) MINT else INK, STEEL, 1f) }
    label("${game.matches} / 8", 351f, 133f, 18f, GOLD)
}

private fun Art.feedback(layout: RushLayout, game: RushEngine) {
    val top = layout.near + 86
    val wrong = game.phase == Wave.WRONG
    panel(top, 190f, if (wrong) GOLD else MINT)
    if (wrong) {
        label("You flew through ${game.chosen?.ringLabel()}", 206f, top + 33, 23f, GOLD, 332f)
        if (game.ring.dots > 0) dots(game.ring.dots, top + 80, true)
        lines(game.ring.working, top + if (game.ring.dots > 0) 157 else 111, 22f)
    } else {
        label("Ring collected!", 206f, top + 40, 29f, MINT)
        lines(game.ring.working, top + 99, 20f)
        label("${game.matches} down · ${8 - game.matches} to go", 206f, top + 152, 20f, GOLD)
        group(206f, layout.bottom + 21, .72f) { ship() }
    }
}

private fun Art.rail(layout: RushLayout, game: RushEngine) {
    val top = layout.rail - 46
    box(14f, top, 384f, layout.height - top - 12, 20f, GLASS, STEEL, 2f, INK)
    val hint = when {
        game.locked -> "Flying through ${game.chosen?.ringLabel()}"
        game.still -> "Motion OFF · Tap to steer"
        game.phase == Wave.RETURN -> "Skipped? Here they come again!"
        else -> "Slide or tap to steer"
    }
    label(hint, 206f, top + 23, 18f, MINT, 352f)
    game.ring.choices.forEachIndexed { i, n ->
        val selected = game.lane == i
        val x = layout.center(i)
        box(x - 57, layout.rail, 114f, layout.touch, 16f, if (selected) GOLD else INK,
            if (selected) ICE else STEEL, 2f)
        label(n.ringLabel(), x, layout.rail + layout.touch / 2, 28f, if (selected) INK else ICE)
    }
}

internal fun Art.rushScene(layout: RushLayout, game: RushEngine, level: Int) {
    tunnel(layout, game.motion)
    if (game.phase == Wave.INTRO) return intro(layout, game.ring)
    val showingCard = game.phase == Wave.MATCH || game.phase == Wave.WRONG
    val flying = game.phase == Wave.CROSS
    val depth = game.depth
    val near = layout.near
    val passing = if (game.phase == Wave.RETURN)
        sin(game.progress * Math.PI.toFloat()) else 0f
    val y = near - (1 - depth) * (near - layout.horizon) * .64f + passing * (layout.ship - near + 52)
    group(120f + 22 * sin(game.motion / 900f), layout.horizon + 19, .82f) { comet() }
    if (game.phase == Wave.MATCH && !game.still) {
        dot(206f, layout.horizon, 30 + 510 * game.progress, MINT, 7f)
    }
    if (game.phase == Wave.RETURN) {
        group(37f, near - 66, .8f) {
            path("M15 74Q-36 11 25 -17", GOLD, 5f)
            path("M11 -27L40 -23L21 0Z", GOLD)
        }
    }
    fun drawShip() {
        val travel = if (flying) game.progress else 0f
        val x = 206 + ((game.lane ?: 1) - 1) * (124 + 8 * travel)
        group(x, layout.ship + (y - layout.ship) * travel, 1 - travel * .48f) { ship() }
    }
    if (passing > 0) drawShip()
    game.ring.choices.forEachIndexed { lane, n ->
        val x = 206 + (lane - 1) * (98 + depth * 34)
        group(x, y, .68f + .32f * depth) { hoop(n, game.lane == lane, game.phase == Wave.MATCH) }
    }
    if (showingCard) feedback(layout, game)
    else {
        if (passing <= 0) drawShip()
        rail(layout, game)
    }
    header(game, level)
}
