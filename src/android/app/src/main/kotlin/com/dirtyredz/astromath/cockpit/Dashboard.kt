package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.drawing.*
import android.graphics.Paint
import android.graphics.Typeface
import android.util.SparseArray
import com.dirtyredz.astromath.cockpit.jump.Jump
import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.math.RankedProblem

private val waves = Array(RankCatalog.QUESTIONS_PER_PATROL) { "${it + 1} / ${RankCatalog.QUESTIONS_PER_PATROL}" }

internal fun CockpitEngine.wave() = waves[run.index]

internal class DashboardText {
    private val numbers = SparseArray<String>()
    private var question: RankedProblem? = null
    private var answered = false
    private var equation = ""

    fun number(value: Int): String = numbers[value] ?: value.toString().replace('-', '−').also { numbers.put(value, it) }

    fun prompt(problem: RankedProblem, solved: Boolean): String {
        if (problem !== question || answered != solved) {
            question = problem
            answered = solved
            equation = problem.display(solved)
        }
        return equation
    }

    private class Fit(val size: Float, val width: Float, val fitted: Float)
    private val fits = HashMap<String, Fit>()

    fun fit(paint: Paint, text: String, size: Float, width: Float): Float {
        val cached = fits[text]
        if (cached != null && cached.size == size && cached.width == width) return cached.fitted
        paint.textSize = size
        val measured = paint.measureText(text)
        val fitted = if (measured > width) size * (width / measured) else size
        fits[text] = Fit(size, width, fitted)
        return fitted
    }
}

internal fun CockpitEngine.status() = when {
    phase == Phase.AIM -> {
        val tenths = (deadline - age + 99) / 100
        "${tenths / 10}.${tenths % 10} s"
    }
    phase == Phase.MISS -> if (missKind == MissKind.TIMEOUT) "0.0 s" else "SHOT MISSED"
    impact -> "SHIELD HIT"
    teaching -> "LET’S SOLVE IT"
    phase == Phase.GAME_OVER -> "SHIELDS DOWN"
    phase == Phase.JUMP || phase == Phase.ARRIVAL -> "NEXT QUESTION"
    chain() == Chain.CLEAR -> "ALL CLEAR!"
    else -> "SUM PATROL"
}

private val instrumentFont by lazy { Typeface.create("sans-serif", Typeface.BOLD) }

private fun Art.word(dashboardText: DashboardText, text: String, x: Float, baseline: Float, size: Float, color: Int, width: Float) {
    val paint = brush(color)
    val previous = paint.typeface
    paint.typeface = instrumentFont
    paint.textSize = dashboardText.fit(paint, text, size, width)
    c.drawText(text, x, baseline, paint)
    paint.typeface = previous
}

internal fun Art.statusStrip(dashboardText: DashboardText, f: CockpitEngine) {
    statusHousing()
    if (f.phase == Phase.AIM) {
        word(dashboardText, f.wave(), 153f, 33f, 21f, ICE, 76f)
        path("M200 12V38", 0x778badda, 1.6f)
        word(dashboardText, f.status(), 252f, 33f, 21f, AURORA, 86f)
    } else {
        val alert = f.phase == Phase.MISS || f.impact || f.teaching || f.phase == Phase.GAME_OVER
        word(dashboardText, f.status(), 206f, 32f, 18f, if (alert) GOLD else ICE, 184f)
    }
}

private fun Art.questionWell(dashboardText: DashboardText, scaleY: Float, prompt: String, solved: Boolean) = group(206f, 50f) {
    c.scale(1f, 1f / scaleY)
    val split = prompt.indexOf('\n')
    if (split < 0) {
        word(dashboardText, prompt, 0f, 16f, 46f, if (solved) GOLD else ICE, 218f)
    } else {
        word(dashboardText, prompt.substring(0, split), 0f, -13f, 36f, ICE, 214f)
        word(dashboardText, prompt.substring(split + 1), 0f, 40f, 40f, AURORA, 214f)
    }
}

internal fun Art.console(dashboardText: DashboardText, view: FlightGeometry, prompt: String, solved: Boolean,
                         score: Int, shields: Int, level: Int) = group(0f, view.deckY) {
    c.scale(1f, view.deckScale)
    wings(shields)
    raisedDisplay()
    questionWell(dashboardText, view.deckScale, prompt, solved)
    grille()
    counterHousing()
    fun row(y: Float, title: String, value: String, size: Float, color: Int) = group(375f, y) {
        c.scale(1f, 1f / view.deckScale)
        word(dashboardText, title, 0f, -9f, 14f, 0xffc7e3ff.toInt(), 50f)
        word(dashboardText, value, 0f, 19f, size, color, 52f)
    }
    row(99f, "SCORE", dashboardText.number(score), 23f, 0xffffdc66.toInt())
    row(171f, "LEVEL", dashboardText.number(level), 30f, ICE)
}

internal fun Art.dashboard(dashboardText: DashboardText, f: CockpitEngine, view: FlightGeometry, level: Int, jump: Jump) {
    val question = if (jump.incoming) checkNotNull(f.run.next) else f.run.current
    val solved = f.teaching || f.chain() == Chain.CLEAR || (f.phase == Phase.JUMP && !jump.incoming)
    console(dashboardText, view, dashboardText.prompt(question, solved), solved, f.displayScore, f.shield, level)
}
