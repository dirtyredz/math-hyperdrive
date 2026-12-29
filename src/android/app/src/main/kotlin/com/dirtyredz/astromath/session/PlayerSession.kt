package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.shop.Shop

fun displayBest(points: Int) =
    points.coerceAtMost(RunEngine.MAX_SCORE) / RunEngine.HIT_POINTS * RunEngine.HIT_POINTS

fun scoreText(points: Int) = "$points / ${RunEngine.MAX_SCORE}"

data class HistoricalBest(val pilotId: String, val grade: Int, val points: Int)

data class PlayerSession(
    val active: Player,
    val pilots: List<Player>,
    val records: Map<String, Int>,
    val history: List<HistoricalBest> = emptyList(),
    val shop: Shop,
    val bonusStars: Long = 0,
) {
    fun displayName(player: Player): String {
        // Pending edits keep their roster slot. New pilots are appended on save.
        val matching = pilots.filter {
            it.id == player.id || (it.nickname == player.nickname && it.picture == player.picture)
        }.toMutableList()
        if (matching.none { it.id == player.id }) matching.add(player)
        if (matching.size < 2) return player.nickname
        return "${player.nickname} #${matching.indexOfFirst { it.id == player.id } + 1}"
    }

    fun displayIdentity(player: Player) = "${displayName(player)} · ${player.picture.title}"

    fun best(player: Player): Int? = records[player.id]?.let(::displayBest)

    /** Pre-rank bests in roster then grade order. They never enter the ranked standings. */
    fun beforeRanks(): List<Pair<Player, HistoricalBest>> = pilots.flatMap { pilot ->
        history.filter { it.pilotId == pilot.id }.sortedBy { it.grade }.map { pilot to it }
    }
}
