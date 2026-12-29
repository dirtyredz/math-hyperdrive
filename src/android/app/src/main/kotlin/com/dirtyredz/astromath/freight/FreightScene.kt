package com.dirtyredz.astromath.freight

import com.dirtyredz.astromath.drawing.Art
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RunEngine

internal val FreightEngine.displayScore: Int
    get() = if (phase == FreightPhase.CHECK && outcome == Attempt.FIRST) run.score - RunEngine.HIT_POINTS
        else run.score

internal fun FreightEngine.prompt() = run.current.display(
    assisted || phase == FreightPhase.LESSON || phase == FreightPhase.LOCKED)

internal fun FreightEngine.guidance() = when (phase) {
    FreightPhase.CHECK -> loadLine()
    FreightPhase.SPILL -> "Try again"
    FreightPhase.BACK_OUT -> verdict()
    FreightPhase.LOCKED -> if (outcome == Attempt.FIRST) "Delivered!   +10 pts" else "Delivered!"
    FreightPhase.DRIVING -> when {
        train.bumper != null -> "Blocked   •   Try another way"
        still -> "Tap a neighbour or an arrow"
        cars > 0 -> "$cars ${if (cars == 1) "car" else "cars"}   •   Mind your tail"
        train.trail.size == 1 -> "Drag the engine to collect crates"
        else -> "Load ${train.load}   •   Keep drawing"
    }
    else -> ""
}

private fun Art.header(l: FreightLayout, g: FreightEngine, signal: Int) {
    plate(22f, l.bar, 566f, 90f)
    label("FREIGHT SNAKE", 177f, l.bar + 36, 32f, aqua, 285f)
    repeat(6) {
        box(47f + it * 45, l.bar + 65, 38f, 7f, 3f, if (it < g.cars) aqua else 0xff415973.toInt())
    }
    label("${g.run.index + 1} / 6", 382f, l.bar + 45, 30f, snow, 110f)
    label("${g.displayScore} pts", 509f, l.bar + 45, 32f, amber, 134f)
    plate(604f, l.bar, 94f, 90f)
    for (x in listOf(635f, 657f)) box(x, l.bar + 27, 10f, 36f, 3f, snow)

    val y = l.equation
    box(0f, y - 27, 720f, 54f, 0f, alloy, bottom = slate)
    plate(30f, y - l.equationHalf, 660f, 2 * l.equationHalf, 0xff6d87a2.toInt(), 16f)
    val lines = g.prompt().lines()
    val wide = lines.size > 1 || lines.first().length > 12
    val divider = if (wide) 470f else 386f
    lines.forEachIndexed { i, line ->
        val dy = if (lines.size == 1) 0f else (i - .5f) * l.equationHalf * .9f
        label(line, (30 + divider) / 2, y + dy, if (lines.size == 1) 60f else l.equationHalf * .76f,
            snow, divider - 56)
    }
    box(divider, y - 32, 2f, 64f, 0f, 0xff475975.toInt())
    label("LOAD", divider + 57, y, 23f, pale, 84f)
    label(g.train.load.toString(), (divider + 790) / 2, y, 67f, signal, 564 - divider)
}

private fun Art.controls(l: FreightLayout, g: FreightEngine, signal: Int) {
    label(g.guidance(), 360f, l.foot - 35, if (l.board) 29f else 33f, signal, 675f)
    val pad = l.pad
    plate(pad.left, pad.top, pad.width, pad.height, 0xff62829e.toInt(), 18f)
    for ((d, rect) in l.arrows) {
        if (g.still) plate(rect.left + 2, rect.top + 2, rect.width - 4, rect.height - 4, radius = 12f)
        val y = if (g.still) rect.center.y else pad.center.y + d.dy * pad.height * .26f
        group(rect.center.x, y, angle = when (d) {
            Direction.LEFT -> -90f
            Direction.RIGHT -> 90f
            Direction.UP -> 0f
            Direction.DOWN -> 180f
        }) { path("M-15 7L0 -6L15 7", snow, 7f) }
    }
    if (!g.still) label("SWIPE", 225f, pad.center.y, 18f, pale)
    val action = l.action
    if (g.needsNext) {
        box(action.left, action.top, action.width, action.height, 18f, aqua, snow)
        label("Next", action.center.x, action.center.y, 34f, night)
    } else {
        val status = when (g.phase) {
            FreightPhase.DRIVING -> "Reach the dock"
            FreightPhase.LOCKED -> "+1 car"
            FreightPhase.SPILL -> g.verdict()
            FreightPhase.BACK_OUT -> "Try again"
            else -> "Checking"
        }
        label(status, action.center.x, action.center.y, 32f, signal, action.width - 12)
    }
    if (l.hints && l.height - pad.bottom >= 88) {
        val hint = when {
            g.phase == FreightPhase.LOCKED -> "New car attached"
            g.submitted?.correct == true -> "Unloading"
            g.submitted != null -> "Load doesn't fit"
            g.still -> "Step back to undo a pickup"
            g.train.trail.size == 1 -> "Swipe below the map to steer"
            else -> "Trace back to undo a pickup"
        }
        label(hint, 360f, pad.bottom + (l.height - pad.bottom) * .42f, 28f, pale, 670f)
        if (l.height - pad.bottom >= 115) stripes(289f, l.height - 43, 7)
    }
}

internal fun Art.freightScene(l: FreightLayout, g: FreightEngine, input: FreightInput? = null) {
    if (g.done) return
    val signal = if (g.submitted?.correct == false) reject else aqua
    warehouse(l, g, signal)
    header(l, g, signal)
    train(l, g, input)
    controls(l, g, signal)
    dockFeedback(l, g, signal)
    if (g.phase == FreightPhase.LESSON) lesson(l, g)
}
