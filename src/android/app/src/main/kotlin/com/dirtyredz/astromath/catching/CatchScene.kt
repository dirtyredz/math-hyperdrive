package com.dirtyredz.astromath.catching

import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.learning.CardBounds
import com.dirtyredz.astromath.learning.correction

private val amber = 0xffff8555.toInt()

internal fun Art.cargoPrompt(display: String, solved: Boolean) {
    val color = if (solved) recovered else ICE
    val text = display.replace('-', '−')
    val split = text.indexOf('\n')
    if (split < 0) label(text, 206f, 151f, 41f, color, 208f)
    else {
        label(text.substring(0, split), 206f, 136f, 24f, color, 208f)
        label(text.substring(split + 1), 206f, 166f, 24f, color, 208f)
    }
}

private fun Art.slider(game: CatchEngine) {
    stationPanel(16f, 0f, 380f, 75f)
    val hint = if (game.solved) "Pod caught!" else game.impact?.status ?: "Slide to catch"
    val light = if (game.solved) recovered else amber
    label(hint, 206f, 22f, 20f, if (game.dropping) ICE else light, 352f)
    box(57f, 48f, 298f, 9f, 4f, 0xff030912.toInt(), 0xff718997.toInt(), 2f)
    group(game.basket, 52f) {
        box(-30f, -11f, 60f, 22f, 5f, ICE, 0xff030912.toInt(), 2f, 0xff354455.toInt())
        stationLamp(0f, 0f, 41f, light)
    }
}

internal fun Art.catchScene(field: CatchField, game: CatchEngine, level: Int, art: CargoArt) {
    if (game.done) return
    val run = game.run
    val question = run.current
    val rim = if (game.teaching) field.teachingRim else field.rim
    val scale = if (game.teaching) minOf(CARGO_SCALE, (rim - field.actionY - 65) / 178) else CARGO_SCALE
    art.deck(this, field, rim, scale)
    stationPanel(14f, 13f, 313f, 56f)
    label("${run.index + 1} / ${RankCatalog.QUESTIONS_PER_PATROL}", 67f, 41f, 21f, amber)
    label("Level $level", 168f, 41f, 16f)
    label("${run.score} pts", 275f, 41f, 18f, GOLD)
    stationPanel(337f, 10f, 62f, 62f)
    pauseBars(368f, 41f)
    cargoPrompt(question.display(game.solved), game.solved)
    val reveal = game.teaching && game.outcome == Attempt.REVEAL
    when {
        game.teaching -> {
            val bounds = CardBounds(214f, field.actionY, minOf(1f, (field.actionY - 227f) / 268f))
            correction(bounds, question, run.wrong, reveal, 1f, showPod = false,
                rowHeading = if (run.wrong == null) CatchEngine.MISS else null)
        }
        game.solved -> {
            group(206f, minOf(rim - 140f, rim * .72f)) {
                box(-92f, -26f, 184f, 52f, 26f, 0xff263b50.toInt(), recovered, 2f, 0xff060e1a.toInt())
                path("M-72 0l10 10 19 -21", recovered, 5f)
                label(if (game.outcome == Attempt.FIRST) "+10 points" else "Corrected!",
                    19f, 0f, 22f, recovered, 126f)
            }
            glow(game.basket, rim - 24, 140f, 0x7374ffc0)
        }
        game.still -> {
            stationPanel(90f, field.height - 137, 232f, 38f)
            label("Motion OFF · Tap a lane", 206f, field.height - 118, 16f)
        }
    }
    val netX = netSeat(if (reveal) game.selected?.let { game.laneX(it) } ?: game.basket else game.basket, scale)
    question.choices.forEachIndexed { lane, value ->
        val x = game.laneX(lane)
        when {
            game.impact == CatchImpact.EMPTY -> group(x, rim, scale) { art.crash(this, lane, game.crashProgress) }
            game.dropping -> {
                val active = game.still && lane == game.selected
                if (game.still) box(x - 56, field.laneTop, 112f, field.laneHeight, 16f,
                    0x66060914, if (active) recovered else 0xff718997.toInt())
                val start = field.planetY(run.index, lane, 0f) - CatchField.RADIUS + 141 * scale
                val y = start + (rim - 61 * scale - start) * game.progress
                group(x, y, scale) { art.cargo(this, value, active) }
            }
            game.selected == lane && game.impact != null -> group(netX, rim, scale) {
                art.wrongPod(this, value, game, x, netX)
            }
            game.selected == lane || (reveal && value == question.answer) -> {
                val seat = if (game.selected == lane) netX else x
                val answer = reveal && value == question.answer
                val offset = if (answer) 36 else 23
                group(seat, rim - offset * scale, scale) { art.cargo(this, value, answer) }
            }
        }
    }
    group(netX, rim, scale) { art.recoveryNet(this, game.solved) }
    if (!game.teaching && (!game.still || game.solved)) group(0f, field.strip) { slider(game) }
}
