package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.cockpit.jump.*
import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.learning.correction
import com.dirtyredz.astromath.shop.Sidekick
import com.dirtyredz.astromath.shop.sidekick

internal fun Art.flightSidekick(item: Sidekick) {
    glow(44f, 46f, 44f, BLUE)
    group(44f, 46f, .59f) { sidekick(item) }
}

internal fun Art.flightView(cache: FlightRenderCache, f: CockpitEngine, reduced: Boolean, view: FlightGeometry, level: Int,
                            companion: Sidekick) {
    flightScene(cache, f, reduced, view, level)
    flightSidekick(companion)
}

private fun Art.flightScene(cache: FlightRenderCache, f: CockpitEngine, reduced: Boolean, view: FlightGeometry, level: Int) {
    if (f.phase == Phase.DONE) return
    val jump = f.jump(reduced)
    flightSpace(view, f.run.index, jump, f.skyDrift(reduced))
    windowFrame(cache.window(view.deckY))
    when (f.phase) {
        Phase.ARRIVAL -> if (!reduced) arriving(cache.text, view, f.run.current.choices, arrival(f.arrivalDrawAge))
        Phase.AIM, Phase.HIT, Phase.CORRECTED -> asteroids(cache.text, f, view, reduced, f.chain())
        Phase.JUMP -> if (!reduced) jumpField(cache.text, f, view, jump)
        Phase.MISS -> shieldHit(cache.text, f, view, reduced)
        Phase.RETRY, Phase.REVEAL -> {
            if (f.impact) shieldHit(cache.text, f, view, reduced)
            else correction(view.card, f.run.current, f.run.wrong, f.phase == Phase.REVEAL,
                if (reduced) 1f else ((f.age - CockpitEngine.IMPACT_MS) / 630f).coerceAtMost(1f))
        }
        Phase.GAME_OVER -> {
            if (f.impact) shieldHit(cache.text, f, view, reduced)
            group(206f, minOf(view.focus, view.field - 245f)) {
                box(-161f, -62f, 322f, 124f, 22f, INK, HOT, 4f)
                label("Shields down!", 0f, -20f, 38f, GOLD, 292f)
                label("Restarting Sum Patrol", 0f, 28f, 22f, ICE)
            }
        }
        Phase.DONE -> return
    }
    if (f.success == Attempt.FIRST && (f.phase == Phase.JUMP || f.chain() == Chain.CLEAR) && !jump.incoming) {
        label("+${RunEngine.HIT_POINTS}", 206f, view.field * .56f, 40f, GOLD, outline = true)
    }
    statusStrip(cache.text, f)
    dashboard(cache.text, f, view, level, jump)
}
