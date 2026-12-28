package com.dirtyredz.astromath.players

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Dp
import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.session.PlayerSession
import com.dirtyredz.astromath.session.displayBest
import com.dirtyredz.astromath.session.scoreText

fun mission(player: Player) = "Sum Patrol  ·  ${player.gradeLabel}  ·  ${RankCatalog.QUESTIONS_PER_PATROL} questions"

/** Device bests saved before earned ranks. Adds nothing when there are none. */
fun LazyListScope.beforeRanks(session: PlayerSession, unit: Dp) {
    val bests = session.beforeRanks()
    if (bests.isEmpty()) return
    item(key = "before-ranks") {
        Illustration(Modifier.fillMaxWidth().height(unit * 44).semantics { contentDescription = "Before ranks" }, 44f) {
            label("Before ranks", 206f, 22f, 18f, GOLD, outline = true)
        }
    }
    items(bests, key = { (pilot, best) -> "${pilot.id}/${best.grade}" }) { (pilot, best) ->
        val name = session.displayName(pilot)
        val grade = gradeName(best.grade)
        val score = scoreText(displayBest(best.points))
        val spoken = "Before ranks, $name, ${pilot.picture.title}, $grade, $score"
        Illustration(Modifier.fillMaxWidth().height(unit * 90).semantics { contentDescription = spoken }, 90f) {
            identity(pilot.picture, name, grade, score, false)
        }
    }
}
