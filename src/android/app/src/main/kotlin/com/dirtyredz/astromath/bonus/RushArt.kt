package com.dirtyredz.astromath.bonus

import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import com.dirtyredz.astromath.R
import com.dirtyredz.astromath.drawing.*
import kotlin.math.sin

internal val rushLight = 0xff68f6ff.toInt()
private val goldLight = 0xffffbf32.toInt()

@Composable
internal fun rememberRush(): RushSprites {
    val resources = LocalResources.current
    return remember(resources) { RushSprites(StationSprites(resources)) }
}

internal class RushSprites(private val sprites: StationSprites) {
    private val backing = sprites.load(R.drawable.rush_backing)
    private val comet = sprites.load(R.drawable.rush_comet)
    private val hoop = sprites.load(R.drawable.rush_hoop)
    private val fighter = sprites.load(R.drawable.rush_fighter)

    fun tunnel(art: Art, layout: RushLayout, motion: Long) = with(art) {
        group(206f, layout.horizon, layout.tunnelScale) {
            sprites.draw(c, backing, 360f, 618f)
        }
        group(110f + 18 * sin(motion / 900f), layout.cometY, layout.cometScale) {
            sprites.draw(c, comet, 161f, 246f)
        }
    }

    fun ring(art: Art, number: Int, selected: Boolean, matched: Boolean) = with(art) {
        sprites.draw(c, hoop, 124f, 124f)
        if (selected) {
            dot(0f, 0f, 79f, if (matched) MINT else GOLD, 7f)
            if (matched) path("M-21 94L-6 109L23 80", MINT, 10f)
            else path("M-16 124L0 103L16 124Z", GOLD)
        }
        label(number.ringLabel(), 0f, -4f, 99f, ICE, 137f)
    }

    fun ship(art: Art) = sprites.draw(art.c, fighter, 120f, 136f)
}

private fun Art.countingDot(x: Float, y: Float) = group(x, y) {
    box(-10f, -10f, 20f, 20f, 10f, 0xfffff6c8.toInt(), 0xfffff5bd.toInt(), 1f, 0xffdb7019.toInt())
}

private fun Art.dots(count: Int, y: Float, numbered: Boolean = false) {
    repeat(count) {
        val x = 206f + (it - (count - 1) / 2f) * 38
        countingDot(x, y)
        if (numbered) label((it + 1).toString(), x, y + 34, 18f, rushLight)
    }
}

private fun Art.lines(text: String, y: Float, size: Float) {
    val rows = text.lines()
    rows.forEachIndexed { i, line ->
        label(line, 206f, y + (i - (rows.size - 1) / 2f) * (size + 4), size, ICE, 332f)
    }
}

private fun Art.intro(layout: RushLayout, ring: Ring, still: Boolean) {
    val top = layout.rail - 276
    stationPanel(24f, 22f, 364f, 108f)
    label("BONUS FLIGHT", 206f, 51f, 17f, goldLight)
    label("COMET RUSH", 206f, 91f, 35f, rushLight)
    stationPanel(24f, top, 364f, 250f)
    if (ring.dots > 0) {
        label(ring.prompt, 206f, top + 38, 27f, GOLD)
        dots(ring.dots, top + 89)
    } else lines(ring.prompt, top + 65, 28f)
    label("Fly through the matching ring.", 206f, top + 138, 20f, ICE, 346f)
    label("Collect 8 rings to finish.", 206f, top + 181, 18f, MINT)
    label(if (still) "Take your time." else "Tap Fly through before the rings pass!", 206f, top + 214, 17f, SOFT, 340f)
}

private fun Art.header(game: RushEngine, level: Int) {
    stationPanel(17f, 16f, 378f, 148f)
    label("Comet Rush", 38f, 42f, 22f, rushLight, align = Paint.Align.LEFT)
    label("Level $level", 374f, 42f, 17f, ICE, align = Paint.Align.RIGHT)
    val ring = game.ring
    if (ring.dots > 0) {
        label(ring.prompt, 38f, 93f, 19f, ICE, 151f, Paint.Align.LEFT)
        repeat(ring.dots) {
            countingDot(210f + it * 34, 93f)
        }
    } else lines(ring.prompt, 93f, 24f)
    repeat(8) {
        box(38f + it * 33, 128f, 28f, 11f, 5f,
            if (it < game.matches) rushLight else 0xff030912.toInt(), 0xff70879f.toInt(), 1f)
    }
    label("${game.matches} / 8", 351f, 133f, 18f, GOLD)
}

private fun Art.feedback(layout: RushLayout, game: RushEngine) {
    val top = layout.cardTop
    val wrong = game.phase == Wave.WRONG
    stationPanel(17f, top, 378f, 190f)
    if (wrong) {
        label(game.failureHeading, 206f, top + 33, 23f, goldLight, 332f)
        if (game.ring.dots > 0) dots(game.ring.dots, top + 80, true)
        lines(game.ring.working, top + if (game.ring.dots > 0) 157 else 111, 22f)
    } else {
        label("Ring collected!", 206f, top + 40, 29f, MINT)
        lines(game.ring.working, top + 99, 20f)
        label("${game.matches} down · ${8 - game.matches} to go", 206f, top + 152, 20f, GOLD)
    }
}

private fun Art.rail(layout: RushLayout, game: RushEngine) {
    val top = layout.railTop
    stationPanel(14f, top, 384f, layout.height - top - 12)
    val hint = when {
        game.locked -> "Flying through ${game.chosen?.ringLabel()}"
        game.still -> "Motion OFF · Tap to steer"
        else -> "Steer, then tap Fly through in time!"
    }
    label(hint, 206f, top + 23, 18f, rushLight, 352f)
    game.ring.choices.forEachIndexed { i, n ->
        val selected = game.lane == i
        val x = layout.center(i)
        stationPanel(x - 57, layout.rail, 114f, layout.touch, if (selected) goldLight else 0)
        label(n.ringLabel(), x, layout.rail + layout.touch / 2, 29f, if (selected) goldLight else ICE)
    }
}

internal fun Art.rushScene(layout: RushLayout, game: RushEngine, level: Int, art: RushSprites) {
    art.tunnel(this, layout, game.motion)
    if (game.phase == Wave.INTRO) return intro(layout, game.ring, game.still)
    val showingCard = game.phase == Wave.MATCH || game.phase == Wave.WRONG
    val flying = game.phase == Wave.CROSS
    val depth = game.depth
    val y = layout.hoopY(depth)
    if (game.phase == Wave.MATCH && !game.still) {
        dot(206f, layout.horizon, 30 + 510 * game.progress, MINT, 7f)
    }
    game.ring.choices.forEachIndexed { lane, n ->
        val x = 206 + (lane - 1) * (98 + depth * 34)
        group(x, y, layout.hoopRadius(depth) / 124) {
            art.ring(this, n, game.lane == lane, game.phase == Wave.MATCH)
        }
    }
    if (showingCard) feedback(layout, game)
    else {
        val travel = if (flying) game.progress else 0f
        val x = 206 + ((game.lane ?: 1) - 1) * (124 + 8 * travel)
        group(x, layout.ship + (y - layout.ship) * travel, layout.fighterScale * (1 - travel * .48f)) {
            art.ship(this)
        }
        rail(layout, game)
    }
    header(game, level)
}
