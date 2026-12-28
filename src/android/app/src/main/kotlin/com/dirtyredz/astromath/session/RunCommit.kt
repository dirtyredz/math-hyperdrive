package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.shop.shopCredit
import java.util.UUID

data class PatrolLaunch(
    val player: Player,
    val id: String = UUID.randomUUID().toString(),
    val station: Station = Station.PATROL,
) {
    val grade = player.rank.grade
    val activity = station.activity
    val mission = MISSION
    val rules = RULES

    companion object {
        const val MISSION = "six"
        const val RULES = 2
    }
}

data class RunCommit(val launch: PatrolLaunch, val score: Int)
data class CommittedRun(
    val receipt: RunCommit,
    val best: Int,
    val improved: Boolean,
    val session: PlayerSession,
) {
    val credit = shopCredit(receipt.launch.rules, receipt.score)
    val before = receipt.launch.player
    val after = before.copy(savedPatrols = before.savedPatrols + 1)
    val promoted = before.rank != after.rank
    val gradeChanged = before.rank.grade != after.rank.grade
    val finishedLadder = !before.ladderComplete && after.ladderComplete
}
