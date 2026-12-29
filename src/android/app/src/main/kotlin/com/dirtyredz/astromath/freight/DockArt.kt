package com.dirtyredz.astromath.freight

import com.dirtyredz.astromath.drawing.Art

internal fun FreightEngine.verdict() = when (phase) {
    FreightPhase.CHECK -> "${train.load} ON BOARD"
    FreightPhase.SPILL -> if (checkNotNull(submitted).tooMuch) "TOO MUCH" else "TOO LITTLE"
    FreightPhase.BACK_OUT -> if (still || reverseSteps >= 2) "Backed out" else "Backing out"
    FreightPhase.LOCKED -> "LOAD LOCKED"
    else -> ""
}

internal fun Art.dockFeedback(l: FreightLayout, g: FreightEngine, signal: Int) {
    if (g.phase == FreightPhase.BACK_OUT || g.phase == FreightPhase.LESSON) {
        group(360f, l.top, l.scale) {
            path("M-22 72L0 88L22 72M-22 98L0 114L22 98", reject, 8f)
        }
        return
    }
    val load = g.submitted ?: return
    val win = g.phase == FreightPhase.LOCKED
    val spill = g.phase == FreightPhase.SPILL
    val fall = if (!spill) 0f else if (g.still) .78f else g.elapsed / 1000f
    val y = l.top + l.pitch * 2.1f
    group(360f, y, minOf(1f, l.pitch / 103)) {
        c.translate(-360f, 0f)
        box(21f, 0f, 678f, 404f, 22f, alloy, night, 6f, slate)
        plate(33f, 12f, 654f, 380f, signal, 16f, 3f)
        label(g.verdict(), 360f, 68f, 48f, signal, 610f)
        if (win) {
            if (load.total <= 20) {
                val spacing = minOf(45f, 600f / maxOf(1, load.total))
                repeat(load.total) {
                    val x = 65 + it * spacing
                    box(x, 123f, spacing - 4, 63f, 5f, 0xffbafff6.toInt(), night, 2f, 0xff125465.toInt())
                    box(x + 5, 131f, spacing - 14, 13f, 2f, 0xff165c69.toInt())
                }
                label("${load.total} spaces filled", 360f, 224f, 31f)
            } else label(load.total.toString(), 360f, 170f, 76f, aqua)
        }
        val belt = if (win) 344f else 220f
        box(66f, belt, 474f, 28f, 6f, alloy, bottom = slate)
        repeat(18) { plate(76f + it * 26, belt + 4, 18f, 19f, radius = 8f) }
        val step = minOf(142f, (if (win) 350f else 450f) / maxOf(1, load.crates.size))
        val size = minOf(.9f, step / if (spill) 145 else 110)
        load.crates.forEachIndexed { index, n ->
            val spin = when (index % 3) { 0 -> -74f; 1 -> 57f; else -> 97f }
            val x = 82 + step * (index + .5f) + 165 * fall
            val cy = belt - 51 * size - 90 * fall + 355 * fall * fall
            group(x, cy, size, fall * spin) { crate(n, spill) }
        }
        if (win) path("M435 298L451 316L484 265", aqua, 9f)
    }
}
