package com.dirtyredz.astromath.moon

import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.learning.CardBounds
import com.dirtyredz.astromath.learning.correction
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.shop.*

internal fun Art.moonPrompt(display: String) {
    val lines = display.replace('-', '−').lines()
    if (lines.size == 1) label(lines.first(), 206f, 122f, 39f, ICE, 340f)
    else {
        label(lines.first(), 206f, 107f, 22f, ICE, 340f)
        label(lines.last(), 206f, 135f, 23f, ICE, 340f)
    }
}

private fun Art.status(game: MoonEngine, player: Player, left: Int) {
    box(14f, 13f, 313f, 56f, 17f, GLASS, STEEL, 2f, INK)
    label("Moon Hop", 74f, 41f, 18f, MINT)
    label("Level ${player.rank.level}", 177f, 41f, 16f, SOFT)
    label("${game.run.score} pts", 275f, 41f, 18f, GOLD)
    box(337f, 10f, 62f, 62f, 17f, GLASS, STEEL, 2f, INK)
    path("M361 30V52M375 30V52", ICE, 6f)
    panel(87f, 113f, MINT)
    moonPrompt(game.run.current.display(game.outcome != null))
    repeat(RankCatalog.QUESTIONS_PER_PATROL) { i ->
        group(65f + 29 * i, 171f) {
            val on = i < game.cells
            box(-5f, -14f, 10f, 5f, 1f, ICE)
            box(-10f, -11f, 20f, 24f, 4f, if (on) GOLD else INK, if (on) GOLD else SOFT, 2f)
            if (on) path("M2 -8L-6 2H0L-2 10L6 -2H1Z", INK)
        }
    }
    label(if (left == 1) "1 cell left" else "$left cells left", 298f, 171f, 17f, GOLD)
}

private fun Art.fork(route: MoonRoute, game: MoonEngine, player: Player) {
    val phase = game.phase
    val target = game.selected
    val question = game.run.current
    val home = Footing(206f, route.ground)
    val teaching = phase == Hop.TEACH
    val returning = phase == Hop.BOUNCE
    if (phase == Hop.RECENTER) {
        val t = game.progress
        val start = route.rocks[checkNotNull(target)]
        val feet = Footing(start.x + (206f - start.x) * t, start.y + (route.ground - start.y) * t)
        group(feet.x, feet.y) { ledge(1, null) }
        jumper(player.cadet, feet, 0f)
        val next = checkNotNull(game.run.next)
        c.save()
        c.clipRect(0f, 204f, 412f, route.ground)
        route.rocks.forEachIndexed { lane, rock ->
            group(rock.x, rock.y - (1 - t) * 400f) { ledge(lane, next.choices[lane]) }
        }
        c.restore()
        return
    }
    if (game.run.index > 0 && !teaching) group(home.x, home.y) { ledge(1, null) }
    if (!teaching) c.drawOval(155f, home.y - 10, 257f, home.y + 10, brush(0x88303557.toInt()))
    if (target != null && !game.still && !teaching && !game.collected) {
        repeat(26) { i ->
            val point = route.arc(target, i / 26f)
            dot(point.x, point.y, 2.7f, if (returning) GOLD else MINT)
        }
    }
    route.rocks.forEachIndexed { lane, rock ->
        val value = question.choices[lane]
        val edge = when {
            teaching && game.outcome == Attempt.REVEAL && value == question.answer -> MINT
            target != lane -> INK
            returning || teaching -> 0xffff9874.toInt()
            else -> MINT
        }
        group(rock.x, if (teaching) route.height - 298f else rock.y) { ledge(lane, value, edge) }
    }
    val feet = when {
        teaching -> Footing(206f, route.height - 118f)
        target == null || phase == Hop.READY -> home
        returning -> route.arc(target, 1 - game.progress)
        game.collected -> route.rocks[target]
        else -> route.arc(target, game.progress)
    }
    val tilt = when (phase) {
        Hop.BOUNCE -> -12f
        Hop.JUMP, Hop.GUIDE -> if (target == 0) -12f else 12f
        else -> 0f
    }
    jumper(player.cadet, feet, tilt)
}

internal fun Art.moonScene(route: MoonRoute, game: MoonEngine, player: Player, companion: Sidekick) {
    if (game.done) return
    val h = route.height
    val left = RankCatalog.QUESTIONS_PER_PATROL - game.cells
    val question = game.run.current
    lunarSurface(route.ground)
    group(355f, 251f, .77f, 8f) { sidekick(companion) }
    fork(route, game, player)
    status(game, player, left)
    box(0f, h - 101, 412f, 102f, 0f, GLASS, STEEL, 3f, INK)
    fun hint(title: String, detail: String) {
        label(title, 206f, h - 63, 23f, MINT)
        label(detail, 206f, h - 32, 17f)
    }
    when (game.phase) {
        Hop.TEACH -> {
            val bottom = minOf(482f, h - 312f)
            val bounds = CardBounds(211f, route.actionY, (bottom - 211f) / 268f, bottom)
            correction(bounds, question, game.run.wrong, game.outcome == Attempt.REVEAL, 1f, showPod = false)
        }
        Hop.READY -> if (game.still) {
            label("Motion OFF", 102f, h - 62, 19f, MINT)
            label("Tap a rock", 102f, h - 35, 16f)
        } else hint("Drag from your boots", "Aim at a rock and let go")
        Hop.JUMP, Hop.GUIDE -> hint("Low-gravity hop", "Landing on ${question.choices[checkNotNull(game.selected)]}")
        Hop.BOUNCE -> hint("You landed on ${game.run.wrong}", "Back to your foothold")
        Hop.LANDED, Hop.RECENTER -> {
            val points = if (game.outcome == Attempt.FIRST) "+10 points" else "Corrected!"
            val above = route.rocks[1].y >= 432f
            val top = if (above) 222f else route.ground - 70f
            if (game.phase == Hop.LANDED) {
                panel(top, 108f, MINT)
                label("Cell collected!", 206f, top + 37, 26f, MINT)
                label(points, 206f, top + 76, 23f, GOLD)
                repeat(5) { i ->
                    group(150f + 28 * i, top - 1 - 8 * (i % 2)) {
                        path("M0 -8L2 -2L8 0L2 2L0 8L-2 2L-8 0L-2 -2Z", GOLD)
                    }
                }
            }
            if (left == 0) hint("All cells collected!", "Round complete")
            else hint(if (left == 1) "1 cell to go!" else "$left cells to go!", "Next stop • Question ${game.cells + 1}")
        }
        Hop.DONE -> Unit
    }
}
