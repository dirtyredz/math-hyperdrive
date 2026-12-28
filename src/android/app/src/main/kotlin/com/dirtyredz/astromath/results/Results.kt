package com.dirtyredz.astromath.results

import android.graphics.Paint
import com.dirtyredz.astromath.game.RankCatalog
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.GameViewModel
import com.dirtyredz.astromath.session.Screen
import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.session.displayBest

@Composable
fun Results(vm: GameViewModel) {
    val result = vm.result
    if (result.receipt.launch.station != Station.PATROL) {
        StationResults(vm)
        return
    }
    val player = result.before
    val earned = result.after
    val score = "${result.receipt.score} / ${RunEngine.MAX_SCORE}"
    val best = if (result.improved) "New personal best!" else "Personal best  ${displayBest(result.best)} / ${RunEngine.MAX_SCORE}"
    val mission = "Sum Patrol · ${player.gradeLabel}"
    val credit = "+${RankCatalog.QUESTIONS_PER_PATROL} questions"
    val milestone = result.promoted || result.finishedLadder
    val progress = if (milestone) "$credit • ${player.rank.title} complete!" else credit
    val title = when {
        result.finishedLadder -> "All ${RankCatalog.levels} ranks complete!"
        result.promoted -> "Promoted to ${earned.rank.title}!"
        else -> earned.rank.title
    }
    val level = "${earned.gradeLabel} · ${earned.levelLabel}"
    val goal = if (earned.ladderComplete) "Keep practicing!"
        else "${earned.remaining} questions to ${earned.nextGoal}"
    val replay = if (result.gradeChanged) "Play again · ${earned.gradeLabel}" else "Play again"
    val points = "+${result.credit} points"
    val balance = result.session.shop.balance
    PilotSheet("Patrol complete!",
        "$mission. ${player.identity}, $score. $best. $points. Balance $balance. $progress. $title. $level. $goal",
        bodyHeight = 620f) { y ->
        Illustration(place(0f, y - 8, 412f, 500f), 500f) {
            label(mission, 206f, 76f, 18f, outline = true)
            panel(104f, 393f, MINT)
            badge(player.picture, 76f, 159f)
            label("${vm.session.displayName(player)} · $score", 126f, 143f, 23f, ICE, 242f, Paint.Align.LEFT)
            label(best, 126f, 175f, 16f, SOFT, 242f, Paint.Align.LEFT)
            box(39f, 209f, 334f, 51f, 14f, INK, STEEL, 1.5f)
            label(points, 52f, 234f, 16f, MINT, 117f, Paint.Align.LEFT)
            label("Balance", 217f, 234f, 15f, SOFT, 76f)
            label("✦ $balance pts", 360f, 234f, 17f, GOLD, 98f, Paint.Align.RIGHT)
            label(progress, 206f, 283f, 16f, MINT, 332f, outline = true)
            glow(206f, 351f, 78f, BLUE)
            rankBadge(206f, 351f, 1f, earned.stage)
            label(title, 206f, 417f, 26f, GOLD, 340f, outline = true)
            label(level, 206f, 450f, 16f, ICE, 338f, outline = true)
            label(goal, 206f, 476f, 15f, SOFT, 338f)
        }
        PilotButton(y + 510, replay, primary = true, action = vm::start)
        PilotButton(y + 584, "Hub", 24f, 176f, action = vm::hub)
        PilotButton(y + 584, "Device bests", 212f, 176f) { vm.navigate(Screen.BESTS) }
    }
}
