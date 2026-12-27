package com.dirtyredz.astromath.game

object RankCatalog {
    private val titles = listOf(
        "Cadet", "Scout", "Navigator", "Pilot", "Captain", "Commander", "Explorer",
        "Ranger", "Pathfinder", "Star Marshal", "Commodore", "Admiral", "Fleet Admiral"
    )
    private val stages = listOf("I", "II", "III", "IV")
    val ranksPerGrade = stages.size
    val levels = titles.size * ranksPerGrade
    const val PATROLS_PER_RANK = 6
    const val QUESTIONS_PER_PATROL = 6
    const val QUESTIONS_PER_RANK = PATROLS_PER_RANK * QUESTIONS_PER_PATROL
    val completion = levels * QUESTIONS_PER_RANK

    data class Rank internal constructor(val level: Int, val grade: Int, val title: String) {
        val entry get() = (level - 1) * QUESTIONS_PER_RANK
    }

    fun atLevel(level: Int): Rank {
        require(level in 1..levels)
        val grade = (level - 1) / ranksPerGrade
        val stage = stages[(level - 1) % ranksPerGrade]
        return Rank(level, grade, "${titles[grade]} $stage")
    }

    fun earned(completedQuestions: Int): Rank {
        require(completedQuestions >= 0)
        return atLevel(minOf(levels, 1 + completedQuestions / QUESTIONS_PER_RANK))
    }

    fun approachDuration(level: Int): Long {
        require(level in 1..levels)
        return maxOf(20_000L, 25_000L - 100L * (level - 1))
    }
}
