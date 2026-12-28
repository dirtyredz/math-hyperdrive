package com.dirtyredz.astromath.reactor

import android.graphics.Paint
import com.dirtyredz.astromath.drawing.*

internal const val RIM = 0xff667aca.toInt()
private val parts = listOf("All systems failing", "Left coil fixed", "Right coil fixed",
    "Lower rail fixed", "Upper rail fixed", "Core sealed", "Reactor online!")
internal val ReactorEngine.part get() = parts[repairs]

internal fun Art.reactorScene(view: ReactorLayout, game: ReactorEngine, level: Int, chamber: ReactorChamber) {
    box(0f, 0f, 412f, view.height, 0f, INK)
    chamber.draw(this, view, game)
    with(view.pause) {
        box(10f, y, x - 21f, h, 16f, GLASS, RIM, 2f, INK)
        label("Reactor Repair", 27f, y + h * .33f, 21f, MINT, x - 135f, Paint.Align.LEFT)
        label("Level $level", 27f, y + h * .71f, 16f, SOFT, align = Paint.Align.LEFT)
        label("${game.run.score} pts", x - 31f, y + h * .33f, 20f, GOLD, align = Paint.Align.RIGHT)
        label("${game.repairs} of 6 online", x - 31f, y + h * .71f, 15f, SOFT, 125f, Paint.Align.RIGHT)
        box(x, y, w, h, 16f, GLASS, RIM, 2f, INK)
        repeat(2) { box(cx - 11 + it * 16, cy - 15, 6f, 30f, 3f, ICE) }
    }
    group(0f, view.clockTop) {
        val safe = game.repairs == 6
        val color = when {
            safe || game.clock.danger == Danger.CALM -> MINT
            game.clock.danger == Danger.WARNING -> GOLD
            else -> HOT
        }
        val h = view.clockHeight
        box(12f, 0f, 388f, h, 15f, INK, color, 2f)
        val title = if (safe) "REACTOR" else if (game.exploding) "EXPLOSION" else "MELTDOWN"
        label(title, 29f, h * .36f, 16f, if (safe) MINT else ICE, align = Paint.Align.LEFT)
        repeat(15) {
            box(29f + it * 12, h * .72f - 4, 9f, 8f, 2f,
                if (safe || it < game.clock.segments) color else 0xff354779.toInt())
        }
        if (game.bonus) {
            box(217f, h / 2 - 16, 69f, 33f, 10f, MINT)
            label("+8 s", 251f, h / 2, 20f, INK)
        }
        label(if (safe) "SAFE" else game.clock.display, 382f, h / 2, if (safe) 29f else 34f,
            color, 91f, Paint.Align.RIGHT)
    }
    deck(view, game)
}
