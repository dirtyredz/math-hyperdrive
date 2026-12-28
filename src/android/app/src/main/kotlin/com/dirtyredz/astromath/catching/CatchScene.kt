package com.dirtyredz.astromath.catching

import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.learning.CardBounds
import com.dirtyredz.astromath.learning.correction
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.shop.*

private fun Art.terrain() {
    path("M0 -140L65 -85L150 -110L269 -53L374 -144L412 -125V200H0Z", 0xff5b46ae.toInt())
    path("M0 -79L80 -95L167 -42L332 -80L412 -121V200H0Z", 0xff392882.toInt())
    fun crystal(x: Float, scale: Float, tilt: Float) = group(x, -15f, scale, tilt) {
        val shard = "M-17 0L-23 -63L0 -103L18 -60L15 0Z"
        path(shard, 0xffa46aec.toInt())
        path(shard, INK, 3f)
        path("M0 -103L-6 -56L-23 -63Z", 0xffffddfd.toInt())
        path("M-6 -56L18 -60L15 0L-1 0Z", 0xff452798.toInt())
        path("M-6 -56L-1 0", 0xfff4a2ff.toInt(), 2f)
    }
    crystal(12f, 1.2f, -11f)
    crystal(42f, .65f, 15f)
    crystal(319f, .55f, -11f)
    crystal(382f, 1f, 15f)
    crystal(405f, 1.55f, -11f)
    val ground = "M0 -24L75 -32L142 -20L278 -26L412 -17V200H0Z"
    path(ground, 0xff281c68.toInt())
    path(ground, 0xff9977f0.toInt(), 4f)
    repeat(11) { box(it * 43f - 24, 3f + it * 17 % 39, 26f, 5f, 3f, STEEL) }
}

private fun Art.ship(companion: Sidekick) = group(206f, 164f) {
    mirror(0f) {
        path("M119 23L131 98L157 32Z", 0x4251ffed)
        path("M127 25L136 68L148 25Z", MINT)
        box(114f, -4f, 44f, 44f, 12f, GOLD, INK, 4f, ORANGE)
        path("M126 30H146", ICE, 5f)
        val wing = "M0 -19L101 -28L151 -62L174 -56L167 -27L195 3L182 21L0 26Z"
        path(wing, ICE)
        path(wing, INK, 5f)
        path("M123 -23L168 -44L154 -21L183 4L127 2Z", BLUE)
        path("M139 12H172", INK, 6f)
        path("M141 12H166", MINT, 3f)
    }
    box(-50f, -79f, 100f, 100f, 50f, MINT, INK, 5f, BLUE)
    group(0f, -49f, .68f) { sidekick(companion) }
    val frame = "M-119 -34H119L136 0L111 47H-111L-136 0Z"
    path(frame, GOLD)
    path(frame, INK, 5f)
    box(-108f, -27f, 216f, 64f, 16f, INK, ICE, 2f)
    repeat(3) { box(-62f + 48 * it, 43f, 28f, 7f, 3f, MINT, INK, 2f) }
}

internal fun Art.shipPrompt(display: String, solved: Boolean) {
    val color = if (solved) MINT else ICE
    val text = display.replace('-', '−')
    val split = text.indexOf('\n')
    if (split < 0) label(text, 206f, 169f, 36f, color, 196f)
    else {
        label(text.substring(0, split), 206f, 155f, 22f, color, 196f)
        label(text.substring(split + 1), 206f, 182f, 23f, color, 196f)
    }
}

private fun Art.basket(cadet: Cadet) {
    c.drawOval(-58f, 117f, 58f, 137f, brush(0xaa080e32.toInt()))
    mirror(0f) {
        box(4f, 102f, 24f, 26f, 8f, ICE, INK, 3f, SOFT)
        path("M21 80L43 27", INK, 17f)
        path("M21 80L43 27", ICE, 10f)
        dot(43f, 26f, 10f, GOLD)
        dot(43f, 26f, 10f, INK, 3f)
    }
    box(-23f, 68f, 46f, 45f, 14f, ICE, INK, 4f, SOFT)
    box(-13f, 93f, 26f, 12f, 5f, MINT, INK, 2f, BLUE)
    group(0f, 64f, 1.12f) { helmet(cadet) }
    path("M-52 0H52L37 29H-37Z", GOLD)
    path("M-52 0H52L37 29H-37Z", INK, 4f)
    c.drawLine(-CatchField.HALF_OPENING, 0f, CatchField.HALF_OPENING, 0f, brush(INK, 16f))
    c.drawLine(-CatchField.HALF_OPENING, 0f, CatchField.HALF_OPENING, 0f, brush(MINT, 8f))
    path("M-18 16H18", INK, 5f)
}

internal fun Art.catchScene(field: CatchField, game: CatchEngine, player: Player, companion: Sidekick) {
    if (game.done) return
    val run = game.run
    val question = run.current
    val rim = if (game.teaching) field.teachingRim else field.rim
    sky()
    box(0f, 0f, 412f, field.height, 0f, 0x99070b29.toInt())
    group(0f, field.height - 133) { terrain() }
    box(14f, 13f, 313f, 56f, 17f, GLASS, STEEL, 2f, INK)
    label("${run.index + 1} / ${RankCatalog.QUESTIONS_PER_PATROL}", 67f, 41f, 21f, MINT)
    label("Level ${player.rank.level}", 168f, 41f, 16f, SOFT)
    label("${run.score} pts", 275f, 41f, 18f, GOLD)
    box(337f, 10f, 62f, 62f, 17f, GLASS, STEEL, 2f, INK)
    path("M361 30V52M375 30V52", ICE, 6f)
    ship(companion)
    shipPrompt(question.display(game.solved), game.solved)
    val reveal = game.outcome == Attempt.REVEAL
    when {
        game.teaching -> {
            val bounds = CardBounds(230f, field.actionY, (field.actionY - 243f) / 268f)
            correction(bounds, question, run.wrong, reveal, 1f, showPod = false)
        }
        game.solved -> {
            panel(260f, 102f, MINT)
            label("Great catch!", 206f, 298f, 29f, MINT)
            label(if (game.outcome == Attempt.FIRST) "+10 points" else "Corrected!", 206f, 336f, 22f, GOLD)
        }
        game.firstReturn -> {
            val top = minOf(282f, rim - 204f)
            panel(top, 97f)
            label("Here it comes again!", 206f, top + 34, 23f)
            label("Same question  ·  No points lost", 206f, top + 68, 16f, MINT)
        }
        game.still -> {
            box(124f, 269f, 164f, 42f, 17f, INK)
            label("Motion OFF", 206f, 290f, 20f, MINT)
            box(90f, field.height - 129, 232f, 32f, 15f, INK)
            label("Tap a lane to choose", 206f, field.height - 113, 16f)
        }
    }
    var returning = false
    question.choices.forEachIndexed { lane, value ->
        val x = CatchField.laneX(lane)
        when {
            game.firstReturn && !game.returning(lane) -> Unit
            !game.dropping -> {
                if (game.selected == lane || (reveal && value == question.answer)) {
                    if (game.solved && rim > 535f) {
                        repeat(7) { i ->
                            val left = (x - 78).coerceIn(18f, 238f)
                            group(left + 26 * i, rim - 116 - 31 * (i % 2)) {
                                path("M0 -8L2 -2L7 0L2 2L0 8L-2 2L-7 0L-2 -2Z", ICE)
                            }
                        }
                    }
                    group(x, rim - CatchField.RADIUS) {
                        if (reveal && value == question.answer) dot(0f, 0f, 49f, MINT, 6f)
                        if (reveal && value != question.answer) c.scale(.8f, .8f)
                        planet(lane, value, false)
                    }
                }
            }
            game.still -> {
                val active = lane == game.selected
                box(x - 56, 324f, 112f, rim - 304, 20f,
                    if (active) 0xaa106578.toInt() else 0xbb101845.toInt(), if (active) MINT else STEEL)
                group(x, 391f) { planet(lane, value, false) }
            }
            game.returning(lane) -> {
                returning = true
                group(x, rim - 24) {
                    path("M0 61V-95M-15 -80L0 -95L15 -80", MINT, 5f)
                    planet(lane, value, false)
                }
            }
            else -> group(x, field.planetY(game.progress(lane))) { planet(lane, value, true) }
        }
    }
    group(game.basket, rim, minOf(1f, (field.height - rim) / 142f)) { basket(player.cadet) }
    if (!game.teaching && (!game.still || game.solved)) group(0f, field.strip) {
        box(16f, 0f, 380f, 75f, 23f, GLASS, STEEL, 3f, INK)
        val hint = when {
            game.solved -> "Planet caught!"
            game.firstReturn -> "Get ready"
            returning -> "Here it comes again!  ·  No points lost"
            else -> "Slide to catch"
        }
        label(hint, 206f, 24f, 19f, if (returning) MINT else ICE, 352f)
        path("M57 51H355", STEEL, 6f)
        box(game.basket - 30, 43f, 60f, 16f, 8f, MINT, ICE, 2f, BLUE)
    }
}
