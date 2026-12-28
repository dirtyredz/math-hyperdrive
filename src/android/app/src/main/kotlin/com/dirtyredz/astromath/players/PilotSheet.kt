package com.dirtyredz.astromath.players

import android.graphics.Paint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.hub.city
import com.dirtyredz.astromath.game.RankCatalog

@Composable
fun PilotSheet(title: String, description: String = title, bodyHeight: Float = 570f,
               content: @Composable BoxWithConstraintsScope.(Float) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val height = 412f * maxHeight.value / maxWidth.value
        val top = (height - bodyHeight) / 2
        Illustration(Modifier.fillMaxSize().semantics { contentDescription = description }, height) {
            sky()
            group(0f, height - 915f) { city() }
            label("Math Hyperdrive", 206f, top - 6, 17f, MINT, outline = true)
            label(title, 206f, top + 32, 32f, GOLD, outline = true)
        }
        content(top)
    }
}

fun BoxWithConstraintsScope.place(x: Float, y: Float, w: Float, h: Float): Modifier {
    val unit = maxWidth / 412f
    return Modifier.offset(unit * x, unit * y).size(unit * w, unit * h)
}

@Composable
fun BoxWithConstraintsScope.PilotButton(y: Float, text: String, x: Float = 24f, w: Float = 364f,
                                      primary: Boolean = false, on: Boolean = false,
                                      enabled: Boolean = true, description: String = text, detail: String? = null,
                                      action: () -> Unit) {
    val unit = maxWidth / 412f
    val h = maxOf(48.dp, unit * 57)
    val lit = primary || on
    Illustration(Modifier.offset(unit * x, unit * (y + 28.5f) - h / 2)
        .size(unit * w, h).semantics { contentDescription = description }
        .clickable(enabled = enabled, role = Role.Button, onClick = action), 57f, w) {
        box(0f, 5f, w, 57f, 15f, INK, INK)
        box(0f, 0f, w, 57f, 15f, if (primary) 0xfffff99d.toInt() else if (on) MINT else GLASS,
            if (lit) ICE else STEEL, 2f, if (primary) 0xffff961a.toInt() else if (on) BLUE else INK)
        c.drawLine(16f, 4f, w - 16, 4f, brush(0x50ffffff, 3f))
        label(text, w / 2, if (detail == null) 28f else 16f, if (primary) 21f else 17f, if (lit) INK else ICE, w - 16)
        if (detail != null) label(detail, w / 2, 42f, 16f, GOLD, w - 16)
        if (!enabled) box(0f, 0f, w, 57f, 15f, 0x66080e32)
    }
}

fun Art.panel(y: Float, h: Float, edge: Int = STEEL) =
    box(22f, y, 368f, h, 22f, GLASS, edge, 2f, INK)

fun Art.identity(picture: Picture, name: String, detail: String, tag: String, active: Boolean) {
    panel(0f, 90f, if (active) MINT else STEEL)
    badge(picture, 70f, 45f)
    label(name, 118f, 32f, 25f, ICE, 138f, Paint.Align.LEFT)
    label(detail, 118f, 61f, 16f, SOFT, 139f, Paint.Align.LEFT)
    label(tag, 368f, 46f, 19f, if (active) MINT else GOLD, 104f, Paint.Align.RIGHT)
}

@Composable
fun BoxWithConstraintsScope.ActivePilot(y: Float, player: Player, name: String, tag: String, detail: String, action: () -> Unit) {
    Illustration(place(0f, y, 412f, 90f).semantics {
        contentDescription = "$name, ${player.picture.title}, ${player.gradeLabel}, ${player.rank.title}, $tag"
    }.clickable(role = Role.Button, onClick = action), 90f) {
        identity(player.picture, name, detail, tag, true)
    }
}

fun Art.badge(picture: Picture, x: Float, y: Float, scale: Float = 1f) = group(x, y, scale) {
    val rim = when (picture) {
        Picture.SUN -> GOLD
        Picture.MOON -> 0xffcfacff.toInt()
        Picture.SHIP -> MINT
        Picture.ROCK -> 0xfffc95ed.toInt()
        Picture.BOLT -> HOT
        Picture.ORBIT -> 0xff88ceff.toInt()
    }
    dot(0f, 0f, 31f, INK)
    dot(0f, 0f, 31f, rim, 3f)
    when (picture) {
        Picture.SUN -> {
            repeat(8) { group(0f, 0f, angle = it * 45f) { path("M-5 -16L0 -26L5 -16Z", GOLD) } }
            box(-14f, -14f, 28f, 28f, 14f, GOLD, bottom = ORANGE)
            dot(-5f, -2f, 2f, INK)
            dot(5f, -2f, 2f, INK)
            path("M-5 5Q0 10 5 5", INK, 2f)
        }
        Picture.MOON -> {
            box(-24f, -24f, 48f, 48f, 24f, ICE, bottom = 0xff86bcff.toInt())
            path("M12 -21Q-10 12 20 14L28 0L23 -17Z", INK)
            path("M15 -14L17 -8L22 -6L17 -4L15 2L13 -4L8 -6L13 -8Z", ICE)
        }
        Picture.SHIP -> group(0f, -2f, .29f, -17f) { jet(Cadet()) }
        Picture.ROCK -> group(0f, 0f, .38f, 24f) { rock() }
        Picture.BOLT -> {
            val bolt = "M-1 -22H15L4 -5H17L-12 24L-4 4H-16Z"
            path(bolt, ORANGE)
            path(bolt, GOLD, 2f)
        }
        Picture.ORBIT -> {
            box(-17f, -17f, 34f, 34f, 17f, SOFT, ICE, 1.5f, STEEL)
            path("M-17 -3Q-41 18 0 6T17 -8", MINT, 3f)
        }
    }
}

internal fun Art.rankMeter(y: Float, player: Player) {
    repeat(RankCatalog.PATROLS_PER_RANK) { i ->
        val filled = i < player.rankQuestions / RankCatalog.QUESTIONS_PER_PATROL
        box(39f + 56 * i, y, 50f, 15f, 5f, if (filled) MINT else INK,
            if (filled) MINT else STEEL, 2f, if (filled) BLUE else INK)
    }
}

internal fun Art.rankBadge(x: Float, y: Float, scale: Float, stage: Int) = group(x, y, scale) {
    val wings = "M-86 -33L0 -15L86 -33L74 -12L63 -9L52 9L0 20L-52 9L-63 -9L-74 -12Z"
    path(wings, GOLD)
    path(wings, INK, 5f)
    path("M-74 -12L0 5L74 -12", INK, 5f)
    val rim = "M0 -40L35 -24L31 15L0 39L-31 15L-35 -24Z"
    path(rim, GOLD)
    path(rim, INK, 4f)
    group(0f, 0f, .78f) { path(rim, INK) }
    path("M0 -24L6 -12L20 -10L10 0L13 14L0 8L-13 14L-10 0L-20 -10L-6 -12Z", GOLD)
    repeat(stage) { dot((it - (stage - 1) / 2f) * 9, 18f, 3.5f, MINT) }
}
