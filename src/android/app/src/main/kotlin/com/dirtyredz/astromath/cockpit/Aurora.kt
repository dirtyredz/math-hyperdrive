package com.dirtyredz.astromath.cockpit

import android.graphics.LinearGradient
import android.graphics.Shader

internal const val NAVY = -0xf7eccf
internal const val AURORA = -0x9d0014

// SVG gradients run vertically from the top to the bottom of each shape.
private class Finish(vararg rgb: Int) {
    private val colors = rgb.map { it or -0x1000000 }.toIntArray()
    private class Band(val y: Float, val height: Float, val shader: Shader)
    private val bands = ArrayList<Band>()

    operator fun invoke(y: Float, height: Float): Shader {
        for (i in bands.indices) {
            val band = bands[i]
            if (band.y == y && band.height == height) return band.shader
        }
        return create(y, height).also { bands.add(Band(y, height, it)) }
    }

    fun create(y: Float, height: Float) =
        LinearGradient(0f, y, 0f, y + height, colors, null, Shader.TileMode.CLAMP)
}

private val enamel = Finish(0xecfaff, 0x9ebfff, 0x587ad3, 0x364f9d, 0x213265)
private val cap = Finish(0xf1fbff, 0xc5e2ff, 0x89acf6, 0x476abf)
private val body = Finish(0x879fec, 0x4d69c0, 0x344b97, 0x18285a)
private val well = Finish(0x060d32, 0x182965, 0x0c1741)
private val edge = Finish(0x040c22, 0x243152, 0x95aecb)
private val cell = Finish(0xe3ffff, 0x57ffea, 0x14cde7, 0x0a8fce)

private fun Art.panel(x: Float, y: Float, w: Float, h: Float, r: Float, finish: Finish) {
    c.drawRoundRect(x, y, x + w, y + h, r, r, brush(ICE, shader = finish(y, h)))
}

private inline fun Art.lift(draw: Art.() -> Unit) {
    val paint = brush(ICE)
    paint.setShadowLayer(5f, 0f, 6f, 0xbf000923.toInt())
    draw()
    paint.clearShadowLayer()
}

private fun Art.lit(data: String, stroke: Float = 0f) {
    val paint = brush(AURORA)
    paint.setShadowLayer(3f, 0f, 0f, faded(AURORA, .6f))
    path(data, AURORA, stroke)
    paint.clearShadowLayer()
}

internal class WindowFrame(val y: Float) {
    val rail = "M-6 ${y + 20}V-10H206V25H113Q47 25 24 93Q13 125 13 170V${y - 173}" +
        "Q13 ${y - 107} 85 ${y + 53}H-6Z"
    val highlight = "M102 20Q10 31 9 159V${y - 173}Q9 ${y - 103} 73 ${y + 44}"
    val shell = body.create(-10f, y + 63)
    val trim = cap.create(20f, y + 24)
}

internal fun Art.windowFrame(y: Float) {
    val frame = window?.takeIf { it.y == y } ?: WindowFrame(y).also { window = it }
    mirror {
        path(frame.rail, ICE, shader = frame.shell)
        path(frame.rail, NAVY, 6f)
        path(frame.highlight, ICE, 4f, frame.trim)
        path("M9 93Q25 32 76 20", AURORA, 3f)
        group(0f, y) {
            val brace = "M0 -132Q9 -83 83 38L45 91L0 -1Z"
            path(brace, ICE, shader = enamel(-132f, 223f))
            path(brace, NAVY, 3f)
            path("M1 -96L55 19", NAVY, 10f)
            lit("M6 -85L39 -15", 3f)
        }
    }
}

internal fun Art.statusHousing() {
    lift { panel(93f, -26f, 226f, 85f, 29f, enamel) }
    box(99f, -17f, 214f, 69f, 24f, NAVY)
    panel(104f, -13f, 204f, 61f, 20f, well)
    c.drawRoundRect(104f, -13f, 308f, 48f, 20f, 20f, brush(0x668ec6ff, 1f))
    panel(352f, 7f, 46f, 46f, 15f, enamel)
    c.drawRoundRect(352f, 7f, 398f, 53f, 15f, 15f, brush(NAVY, 2f))
    box(356f, 10f, 38f, 37f, 12f, NAVY)
    path("M370 21v15M380 21v15", ICE, 5f)
}

private fun Art.dial() = group(39f, 270f) {
    c.skew(-.08f, .34f)
    c.drawCircle(0f, 0f, 34f, brush(ICE, shader = edge(-34f, 68f)))
    dot(0f, 0f, 31f, NAVY)
    c.drawCircle(0f, 0f, 26f, brush(ICE, shader = well(-26f, 52f)))
    dot(0f, 0f, 26f, AURORA, 1f)
    repeat(12) { i ->
        group(0f, 0f, angle = i * 30f) { path("M0 -21v3", 0xffd0edff.toInt(), 1.5f) }
    }
    path("M-18 0H-7L0 6L7 0H18", AURORA, 2f)
    dot(0f, -4f, 3f, ICE)
}

private val vents = Array(3) { "M0 ${312 + 11 * it}l72 23" }
private val slats = Array(5) { "M102 ${255 + it * 9}h${57 + it * 3}" }
private val slots = Array(3) { "M${98 - it * 5} ${322 + it * 10}h69" }

internal fun Art.wings(shields: Int) {
    path("M0 64L104 31H308L412 64V350H0Z", NAVY)
    mirror {
        val shell = "M-4 43L112 97L111 365H-4Z"
        path(shell, ICE, shader = body(43f, 322f))
        path(shell, NAVY, 4f)
        val rim = "M-6 170L118 231L94 360H-6Z"
        path(rim, ICE, shader = enamel(170f, 190f))
        path(rim, NAVY, 3f)
        path("M-5 191L106 239L84 360H-5Z", ICE, shader = body(191f, 169f))
        dial()
        for (vent in vents) path(vent, NAVY, 6f)
        val shoulder = "M13 64Q14 47 33 28Q47 11 65 23L98 60L89 200L56 230Q13 224 12 206Z"
        path(shoulder, ICE, shader = body(18f, 212f))
        path(shoulder, NAVY, 2f)
        path("M15 57L38 29Q49 16 65 26L87 54L76 86Z", ICE, shader = cap(21f, 65f))
    }
    lift { panel(9f, 48f, 66f, 181f, 26f, enamel) }
    panel(12f, 51f, 60f, 171f, 24f, body)
    panel(17f, 57f, 50f, 158f, 22f, edge)
    box(19f, 59f, 46f, 153f, 21f, NAVY)
    group(42f, 85f, 1.25f) {
        val shield = "M0 -11L10 -8V0Q9 7 0 12Q-9 7 -10 0V-8Z"
        path(shield, ICE, shader = cell(-11f, 23f))
        path(shield, ICE, 1.5f)
        path("M0 -8V8Q7 3 7 -1V-6Z", 0x77126ba3)
    }
    repeat(CockpitEngine.MAX_SHIELDS) { i ->
        group(42f, 121f + i * 32) {
            box(-17f, -14f, 34f, 28f, 8f, 0xff050c23.toInt(), 0xff526597.toInt(), 1f)
            if (i >= CockpitEngine.MAX_SHIELDS - shields) {
                val paint = brush(ICE)
                paint.setShadowLayer(3f, 0f, 0f, faded(AURORA, .6f))
                panel(-14f, -11f, 28f, 22f, 6f, cell)
                paint.clearShadowLayer()
                path("M-9 -7H9", 0xaaffffff.toInt(), 2f)
            } else box(-14f, -11f, 28f, 22f, 6f, 0xff273554.toInt())
        }
    }
}

internal fun Art.counterHousing() {
    lift { panel(339f, 48f, 72f, 181f, 26f, enamel) }
    panel(342f, 51f, 66f, 171f, 24f, body)
    panel(344f, 57f, 62f, 158f, 22f, edge)
    box(346f, 59f, 58f, 153f, 21f, NAVY)
    path("M354 135h42", 0x66a4ddff, 1.5f)
}

internal fun Art.raisedDisplay() = group(0f, -87f) {
    val hood = "M74 81L101 31Q107 18 132 18H280Q305 18 311 31L338 81V332H74Z"
    lift { path(hood, ICE, shader = cap(18f, 314f)) }
    path(hood, NAVY, 2f)
    path("M99 53L117 28H295L313 53Z", NAVY)
    lit("M146 35H266", 4f)
    panel(73f, 44f, 266f, 285f, 42f, enamel)
    panel(76f, 50f, 260f, 272f, 40f, body)
    panel(83f, 59f, 246f, 162f, 34f, edge)
    panel(87f, 63f, 238f, 153f, 30f, well)
    c.drawRoundRect(87f, 63f, 325f, 216f, 30f, 30f, brush(AURORA, 1.3f))
    path("M100 91Q100 70 123 70H294Q310 70 312 82Z", 0x0dffffff)
    lit("M147 247H265", 3f)
}

internal fun Art.grille() {
    val surround = "M74 186L106 213H306L338 186V333H74Z"
    lift { path(surround, ICE, shader = body(186f, 147f)) }
    path(surround, NAVY, 3f)
    path("M74 186L106 213H306L338 186L312 235H100Z", ICE, shader = enamel(186f, 49f))
    panel(87f, 242f, 238f, 62f, 22f, edge)
    box(90f, 245f, 232f, 56f, 19f, NAVY)
    mirror {
        for (slat in slats) path(slat, 0xff6785cc.toInt(), 4f)
    }
    val badge = "M151 242H261L238 306H174Z"
    path(badge, ICE, shader = enamel(242f, 64f))
    path(badge, NAVY, 3f)
    path("M163 249H249L231 298H181Z", ICE, shader = well(249f, 49f))
    lit("M206 255L211 268L226 273L211 278L206 292L201 278L186 273L201 268Z")
    lift {
        path("M58 360L80 321Q85 310 107 310H305Q327 310 332 321L354 360Z",
            ICE, shader = enamel(310f, 50f))
    }
    mirror { for (slot in slots) path(slot, NAVY, 5f) }
    path("M164 311H248L235 355H177Z", ICE, shader = body(311f, 44f))
    lit("M206 318L225 340L206 332L187 340Z")
}
