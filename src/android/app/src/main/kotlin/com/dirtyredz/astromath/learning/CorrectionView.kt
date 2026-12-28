package com.dirtyredz.astromath.learning

import android.graphics.Paint
import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.math.*

data class CardBounds(val cardTop: Float, val actionY: Float, val cardScale: Float, val bottom: Float = actionY - 13f)

fun Art.correction(view: CardBounds, p: RankedProblem, wrong: Int?, reveal: Boolean, progress: Float, showPod: Boolean = reveal,
                   rowHeading: String? = null) {
    val sum = p.expression
    if (sum is Arithmetic && (sum.op == Op.ADD || sum.op == Op.SUB) &&
        sum.a > 0 && sum.b > 0 && maxOf(sum.a, sum.answer) <= 20) {
        group(206f, view.cardTop, view.cardScale) {
            c.translate(-206f, -219f)
            box(29f, 219f, 354f, 268f, 24f, GLASS, GOLD, 3f, INK)
            val message = rowHeading ?: if (wrong == null) "Time’s up!" else {
                val delta = kotlin.math.abs(wrong - p.answer)
                if (wrong > p.answer) "$wrong is $delta too many" else "$wrong is $delta too few"
            }
            label(message, 206f, 253f, 23f, GOLD, 322f)
            dots(sum, progress)
            if (showPod) group(206f, 537f, .63f) { pod(p.answer) }
        }
    } else {
        workedSteps(view, p, wrong, rowHeading)
    }
    button(view.actionY, if (reveal) "Continue" else "Try again", primary = true)
}

private fun Art.workedSteps(view: CardBounds, p: RankedProblem, wrong: Int?, rowHeading: String?) {
    val height = view.bottom - view.cardTop
    val heading = rowHeading ?: if (wrong == null) "Time’s up!" else "You chose $wrong"
    val scale = (height / 306f).coerceIn(.86f, 1f)
    group(0f, view.cardTop) {
        box(28f, 0f, 356f, height, 24f, GLASS, GOLD, 3f, INK)
        label(heading, 206f, 29f * scale, 21f * scale, GOLD, 322f, outline = true)
        val start = 44f * scale
        val spacing = (height - start - 8f) / p.steps.size
        p.steps.forEachIndexed { index, line ->
            val y = start + (index + .5f) * spacing
            dot(65f, y, 16f, INK)
            dot(65f, y, 16f, MINT, 2f)
            label((index + 1).toString(), 65f, y, 16f, MINT)
            label(line.caption, 96f, y - 12f * scale, 16f * scale, SOFT, 270f, Paint.Align.LEFT)
            label(line.equation.replace('-', '−'), 96f, y + 13f * scale, 23f * scale,
                if (index == p.steps.lastIndex) GOLD else ICE, 270f, Paint.Align.LEFT)
        }
    }
}

private fun Art.dots(p: Arithmetic, progress: Float) {
    val adding = p.op == Op.ADD
    val total = if (adding) p.answer else p.a
    val columns = minOf(10, total)
    val rows = (total + columns - 1) / columns
    val dx = minOf(39f, 292f / columns)
    val dy = minOf(36f, 116f / rows)
    val radius = minOf(dx, dy) * .37f
    repeat(total) { i ->
        val x = 206 + (i % columns - (columns - 1) * .5f) * dx
        val y = 344 + (i / columns - (rows - 1) * .5f) * dy
        if (adding) {
            val shift = (1 - progress) * (if (i < p.a) -12 else 12)
            dot(x + shift, y, radius, if (i < p.a) GOLD else MINT)
        } else {
            dot(x, y, radius, if (i < p.answer) MINT else STEEL)
            if (i >= p.answer) c.drawLine(x - radius, y + radius, x + radius, y - radius, brush(HOT, 2f))
        }
    }
    val hint = if (adding) "Join ${p.a} and ${p.b}" else "Cross out ${p.b} from ${p.a}"
    label(hint, 206f, 420f, 18f, SOFT)
    label("${p.prompt} = ${p.answer}", 206f, 455f, 29f)
}
