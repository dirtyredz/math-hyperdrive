package com.dirtyredz.astromath.learning

import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.math.*

fun Art.correction(view: FlightGeometry, p: RankedProblem, wrong: Int?, reveal: Boolean, progress: Float) {
    group(206f, view.cardTop, view.cardScale) {
        c.translate(-206f, -219f)
        workedExample(p, wrong, reveal, progress)
    }
    button(view.actionY, if (reveal) "Continue" else "Try again", primary = true)
}

private fun Art.workedExample(p: RankedProblem, wrong: Int?, reveal: Boolean, progress: Float) {
    box(29f, 219f, 354f, 268f, 24f, GLASS, GOLD, 3f, INK)
    val message = if (wrong == null) "Time’s up!" else {
        val delta = kotlin.math.abs(wrong - p.answer)
        if (wrong > p.answer) "$wrong is $delta too many" else "$wrong is $delta too few"
    }
    label(message, 206f, 253f, 23f, GOLD, 322f)
    val sum = p.expression
    if (sum is Arithmetic && (sum.op == Op.ADD || sum.op == Op.SUB) &&
        sum.a > 0 && sum.b > 0 && maxOf(sum.a, sum.answer) <= 20) {
        dots(sum, progress)
    } else {
        p.steps.forEachIndexed { index, line ->
            label(line, 206f, 324f + index * 52f, 24f, ICE, 322f)
        }
    }
    if (reveal) group(206f, 537f, .63f) { pod(p.answer) }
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
