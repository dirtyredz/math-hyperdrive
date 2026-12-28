package com.dirtyredz.astromath.bonus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import com.dirtyredz.astromath.R
import com.dirtyredz.astromath.drawing.*
import kotlin.math.sin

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
