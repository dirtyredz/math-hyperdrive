package com.dirtyredz.astromath.reactor

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.imageResource
import com.dirtyredz.astromath.R
import com.dirtyredz.astromath.drawing.Art
import kotlin.math.sin

@Composable
internal fun rememberChamber(): ReactorChamber {
    val resources = LocalResources.current
    return remember(resources) {
        ReactorChamber { ImageBitmap.imageResource(resources, it).asAndroidBitmap() }
    }
}

internal class ReactorChamber(load: (Int) -> Bitmap) {
    private val calm = load(R.drawable.reactor_calm)
    private val warning = load(R.drawable.reactor_warning)
    private val critical = load(R.drawable.reactor_critical)
    private val safe = load(R.drawable.reactor_safe)
    private val parts = listOf(
        R.drawable.reactor_parts_0, R.drawable.reactor_parts_1, R.drawable.reactor_parts_2,
        R.drawable.reactor_parts_3, R.drawable.reactor_parts_4, R.drawable.reactor_parts_5,
        R.drawable.reactor_parts_6,
    ).map(load)
    private val sparks = load(R.drawable.reactor_sparks)
    private val fire = load(R.drawable.reactor_fire)
    private val blast = load(R.drawable.reactor_blast)
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val bounds = RectF(-240f, -124f, 240f, 124f)

    fun draw(art: Art, view: ReactorLayout, game: ReactorEngine) = with(art) {
        val danger = game.clock.danger
        val backing = when {
            game.repairs == 6 -> safe
            danger == Danger.CALM -> calm
            danger == Danger.WARNING -> warning
            else -> critical
        }
        group(206f, view.coreY, view.coreScale) {
            paint.alpha = 255
            c.drawBitmap(backing, null, bounds, paint)
            c.drawBitmap(parts[game.repairs], null, bounds, paint)
            if (game.repairs < 6) when (danger) {
                Danger.CALM -> Unit
                Danger.WARNING -> c.drawBitmap(sparks, null, bounds, paint)
                Danger.CRITICAL -> {
                    if (!game.still) paint.alpha = 238 + (17 * sin(game.elapsed / 47.0)).toInt()
                    c.drawBitmap(fire, null, bounds, paint)
                }
                Danger.EXPLOSION -> c.drawBitmap(blast, null, bounds, paint)
            }
        }
    }
}
