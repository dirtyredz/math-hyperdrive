package com.dirtyredz.astromath.cockpit

import android.graphics.LinearGradient
import android.graphics.Shader
import com.dirtyredz.astromath.cockpit.jump.Jump
import com.dirtyredz.astromath.game.RunEngine

private val aqua by lazy { LinearGradient(0f, -14f, 0f, 16f, MINT, BLUE, Shader.TileMode.CLAMP) }

internal val CockpitEngine.impact get() =
    (phase == Phase.RETRY || phase == Phase.REVEAL || phase == Phase.GAME_OVER) &&
        age < CockpitEngine.IMPACT_MS

internal fun CockpitEngine.status() = when {
    phase == Phase.AIM -> "${run.index + 1} / ${RunEngine.QUESTION_COUNT}   •   ${(deadline - age + 999) / 1000} s"
    phase == Phase.MISS -> "SHOT MISSED"
    impact -> "SHIELD HIT"
    teaching -> "LET’S SOLVE IT"
    phase == Phase.GAME_OVER -> "SHIELDS DOWN"
    phase == Phase.JUMP || phase == Phase.ARRIVAL -> "NEXT QUESTION"
    chain() == Chain.CLEAR -> "ALL CLEAR!"
    else -> "SUM PATROL"
}

internal fun Art.statusStrip(f: CockpitEngine) {
    box(78f, 16f, 256f, 45f, 20f, INK, TRIM, 2f)
    val aim = f.phase == Phase.AIM
    val alert = f.phase == Phase.MISS || f.impact || f.teaching || f.phase == Phase.GAME_OVER
    label(f.status(), 206f, 39f, if (aim) 18f else 16f, if (aim) MINT else if (alert) GOLD else SOFT, 236f)
    box(351f, 16f, 44f, 45f, 14f, INK, TRIM, 2f)
    path("M368 31v15M378 31v15", ICE, 5f)
}

internal fun Art.questionWell(first: String, second: String? = null, solved: Boolean = false) {
    val well = "M23 40L45 24H367L389 40V107L372 125H40L23 107Z"
    path(well, 0xff061531.toInt())
    path(well, INK, 6f)
    path("M31 102V44L48 31H364L381 44V102", TRIM, 2f)
    mirror { path("M14 57V95", MINT, 4f) }
    if (second == null) {
        label(first, 206f, 75f, 42f, if (solved) GOLD else ICE, 326f)
    } else {
        label(first, 206f, 56f, 29f, ICE, 326f)
        label(second, 206f, 94f, 30f, GOLD, 326f)
    }
}

internal fun Art.instruments(score: Int, shields: Int, level: String, impact: Boolean) {
    box(13f, 139f, 386f, 78f, 19f, INK, TRIM, 2f)
    mirror {
        path("M137 150L127 206", TRIM, 2f)
        repeat(5) { i -> group(31f + i * 13, 229f) { path("M0 0l-4 6", INK, 4f) } }
    }
    label("SCORE", 69f, 158f, 13f, SOFT)
    label(score.toString(), 69f, 187f, 30f, GOLD, 98f)
    label(if (impact) "−1 SHIELD" else "SHIELDS", 206f, 156f, 13f, if (impact) CORAL else SOFT, 128f)
    repeat(CockpitEngine.MAX_SHIELDS) { i ->
        group(169f + i * 37, 189f) {
            val shield = "M0 -14L14 -9L12 5L0 16L-12 5L-14 -9Z"
            val edge = if (i < shields) ICE else CORAL
            if (i < shields) path(shield, ICE, shader = aqua)
            path(shield, edge, 2f)
            path("M0 -8V8", edge, 2f)
        }
    }
    label("LEVEL", 339f, 158f, 13f, SOFT)
    label(level, 339f, 187f, 18f, ICE, 98f)
}

internal fun Art.dashboard(f: CockpitEngine, field: Float, level: String, jump: Jump, reduced: Boolean) =
    group(0f, field) {
        val deck = "M-4 -43L91 0H321L416 -43V700H-4Z"
        path(deck, ICE, shader = metal)
        path(deck, INK, 6f)
        mirror {
            path("M0 -33L86 8H206", SOFT, 2f)
            path("M0 -20L75 16", INK, 8f)
            path("M8 -16L47 3", MINT, 3f)
            dot(15f, 13f, 5f, TRIM)
            dot(15f, 13f, 5f, INK, 2f)
        }
        path("M144 8H268", MINT, 4f)
        val question = if (jump.incoming) checkNotNull(f.run.next) else f.run.current
        val solved = f.teaching || f.chain() == Chain.CLEAR || (f.phase == Phase.JUMP && !jump.incoming)
        val answer = if (solved) question.answer.toString() else "?"
        questionWell("${question.prompt} = $answer", solved = solved)
        instruments(f.displayScore, f.shield, level, f.impact)
        val footer = when {
            f.teaching -> "CORRECTION"
            f.phase == Phase.MISS || f.impact -> "IMPACT ALERT"
            reduced -> "MOTION OFF"
            else -> "SUM PATROL"
        }
        label(footer, 206f, 232f, 12f, SOFT)
    }
