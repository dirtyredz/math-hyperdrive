package com.dirtyredz.astromath.freight

import com.dirtyredz.astromath.drawing.Art

internal fun FreightEngine.verdict() = when (phase) {
    FreightPhase.CHECK -> "${train.load} ON BOARD"
    FreightPhase.SPILL -> if (checkNotNull(submitted).tooMuch) "TOO MUCH" else "TOO LITTLE"
    FreightPhase.BACK_OUT -> if (still || reverseSteps >= 2) "Backed out" else "Backing out"
    FreightPhase.LOCKED -> "LOAD LOCKED"
    else -> ""
}

private fun Art.doorLoad(load: Delivery, phase: FreightPhase, elapsed: Long) {
    val crates = load.crates.ifEmpty { listOf(0) }
    val pitch = minOf(118f, 630f / crates.size)
    val size = pitch / 118f
    val tail = crates.lastIndex * pitch
    val spill = phase == FreightPhase.SPILL
    val progress = if (spill) 1f else elapsed / FreightPhase.CHECK.duration.toFloat()
    val fall = if (spill) elapsed / FreightPhase.SPILL.duration.toFloat() else 0f
    val impact = 6f + 50f * size
    val front = when {
        load.correct -> 126f - (230f + tail) * (progress / .94f).coerceAtMost(1f)
        progress < .5f -> 126f + (impact - 126f) * progress * 2
        progress < .65f -> impact
        else -> impact + (126f - impact) * ((progress - .65f) / .35f).coerceAtMost(1f)
    }

    box(-68f, -58f, 136f, 24f, 3f, night)
    stripes(-67f, -50f, 7)
    group(0f, 0f) {
        c.clipRect(-320f, -35f, 320f, 816f)
        box(-68f, -35f, 136f, 222f + tail, 8f, night, alloy, 3f)
        for (y in -20..(166 + tail).toInt() step 32) {
            box(-59f, y.toFloat(), 118f, 20f, 6f, 0xff496477.toInt(), bottom = slate)
        }
        if (!load.correct) {
            val opening = 68f - 47f * (progress * 3).coerceAtMost(1f)
            for (x in listOf(-74f, opening)) {
                box(x, -32f, 74f - opening, 38f, 4f, reject, night, 3f)
                box(x, -3f, 74f - opening, 7f, 2f, snow)
            }
        }
        crates.forEachIndexed { i, n ->
            val side = if (i % 2 == 0) -1 else 1
            val x = side * (150f + i * 12) * fall
            val y = front + i * pitch - 85 * fall + 850 * fall * fall
            group(x, y, size, side * fall * (95 + i * 21)) { crate(n, !load.correct) }
        }
    }
    if (!load.correct && progress in 0.5f..0.75f) {
        mirror(0f) { path("M60 15L98 6M59 32L95 50M51 48L70 79", amber, 7f) }
    }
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
    if (!g.still && !win) {
        group(360f, l.top, l.scale) { doorLoad(load, g.phase, g.elapsed) }
        return
    }
    val fall = if (spill) .78f else 0f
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
