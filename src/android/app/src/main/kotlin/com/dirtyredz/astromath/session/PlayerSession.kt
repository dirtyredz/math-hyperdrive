package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.shop.Shop

fun displayBest(points: Int) =
    points.coerceAtMost(RunEngine.MAX_SCORE) / RunEngine.HIT_POINTS * RunEngine.HIT_POINTS

data class HistoricalBest(val pilotId: String, val grade: Int, val points: Int)

data class PlayerSession(
    val active: Player,
    val pilots: List<Player>,
    val records: Map<String, Int>,
    val history: List<HistoricalBest> = emptyList(),
    val shop: Shop = Shop(),
) {
    fun displayName(player: Player): String {
        val matching = pilots.filter { it.nickname == player.nickname && it.picture == player.picture }
        if (matching.size < 2) return player.nickname
        return "${player.nickname} #${matching.indexOfFirst { it.id == player.id } + 1}"
    }

    fun best(player: Player): Int? = records[player.id]?.let(::displayBest)
}
