package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.drawing.*
import kotlin.math.atan2
import kotlin.math.hypot

private val oreShade by lazy {
    flightGradient(-57f, -56f, 114f, 110f, 0xffdaac, 0xa16989, 0x513558)
}

private fun Art.ore() {
    path("M-57 -8L-38 -42L-8 -56L28 -49L52 -23L57 14L32 45L-2 54L-39 40L-54 22Z", ICE, shader = oreShade)
    path("M-57 -8L-38 -42L-8 -56L28 -49L-6 -42L-33 -28L-49 9Z", 0xffffdebb.toInt())
    path("M-54 22L-21 32L16 32L46 9L52 -23L57 14L32 45L-2 54L-39 40Z", 0xff593456.toInt())
    path("M-39 40L-21 32L-2 54ZM16 32L46 9L32 45Z", 0xff77446a.toInt())
    path("M-47 -13L-23 -34L16 -38L42 -15L41 12L18 30L-21 29L-45 15Z", 0xff633754.toInt())
    dot(-18f, -38f, 7f, 0xff985770.toInt())
    dot(26f, -29f, 5f, 0xff884259.toInt())
    dot(-31f, 28f, 5f, 0xffad6580.toInt())
    dot(7f, 40f, 7f, 0xff462945.toInt())
}

internal fun Art.numbered(dashboardText: DashboardText, pos: Asteroid, number: Int) = group(pos.x, pos.y, pos.scale) {
    group(0f, 0f, angle = pos.tilt) { ore() }
    val text = dashboardText.number(number)
    label(text, 0f, -1f, if (text.length > 2) 31f else 39f, ICE, 75f)
}

private fun Art.streak(x: Float, y: Float, fromX: Float, fromY: Float) {
    c.drawLine(fromX, fromY, x, y, brush(MINT, 10f))
    c.drawLine(fromX, fromY, x, y, brush(ICE, 4f))
}

private fun Art.beam(to: Asteroid, field: Float) {
    val y = to.y + to.scale * 44
    streak(to.x, y, MUZZLE_X, field)
    group(to.x, y, to.scale) {
        path("M0 0L-23 -18L-20 -34L-52 -52M0 0L26 -23L22 -38L52 -60", GOLD, 4f)
        group(0f, 0f, .44f) { burst() }
        dot(0f, 0f, 12f, ICE)
    }
}

private fun Art.fragments(from: Asteroid, to: Asteroid, travel: Float) {
    val dx = to.x - from.x
    val dy = to.y - from.y
    val angle = atan2(dy, dx) * 180f / Math.PI.toFloat()
    group(from.x, from.y, angle = angle) {
        group((hypot(dx, dy) - to.radius * .78f) * travel, 0f, to.scale) {
            path("M-62 0L0 -13V13Z", 0x99ff993d.toInt())
            path("M-48 0H0M-37 -12L-15 -10M-29 13L-15 10", GOLD, 3f)
            group(-35f, 9f, .13f, 35f) { ore() }
            group(-21f, -15f, .17f, 75f) { ore() }
            group(0f, 0f, .32f, 15f) { ore() }
        }
    }
}

private fun Art.explosion(pos: Asteroid, size: Float, angle: Float) =
    group(pos.x, pos.y, size, angle) {
        glow(0f, 0f, 103f, MINT)
        group(0f, 0f, .86f) { burst() }
        repeat(7) { j ->
            group(0f, 0f, angle = j * 51f) {
                group(0f, -55f - j * 7 % 24, .11f + j % 3 * .055f, j * 70f) { ore() }
            }
        }
        val flash = "M-48 3L-19 -12L-28 -37L-4 -25L16 -49L18 -21L43 -15L24 4L43 31L11 21L-10 46L-17 20L-43 25L-26 8Z"
        path(flash, ORANGE)
        path(flash, GOLD, 4f)
        dot(0f, 0f, 18f, ICE)
    }

internal fun Art.asteroids(dashboardText: DashboardText, f: CockpitEngine, view: FlightGeometry, reduced: Boolean, chain: Chain?) {
    fun position(i: Int) = view.project(i, f.approach, reduced)
    for (i in 0..2) {
        if (chain == Chain.CLEAR || (chain == Chain.SPLIT && i == f.fired)) continue
        numbered(dashboardText, position(i), f.run.current.choices[i])
    }
    if (chain == null) return
    val source = position(f.fired)
    if (chain == Chain.BEAM) {
        beam(source, view.field)
        return
    }
    val progress = chain.progress(f, reduced)
    repeat(2) { branch ->
        val i = fragmentTarget(f.fired, branch)
        val dest = position(i)
        fragments(source, dest, if (chain == Chain.CLEAR) 1f else progress)
        if (chain == Chain.CLEAR) explosion(dest, dest.scale * (.72f + .36f * progress), i * 20f)
    }
    explosion(source, if (chain == Chain.SPLIT) .55f else source.scale, 0f)
}

private fun Art.missedShot(bolt: Bolt) {
    streak(bolt.x, bolt.y, bolt.tailX, bolt.tailY)
    glow(bolt.x, bolt.y, 26f, MINT)
    dot(bolt.x, bolt.y, 7f, ICE)
}

internal fun Art.shieldHit(dashboardText: DashboardText, f: CockpitEngine, view: FlightGeometry, reduced: Boolean) {
    val impact = f.impact
    val miss = Miss(f.age, reduced, f.missKind)
    val travel = if (impact) 1f else miss.travel
    // A miss passes behind the rocks, so the bolt is drawn before any of them.
    if (!impact) miss.bolt(view, f.fired, f.approach)?.let { missedShot(it) }
    if (impact) for (i in 0..2) {
        val end = view.closing(i, f.approach, reduced, travel)
        group(end.x, end.y, 1.4f) { flightBurst(CORAL, 1f) }
    }
    for (i in 0..2) {
        numbered(dashboardText, view.closing(i, f.approach, reduced, travel), f.run.current.choices[i])
    }
    if (impact) group(MUZZLE_X, view.field) {
        val arc = "M-198 4Q0 -86 198 4"
        path(arc, MINT, 9f)
        path(arc, ICE, 3f)
    }
}

private fun Art.burst() {
    repeat(21) {
        group(0f, 0f, .6f + it * 37 % 65 / 100f, it * 17f) {
            path("M-4 -37L0 -100L4 -39Z", if (it % 2 == 0) GOLD else ICE)
            box(7f, -78f, 6f, 11f, 1f, GOLD)
        }
    }
}
