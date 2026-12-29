package com.dirtyredz.astromath.freight

import com.dirtyredz.astromath.drawing.Art
import com.dirtyredz.astromath.learning.CardBounds
import com.dirtyredz.astromath.learning.correction
import com.dirtyredz.astromath.math.Arithmetic
import com.dirtyredz.astromath.math.Op
import com.dirtyredz.astromath.math.spoken

internal class MakeTen(val sum: Arithmetic) {
    private val missing = 10 - sum.a
    private val rest = sum.b - missing
    val split = "Split ${sum.b} into $missing and $rest."
    val first = "${sum.a} + $missing = 10"
    val second = "10 + $rest = ${sum.answer}"
    val solved = "${sum.prompt} = ${sum.answer}"
}

internal fun FreightEngine.makeTen(): MakeTen? {
    val sum = run.current.expression as? Arithmetic ?: return null
    return if (sum.op == Op.ADD && sum.a in 1..9 && sum.b in 1..9 && sum.answer > 10) MakeTen(sum) else null
}

internal fun FreightEngine.loadLine(): String {
    val values = submitted?.crates ?: train.trail.mapNotNull { it.pickup }
    return if (values.isEmpty()) "0" else values.joinToString(" + ") + " = ${train.load}"
}

internal fun FreightEngine.explanation(): String {
    val ten = makeTen()
    return "Your load ${loadLine()}. " + if (ten != null) {
        "Make a ten. ${ten.split} ${ten.first}. ${ten.second}. ${ten.solved}"
    } else run.current.steps.spoken()
}

internal fun Art.lesson(l: FreightLayout, g: FreightEngine) {
    box(0f, 0f, 720f, l.height, 0f, 0xc9010810.toInt())
    val ten = g.makeTen()
    val heading = "YOUR LOAD   ${g.loadLine()}"
    if (ten == null) {
        group(0f, 0f, 720f / 412) {
            correction(CardBounds(l.sharedY, l.sharedY + 319, 1f), g.run.current,
                g.train.load, false, 1f, rowHeading = heading)
        }
        return
    }
    group(0f, l.lessonTop) {
        plate(35f, 0f, 650f, 850f, 0xff8bb0cb.toInt(), 24f, 4f)
        label(heading, 360f, 75f, 32f, reject, 610f)
        label("Make a ten", 360f, 173f, 61f, snow, 600f)
        label(ten.split, 360f, 252f, 36f, pale, 600f)
        repeat(ten.sum.answer) {
            dot(108f + it % 10 * 56, 337f + it / 10 * 62, 22f, if (it < ten.sum.a) aqua else amber)
        }
        label(ten.first, 360f, 487f, 46f)
        label(ten.second, 360f, 562f, 46f)
        label(ten.solved, 360f, 644f, 58f, aqua, 600f)
        box(90f, 718f, 540f, 100f, 17f, aqua)
        label("Try again", 360f, 768f, 40f, night)
    }
}
