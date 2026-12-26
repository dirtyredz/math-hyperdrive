package com.dirtyredz.astromath.math

import com.dirtyredz.astromath.game.RankCatalog

object PatrolMix {
    enum class Role { REVIEW, OPENING, DESTINATION }

    // Band zero is the introductory addition set. Each other band is a rank's destination.
    data class Slot(val role: Role, val band: Int)

    private val destinations = listOf(0, 0, 1, 3, 4, 4)

    fun forPatrol(savedPatrols: Int): List<Slot> {
        require(savedPatrols >= 0)
        val rankIndex = savedPatrols / RankCatalog.PATROLS_PER_RANK
        val rank = RankCatalog.atLevel(minOf(rankIndex + 1, RankCatalog.levels))
        val count = if (rankIndex >= RankCatalog.levels) 4 else
            destinations[savedPatrols % RankCatalog.PATROLS_PER_RANK]
        val width = RankCatalog.ranksPerGrade
        val grade = rank.grade
        val previous = when (grade) {
            0 -> savedPatrols % rank.level
            else -> (grade - 1) * width + 1 + savedPatrols % width
        }
        val older = when (grade) {
            0 -> (previous + 1) % rank.level
            1 -> 1 + (previous + 1) % width
            else -> {
                val cycle = grade - 1
                val olderGrade = cycle - 1 - savedPatrols % cycle
                olderGrade * width + 1 + (savedPatrols / cycle) % width
            }
        }
        val opening = Slot(Role.OPENING, rank.level - 1)
        val destination = Slot(Role.DESTINATION, rank.level)
        fun progress(position: Int) = if (position > 4 - count) destination else opening
        return listOf(
            Slot(Role.REVIEW, previous), progress(1), progress(2),
            Slot(Role.REVIEW, older), progress(3), progress(4)
        )
    }
}
