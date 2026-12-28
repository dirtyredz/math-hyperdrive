package com.dirtyredz.astromath.cockpit.jump

import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.cockpit.*
import kotlin.math.atan2

internal fun Art.rush(view: FlightGeometry, jump: Jump) {
    if (jump.rush <= 0f) return
    group(206f, view.focus, .36f + jump.travel) {
        repeat(90) { i ->
            group(0f, 0f, angle = i * 137.5f) {
                val y = 45f + i * 53 % 230
                val color = if (i % 4 == 0) ICE else 0x84acfaff.toInt()
                c.drawLine(0f, y, 0f, y + 18 + i % 8 * 11, brush(faded(color, jump.rush), 1f + i % 3 * .6f))
            }
        }
    }
}

internal fun Art.jumpField(dashboardText: DashboardText, f: CockpitEngine, view: FlightGeometry, jump: Jump) {
    if (f.success != null && jump.flash > 0f) {
        group(206f, view.focus, 1 + jump.travel * 2) {
            c.translate(-206f, -view.focus)
            repeat(3) { i ->
                val pos = view.project(i, f.approach, false)
                group(pos.x, pos.y, .65f * pos.scale) { flightBurst(GOLD, jump.flash) }
            }
        }
    }
    if (jump.incoming) arriving(dashboardText, view, checkNotNull(f.run.next).choices, jump)
}

internal fun Art.arriving(dashboardText: DashboardText, view: FlightGeometry, choices: List<Int>, pose: Jump) {
    if (pose.scale <= 0f) return
    repeat(3) { i ->
        val pos = view.incoming(i, pose.scale)
        val angle = atan2(206f - pos.x, pos.y - view.focus) * 180f / Math.PI.toFloat()
        group(pos.x, pos.y, pos.scale, angle) {
            path("M-30 0L0 -122L30 0Z", faded(0x8cffe3b9.toInt(), pose.trails))
            path("M-14 0L0 -136", faded(ICE, pose.trails), 3f)
        }
        numbered(dashboardText, pos, choices[i])
    }
}
