package com.dirtyredz.astromath.catching

import android.graphics.Path
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import com.dirtyredz.astromath.R
import com.dirtyredz.astromath.drawing.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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

// A wrong pod eases from its drop lane [from] into the net; t = 0 matches the last drop frame.
internal fun landingX(from: Float, seat: Float, t: Float) = seat + (from - seat) * (1 - t) * (1 - t)

internal class CargoArt(private val sprites: StationSprites) {
    private val backing = sprites.load(R.drawable.catch_backing)
    private val housing = sprites.load(R.drawable.catch_housing)
    private val pod = sprites.load(R.drawable.catch_pod)
    private val net = sprites.load(R.drawable.catch_net)
    private val burst = sprites.load(R.drawable.catch_burst)
    private val left = shell(-130f)
    private val right = shell(130f)

    private fun shell(edge: Float) = Path().apply {
        moveTo(0f, -150f)
        lineTo(-11f, -75f)
        lineTo(12f, -48f)
        lineTo(-9f, -14f)
        lineTo(8f, 6f)
        lineTo(-12f, 28f)
        lineTo(4f, 61f)
        lineTo(0f, 90f)
        lineTo(edge, 90f)
        lineTo(edge, -150f)
        close()
    }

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

    fun cargo(art: Art, value: Int, highlight: Boolean) =
        numberedPod(art, value, if (highlight) recovered else null)

    private fun numberedPod(art: Art, value: Int, edge: Int?) = with(art) {
        sprites.draw(c, pod, 138f, 150f)
        if (edge != null) c.drawRoundRect(-51f, -41f, 51f, 45f, 26f, 26f, brush(edge, 6f))
        label(value.toString().replace('-', '−'), 0f, -2f, 77f, ICE, 88f)
    }

    fun wrongPod(art: Art, value: Int, game: CatchEngine, from: Float, seat: Float) = with(art) {
        when (game.impact) {
            CatchImpact.LAND -> {
                val t = game.landProgress
                val y = -23f - 38f * (1 - t) * (1 - t) + 6f * sin(PI * t).toFloat()
                val x = (landingX(from, seat, t) - seat) / CARGO_SCALE
                group(x, y) { cargo(this, value, false) }
            }
            CatchImpact.MARK -> {
                group(0f, -23f) { numberedPod(this, value, 0xffff5264.toInt()) }
                group(0f, -218f, 1f + .13f * sin(PI * game.popProgress).toFloat()) {
                    box(-44f, -44f, 88f, 88f, 44f, 0xffff5866.toInt(), ICE, 5f, 0xffc21843.toInt())
                    path("M-17 -17L17 17M-17 17L17 -17", ICE, 12f)
                }
            }
            CatchImpact.BREAK -> split(this, seat, game.breakProgress)
            else -> Unit
        }
    }

    private fun split(art: Art, seat: Float, t: Float) = with(art) {
        val room = minOf(seat, 412f - seat) / CARGO_SCALE
        group(0f, -15f, minOf(.48f + t * .65f, room / 218f)) {
            sprites.draw(c, burst, 218f, 264f, 1f - ((t - .28f) / .65f).coerceIn(0f, 1f))
        }
        val opacity = 1f - ((t - .45f) / .45f).coerceIn(0f, 1f)
        if (opacity == 0f) return@with
        val angle = t * 1.65f
        // Fit the rotating outer corner and its travel inside the nearer screen edge.
        val extent = 185f * t + 130f * cos(angle) + 150f * sin(angle)
        val scale = minOf(1f, room / extent)
        for (side in -1..1 step 2) {
            group(side * 185f * t * scale, -23f - 390f * t + 570f * t * t,
                scale, side * Math.toDegrees(angle.toDouble()).toFloat()) {
                c.clipPath(if (side < 0) left else right)
                sprites.draw(c, pod, 138f, 150f, opacity)
            }
        }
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
