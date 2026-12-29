package com.dirtyredz.astromath.hub

import android.graphics.Paint
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.dirtyredz.astromath.game.RankCatalog
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.GameViewModel
import com.dirtyredz.astromath.session.Screen

@Composable
fun ShipHub(vm: GameViewModel) {
    val player = vm.player
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val height = maxHeight.value * 412f / maxWidth.value
        val compact = height < 810f
        val pilotTop = if (compact) 46f else 76f
        val controls = height - 396
        val deck = if (compact) controls + 31f else controls
        val touch = 58f * 412 / maxWidth.value
        val repairHeight = maxOf(touch, 76f)
        val repairTop = deck - repairHeight
        val hatchHeight = maxOf(touch, minOf(102f, (repairTop - 176f) * .45f))
        val hatchTop = repairTop - hatchHeight - 10f
        val center = (hatchTop + pilotTop + 90f) / 2
        val scale = ((hatchTop - pilotTop - 90f) / 158f).coerceIn(0f, 1.12f)
        val progress = "${player.rankQuestions} / ${RankCatalog.QUESTIONS_PER_RANK} questions"
        val goal = "${player.remaining} to ${player.nextGoal}"
        val complete = "All ${RankCatalog.levels} ranks complete!"
        val practice = "%,d questions • Keep practicing!".format(java.util.Locale.US, player.completedQuestions)
        val detail = if (player.ladderComplete) "$complete $practice" else "$progress. $goal"
        Illustration(Modifier.fillMaxSize().semantics {
            contentDescription = "${player.rank.title}. ${player.levelLabel}. $detail"
        }, height) {
            sky()
            canopy()
            label("Math Hyperdrive", 206f, pilotTop / 2, if (compact) 25f else 30f, GOLD, outline = true)
            group(206f, center, scale) {
                glow(0f, 0f, 120f, BLUE)
                group(0f, 0f, 2.16f) { helmet(player.cadet) }
            }
            group(0f, deck) {
                path("M0 -35L86 0H326L412 -35V400H0Z", GLASS)
                box(0f, 10f, 412f, 390f, 0f, GLASS, bottom = INK)
                path("M0 -26L86 9H326L412 -26", STEEL, 6f)
                path("M128 9H284", MINT, 4f)
                rankBadge(76f, 60f, .5f, player.stage)
                label(player.rank.title, 138f, 45f, 28f, GOLD, 236f, Paint.Align.LEFT)
                label(player.levelLabel, 138f, 77f, 17f, SOFT, 236f, Paint.Align.LEFT)
                if (player.ladderComplete) {
                    label(complete, 206f, 119f, 24f, MINT, 340f, outline = true)
                    label(practice, 206f, 154f, 17f, ICE, 342f, outline = true)
                } else {
                    label(progress, 39f, 113f, 16f, ICE, 152f, Paint.Align.LEFT)
                    label(goal, 373f, 113f, 16f, MINT, 174f, Paint.Align.RIGHT)
                    rankMeter(135f, player)
                }
                path("M39 174H373", STEEL, 2f)
                label("SUM PATROL", 206f, 198f, 24f, outline = true)
                if (!compact) label("Tap the answer on a space rock!", 206f, 226f, 16f, SOFT, outline = true)
            }
        }
        SidekickLayer(vm.session.shop.equipped, height, center, scale, vm.foreground, vm.settings.reduced)
        StationButton(place(19f, hatchTop, 181f, hatchHeight).semantics {
            contentDescription = "Cargo hatch, ${Station.FREIGHT.title}"
        }.clickable(role = Role.Button, onClick = vm::startFreight), hatchHeight, "CARGO HATCH", "${Station.FREIGHT.title} ›") {
            path("M-21 17V-6L-9 -17H9L21 -6V17Z", INK)
            path("M-21 17V-6L-9 -17H9L21 -6V17Z", MINT, 2f)
            path("M-11 -5h22M-11 3h22M-11 11h22", MINT, 3f)
        }
        StationButton(place(212f, hatchTop, 181f, hatchHeight).semantics {
            contentDescription = "Lunar airlock, Moon Hop"
        }.clickable(role = Role.Button, onClick = vm::startMoon), hatchHeight, "LUNAR AIRLOCK", "Moon Hop ›") {
            dot(0f, 0f, 19f, ICE)
            dot(0f, 0f, 19f, INK, 3f)
            dot(-7f, -4f, 5f, STEEL)
            dot(6f, 7f, 6f, STEEL)
            dot(9f, -9f, 3f, STEEL)
        }
        Illustration(place(19f, repairTop, 181f, repairHeight).semantics {
            contentDescription = "Engine room, Reactor Repair"
        }.clickable(role = Role.Button, onClick = vm::startRepair), 76f, 181f) {
            box(1f, 1f, 179f, 74f, 18f, GLASS, STEEL, 3f, INK)
            label("ENGINE ROOM", 90f, 24f, 13f, SOFT)
            label("Reactor Repair ›", 90f, 50f, 18f, ICE, 165f)
        }
        Illustration(place(212f, repairTop, 181f, repairHeight).semantics {
            contentDescription = "Hyperdrive, Comet Rush"
        }.clickable(role = Role.Button, onClick = vm::startRush), 76f, 181f) {
            box(1f, 1f, 179f, 74f, 18f, 0xfffff99d.toInt(), ICE, 3f, 0xffff961a.toInt())
            label("HYPERDRIVE", 90f, 24f, 13f, INK)
            label("Comet Rush ›", 90f, 50f, 19f, INK, 165f)
        }
        ActivePilot(pilotTop, player, vm.session.displayName(player), "Switch ›", player.gradeLabel) { vm.navigate(Screen.PILOTS) }
        PilotButton(controls + 249, "PLAY  ▶", 24f, 206f, primary = true, description = "Play Sum Patrol", action = vm::start)
        val balance = vm.session.shop.balance
        PilotButton(controls + 249, "Shop", 242f, 146f, description = "Shop, $balance points", detail = "✦  $balance pts") {
            vm.navigate(Screen.SHOP)
        }
        PilotButton(controls + 322, "Locker", 24f, 176f) { vm.navigate(Screen.LOCKER) }
        PilotButton(controls + 322, "Device bests", 212f, 176f) { vm.navigate(Screen.BESTS) }
    }
}

@Composable
private fun StationButton(
    modifier: Modifier, height: Float, caption: String, title: String, icon: Art.() -> Unit,
) {
    Illustration(modifier, height, 181f) {
        box(1f, 1f, 179f, height - 2f, 18f, GLASS, STEEL, 3f, INK)
        if (height < 92f) {
            val center = height / 2
            group(26f, center, 36f / 44f, body = icon)
            label(caption, 111f, center - 11f, 13f, SOFT, 124f)
            label(title, 111f, center + 9f, 19f, ICE, 124f)
        } else {
            val scale = height / 102f
            group(90f, 25f * scale, scale, body = icon)
            label(caption, 90f, 57f * scale, 13f, SOFT)
            label(title, 90f, 81f * scale, 19f, ICE, 124f)
        }
    }
}
