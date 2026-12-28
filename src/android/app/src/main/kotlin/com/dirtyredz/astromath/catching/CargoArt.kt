package com.dirtyredz.astromath.catching

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import com.dirtyredz.astromath.R
import com.dirtyredz.astromath.drawing.*

@Composable
internal fun rememberCargo(): CargoArt {
    val resources = LocalResources.current
    return remember(resources) { CargoArt(StationSprites(resources)) }
}

internal const val CARGO_SCALE = CatchField.HALF_OPENING / 96f
internal val recovered = 0xff74ffc0.toInt()

private const val NET_HALF = 139f

// Where the net and its pod are drawn; the catch itself still uses the unshifted basket.
internal fun netSeat(x: Float, scale: Float) = x.coerceIn(NET_HALF * scale, 412f - NET_HALF * scale)

internal class CargoArt(private val sprites: StationSprites) {
    private val backing = sprites.load(R.drawable.catch_backing)
    private val housing = sprites.load(R.drawable.catch_housing)
    private val pod = sprites.load(R.drawable.catch_pod)
    private val net = sprites.load(R.drawable.catch_net)
    private val burst = sprites.load(R.drawable.catch_burst)

    fun deck(art: Art, field: CatchField, rim: Float, scale: Float) = with(art) {
        // Keep the trolley on the track at source y=1233 across safe heights.
        val track = rim + 131 * scale
        group(0f, track) {
            c.clipRect(0f, -track, 412f, 0f)
            c.scale(412f / 720, track / 1233)
            sprites.draw(c, backing, 0f, 1233f)
        }
        group(0f, track) {
            c.clipRect(0f, 0f, 412f, field.height - track)
            c.scale(412f / 720, (field.height - track) / 367)
            sprites.draw(c, backing, 0f, 1233f)
        }
        group(206f, 154f, 412f / 720) { sprites.draw(c, housing, 360f, 92f) }
    }

    fun cargo(art: Art, value: Int, highlight: Boolean) = with(art) {
        sprites.draw(c, pod, 138f, 150f)
        if (highlight) c.drawRoundRect(-51f, -41f, 51f, 45f, 26f, 26f, brush(recovered, 6f))
        label(value.toString().replace('-', '−'), 0f, -2f, 77f, ICE, 88f)
    }

    fun recoveryNet(art: Art, lit: Boolean) = with(art) {
        sprites.draw(c, net, 152f, 24f)
        if (lit) {
            mirror(0f) { stationLamp(89.5f, -2.5f, 17f, recovered) }
            stationLamp(0f, 93.5f, 56f, recovered)
        }
    }

    fun crash(art: Art, lane: Int, progress: Float) = with(art) {
        val scale = .84f + progress * .24f
        c.scale(if (lane == 1) -scale else scale, scale * (.91f + lane * .09f))
        sprites.draw(c, burst, 218f, 264f)
    }
}
