package com.dirtyredz.astromath.shop

import android.graphics.LinearGradient
import android.graphics.Shader
import com.dirtyredz.astromath.cockpit.*

fun Art.sidekick(item: Sidekick, face: TempoFace = TempoFace.SMILE) {
    when (item) {
        Sidekick.TEMPO -> tempo(face)
        Sidekick.RIPPLE -> ripple()
        Sidekick.PURL -> purl()
        Sidekick.FIZZ -> fizz()
        Sidekick.BUD -> bud()
        Sidekick.PRISM -> prism()
        Sidekick.NIMBUS -> nimbus()
    }
    if (item != Sidekick.TEMPO && face == TempoFace.HEARTS) {
        path("M0 -51L-7 -58C-14 -66 -4 -71 0 -65C4 -71 14 -66 7 -58Z", HOT)
    }
}

private inline fun Art.pair(draw: Art.() -> Unit) {
    draw()
    group(0f, 0f) {
        c.scale(-1f, 1f)
        draw()
    }
}

private fun gradient(y: Float, end: Float, top: Int, bottom: Int) =
    LinearGradient(0f, y, 0f, end, top, bottom, Shader.TileMode.CLAMP)

private val sea by lazy { gradient(-32f, 27f, MINT, BLUE) }
private val belly by lazy { gradient(2f, 27f, ICE, 0xff86bcff.toInt()) }
private val rose by lazy { gradient(-24f, 30f, 0xfffc95ed.toInt(), 0xff4832b4.toInt()) }
private val ears by lazy { gradient(-46f, -8f, 0xfffc95ed.toInt(), 0xff4832b4.toInt()) }
private val sun by lazy { gradient(-18f, 35f, 0xfffff99d.toInt(), 0xffff961a.toInt()) }
private val bolt by lazy { gradient(9f, 48f, 0xfffff99d.toInt(), 0xffff961a.toInt()) }
private val pot by lazy { gradient(0f, 34f, 0xffffb235.toInt(), ORANGE) }

private fun Art.shape(data: String, color: Int = ICE, shader: Shader? = null) {
    path(data, color, shader = shader)
    path(data, INK, 2.6f)
}

private fun Art.eyes(x: Float, y: Float, r: Float = 6f) = pair {
    dot(x, y, r, INK)
    dot(x - 1, y - 2, r * .4f, ICE)
    dot(x + 2, y + 2, r * .18f, MINT)
}

private fun Art.grin(y: Float, scale: Float = 1f) = group(0f, y, scale) {
    shape("M-6 0Q0 2 6 0Q5 9 0 9T-6 0", HOT)
}

private fun Art.cheeks() = pair { path("M19 8h5", 0xffff829b.toInt(), 4f) }

private fun Art.spark(x: Float, y: Float, scale: Float, color: Int = ICE) = group(x, y, scale) {
    path("M0 -9Q1 -1 8 0Q1 1 0 9Q-1 1 -8 0Q-1 -1 0 -9", color)
}

private fun Art.ripple() {
    val tail = "M-2 17C3 52 41 39 38 17"
    path(tail, INK, 6f)
    path(tail, MINT, 2f)
    spark(38f, 17f, 1f, GOLD)
    shape("M0 -23C23 -24 34 -10 49 -32Q50 -3 29 11L7 27H-7L-29 11Q-50 -3 -49 -32C-34 -10 -23 -24 0 -23",
        shader = sea)
    pair {
        path("M26 -11Q34 -6 45 -21Q39 -6 30 -4Z", 0xff3071dc.toInt())
        dot(29f, 0f, 2f, MINT)
        dot(35f, -5f, 1.5f, ICE)
    }
    path("M-30 7Q0 -3 30 7Q0 47 -30 7", ICE, shader = belly)
    eyes(15f, -2f)
    grin(6f)
    spark(0f, -14f, .8f)
}

private fun Art.purl() {
    pair {
        shape("M7 -8C1 -50 29 -58 25 -31L21 -9Z", shader = ears)
        path("M15 -19L19 -35", 0xffffd5f8.toInt(), 5f)
        dot(16f, 33f, 11f, 0xffbb86ff.toInt())
        dot(16f, 33f, 11f, INK, 3f)
    }
    shape("M-34 6C-34 -34 34 -34 34 6Q34 33 0 30Q-34 33 -34 6", shader = rose)
    pair {
        path("M4 -14l4 3 4 -4M21 -6l4 3 2 -4", 0xffffcffb.toInt(), 2f)
        dot(16f, 3f, 6f, INK)
        dot(14f, 1f, 2f, ICE)
        dot(18f, 5f, 1f, MINT)
    }
    dot(0f, 13f, 9f, ICE)
    path("M-3 11h6l-3 3Z M0 14v3", INK, 2f)
    shape("M15 -24Q32 -38 32 -23T15 -20Q-1 -7 0 -22T15 -24", MINT)
    dot(15f, -22f, 5f, GOLD)
    dot(15f, -22f, 5f, INK, 2f)
}

private fun Art.fizz() {
    val pink = 0xffffafde.toInt()
    group(0f, 0f, angle = -26f) { c.drawOval(-51f, -12f, 51f, 12f, brush(pink, 4f)) }
    dot(0f, 0f, 34f, 0xff4147c9.toInt())
    dot(0f, 0f, 34f, INK, 3f)
    glow(0f, 0f, 31f, 0xff00ebff.toInt())
    dot(0f, 0f, 31f, MINT, 2f)
    path("M-24 -11Q-19 -23 -7 -25M3 -26l4 1", ICE, 4f)
    eyes(14f, -3f, 7f)
    cheeks()
    grin(1f)
    group(0f, 0f, angle = -26f) {
        c.drawArc(-51f, -12f, 51f, 12f, 0f, 180f, false, brush(pink, 4f))
    }
    box(30f, -21f, 18f, 18f, 9f, 0xfffff99d.toInt(), INK, 2f, 0xffff961a.toInt())
    spark(-29f, 27f, 1.1f)
    spark(31f, -31f, .7f)
}

private fun Art.bud() {
    shape("M0 -6Q-36 -4 -40 -33Q-5 -39 0 -6", 0xff75cb40.toInt())
    shape("M-1 -4Q-4 -41 34 -42Q37 -9 -1 -4", 0xffc5f757.toInt())
    path("M-27 -26L0 -7L23 -33", 0xff378357.toInt(), 3f)
    pair {
        shape("M22 10Q48 -8 41 8Q35 21 22 22Z", 0xff97ed67.toInt())
        dot(14f, 33f, 9f, 0xff733651.toInt())
        dot(14f, 33f, 9f, INK, 2f)
    }
    shape("M-29 0H29L24 27Q0 42 -24 27Z", shader = pot)
    box(-33f, -9f, 66f, 13f, 5f, 0xffffac64.toInt(), INK)
    path("M-24 -3h12", ICE, 3f)
    eyes(13f, 14f, 4.8f)
    grin(15f, .8f)
    repeat(5) {
        group(-17f, -21f, angle = 72f * it) {
            dot(0f, -6f, 5f, 0xffff87b8.toInt())
            dot(0f, -6f, 5f, INK, 1.5f)
        }
    }
    dot(-17f, -21f, 5f, GOLD)
}

private fun Art.prism() {
    shape("M-4 25L-42 41L-31 13L-46 -29L-15 -16L-6 -42L13 -18L41 -26L28 0L48 10L25 15L2 35Z",
        0xfffa60a2.toInt())
    path("M-46 -29L-7 9L-31 13Z M-6 -42L-15 -16L13 -18Z M-4 25L-42 41L-11 15Z", 0xffffbac9.toInt())
    shape("M-12 12L-15 -16L13 -18L28 0L25 15L2 35Z", shader = sun)
    path("M-12 12L25 15L2 35Z", 0xffff8749.toInt())
    path("M13 -18L41 -26L28 0Z", ICE)
    shape("M28 0L48 10L25 15Z", shader = pot)
    dot(14f, -2f, 6f, INK)
    dot(13f, -4f, 2f, ICE)
    shape("M-10 22L-46 -29L-15 -16L3 6Z", shader = rose)
    path("M-46 -29L3 6L-15 -16Z", ICE)
}

private fun Art.nimbus() {
    shape("M-6 11L-18 36L-3 33L-9 48L19 23L6 25L16 9Z", shader = bolt)
    shape("M-26 22C-53 21 -51 -10 -30 -10Q-30 -29 -14 -25C-4 -49 28 -35 25 -14C52 -15 53 23 27 22Q15 32 3 21Q-15 34 -26 22",
        shader = tempoShell)
    path("M-6 -22Q1 -32 10 -26", ICE, 4f)
    pair {
        path("M9 -1Q15 -13 21 -1", INK, 4f)
        spark(32f, 32f, .65f, MINT)
    }
    cheeks()
    grin(2f, 1.2f)
}

private val tempoShell by lazy {
    LinearGradient(0f, -32f, 0f, 30f, ICE, 0xff86bcff.toInt(), Shader.TileMode.CLAMP)
}

enum class TempoFace { SMILE, BLINK, HEARTS }

private fun Art.tempo(face: TempoFace) {
    pair {
        val fin = "M20 -1L39 -36L43 -14L29 7Z"
        path(fin, HOT)
        path(fin, INK, 2.6f)
        box(29f, -11f, 14f, 33f, 6f, MINT, INK, 3f, BLUE)
        path("M36 -4v11", ICE, 3f)
    }
    val shell = "M-32 5Q-31 -32 0 -32Q31 -32 32 5V13L19 30H-19L-32 13Z"
    path(shell, ICE, shader = tempoShell)
    path(shell, INK, 2.6f)
    box(-28f, -12f, 56f, 34f, 13f, INK)
    when (face) {
        TempoFace.SMILE -> path("M-20 4l6 -6 6 6M8 4l6 -6 6 6", MINT, 4f)
        TempoFace.BLINK -> path("M-20 2h12M8 2h12", MINT, 4f)
        TempoFace.HEARTS -> repeat(2) { i ->
            group(i * 26f - 13, 0f) {
                path("M0 8L-6 2C-12 -5 -4 -10 0 -5C4 -10 12 -5 6 2Z", HOT)
            }
        }
    }
    path("M-4 12Q0 17 4 12", HOT, 3f)
    path("M-8 -21h16", HOT, 5f)
    path("M-27 32h3M-16 37h7M9 37h7M24 32h3", MINT, 3f)
    path("M0 37v6", GOLD, 3f)
}
