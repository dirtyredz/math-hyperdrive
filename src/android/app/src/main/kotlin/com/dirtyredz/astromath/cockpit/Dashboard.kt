package com.dirtyredz.astromath.cockpit

import android.graphics.Typeface
import com.dirtyredz.astromath.cockpit.jump.Jump
import com.dirtyredz.astromath.game.RunEngine

internal val CockpitEngine.impact get() =
    (phase == Phase.RETRY || phase == Phase.REVEAL || phase == Phase.GAME_OVER) &&
        age < CockpitEngine.IMPACT_MS

internal fun CockpitEngine.wave() = "${run.index + 1} / ${RunEngine.QUESTION_COUNT}"

internal fun CockpitEngine.status() = when {
    phase == Phase.AIM -> {
        val tenths = (deadline - age + 99) / 100
        "${tenths / 10}.${tenths % 10} s"
    }
    phase == Phase.MISS -> "SHOT MISSED"
    impact -> "SHIELD HIT"
    teaching -> "LET’S SOLVE IT"
    phase == Phase.GAME_OVER -> "SHIELDS DOWN"
    phase == Phase.JUMP || phase == Phase.ARRIVAL -> "NEXT QUESTION"
    chain() == Chain.CLEAR -> "ALL CLEAR!"
    else -> "SUM PATROL"
}

private val instrumentFont by lazy { Typeface.create("sans-serif", Typeface.BOLD) }

private fun Art.word(text: String, x: Float, baseline: Float, size: Float, color: Int, width: Float) {
    val paint = brush(color)
    val previous = paint.typeface
    paint.typeface = instrumentFont
    paint.textSize = size
    val measured = paint.measureText(text)
    if (measured > width) paint.textSize *= width / measured
    c.drawText(text, x, baseline, paint)
    paint.typeface = previous
}

internal fun Art.statusStrip(f: CockpitEngine) {
    statusHousing()
    if (f.phase == Phase.AIM) {
        word(f.wave(), 153f, 33f, 21f, ICE, 76f)
        path("M200 12V38", 0x778badda, 1.6f)
        word(f.status(), 252f, 33f, 21f, AURORA, 86f)
    } else {
        val alert = f.phase == Phase.MISS || f.impact || f.teaching || f.phase == Phase.GAME_OVER
        word(f.status(), 206f, 32f, 18f, if (alert) GOLD else ICE, 184f)
    }
}

private fun Art.questionWell(scaleY: Float, prompt: String, solved: Boolean) = group(206f, 50f) {
    c.scale(1f, 1f / scaleY)
    val split = prompt.indexOf('\n')
    if (split < 0) {
        word(prompt, 0f, 16f, 46f, if (solved) GOLD else ICE, 218f)
    } else {
        word(prompt.substring(0, split), 0f, -13f, 36f, ICE, 214f)
        word(prompt.substring(split + 1), 0f, 40f, 40f, AURORA, 214f)
    }
}

internal fun Art.console(view: FlightGeometry, prompt: String, solved: Boolean,
                         score: Int, shields: Int, grade: Int) = group(0f, view.deckY) {
    c.scale(1f, view.deckScale)
    wings(shields)
    raisedDisplay()
    questionWell(view.deckScale, prompt, solved)
    grille()
    counterHousing()
    fun row(y: Float, title: String, value: String, size: Float, color: Int) = group(375f, y) {
        c.scale(1f, 1f / view.deckScale)
        word(title, 0f, -9f, 14f, 0xffc7e3ff.toInt(), 50f)
        word(value, 0f, 19f, size, color, 52f)
    }
    row(99f, "SCORE", score.toString(), 23f, 0xffffdc66.toInt())
    row(171f, "LEVEL", if (grade == 0) "K" else grade.toString(), 30f, ICE)
}

internal fun Art.dashboard(f: CockpitEngine, view: FlightGeometry, grade: Int, jump: Jump) {
    val question = if (jump.incoming) checkNotNull(f.run.next) else f.run.current
    val solved = f.teaching || f.chain() == Chain.CLEAR || (f.phase == Phase.JUMP && !jump.incoming)
    val answer = if (solved) question.answer.toString() else "?"
    console(view, "${question.prompt} = $answer", solved, f.displayScore, f.shield, grade)
}
