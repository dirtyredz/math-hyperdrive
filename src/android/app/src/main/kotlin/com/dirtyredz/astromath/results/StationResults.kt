package com.dirtyredz.astromath.results

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.hub.city
import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.GameViewModel
import com.dirtyredz.astromath.shop.sidekick

@Composable
internal fun StationResults(vm: GameViewModel) {
    val result = vm.result
    val station = result.receipt.launch.station
    val moon = station == Station.MOON
    val title = station.title
    val message = when (station) {
        Station.MOON -> "6 cells collected!"
        Station.REPAIR -> "Reactor online!"
        else -> "Cargo secured!"
    }
    val player = result.before
    val earned = result.after
    val pilot = "${vm.session.displayName(player)}  ·  ${player.gradeLabel}"
    val score = "${result.receipt.score} / ${RunEngine.MAX_SCORE}"
    val first = result.receipt.score / RunEngine.HIT_POINTS
    val help = if (station != Station.CATCH) "corrected" else "assisted"
    val hits = if (station != Station.CATCH) {
        if (first == 1) "1 first try" else "$first first tries"
    } else if (first == 1) "1 first catch" else "$first first catches"
    val detail = "$hits  ·  ${RankCatalog.QUESTIONS_PER_PATROL - first} $help"
    val best = "$title best   ${result.best}"
    val shop = result.session.shop
    val points = "+${result.credit} shop points   ·   ${shop.balance} total"
    val progress = when {
        earned.ladderComplete -> "All ${RankCatalog.levels} ranks complete!"
        result.promoted -> "Promoted to ${earned.rank.title}!"
        else -> "${earned.rank.title}  ·  ${earned.rankQuestions} / ${RankCatalog.QUESTIONS_PER_RANK} questions"
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val height = 412f * maxHeight.value / maxWidth.value
        val top = height - 620f
        Illustration(Modifier.fillMaxSize().semantics {
            contentDescription = "$title. $message $pilot. $score. $detail. $best. $points. $progress"
        }, height) {
            sky()
            if (!moon) group(0f, height - 915f) { city() }
            if (top > 170f) {
                label(title.uppercase(), 206f, 49f, 26f, GOLD, outline = true)
                group(206f, (top + 70) / 2, (top - 70) / 225f) {
                    glow(0f, 0f, 130f, BLUE)
                    group(0f, 0f, 2.8f) { helmet(player.cadet) }
                    group(104f, 43f, .83f, 9f) { sidekick(shop.equipped) }
                }
            } else {
                group(60f, top / 2, 1.35f) { helmet(player.cadet) }
                label(title.uppercase(), 206f, top / 2, 22f, GOLD, 197f, outline = true)
                group(351f, top / 2, .83f) { sidekick(shop.equipped) }
            }
            group(0f, top) {
                panel(0f, 402f, MINT)
                label(message, 206f, 40f, 30f, GOLD)
                label(pilot, 206f, 79f, 18f, SOFT, 332f)
                label(score, 206f, 136f, 46f)
                label(detail, 206f, 181f, 17f, max = 332f)
                label(best, 206f, 221f, 19f, MINT)
                path("M54 252H358", STEEL, 2f)
                label(points, 206f, 284f, 18f, GOLD, 332f)
                label(progress, 206f, 328f, 18f, ICE, 332f)
                rankMeter(357f, earned)
            }
        }
        PilotButton(top + 436, "Play again", primary = true, action = vm::start)
        PilotButton(top + 510, "Back to hub", action = vm::hub)
    }
}
