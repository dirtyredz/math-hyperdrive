package com.dirtyredz.astromath.players

import com.dirtyredz.astromath.game.RankCatalog
import com.dirtyredz.astromath.game.RunEngine
import java.util.UUID

enum class Picture(val title: String) {
    SUN("Sun"), MOON("Moon"), SHIP("Ship"), ROCK("Rock"), BOLT("Bolt"), ORBIT("Orbit")
}

fun gradeName(grade: Int) = if (grade == 0) "Kindergarten" else "Grade $grade"

data class Player(
    val nickname: String,
    val picture: Picture,
    val cadet: Cadet = Cadet(),
    val id: String = UUID.randomUUID().toString(),
    val savedPatrols: Int = 0,
    val historicalGrade: Int? = null,
) {
    val completedQuestions = savedPatrols * RunEngine.QUESTION_COUNT
    val rank = RankCatalog.earned(completedQuestions)
    val gradeLabel = gradeName(rank.grade)
    val rankQuestions = minOf(completedQuestions - rank.entry, RankCatalog.QUESTIONS_PER_RANK)
    val ladderComplete = completedQuestions >= RankCatalog.completion
    val levelLabel get() = "Level ${rank.level} of ${RankCatalog.levels}"
    val stage get() = 1 + (rank.level - 1) % RankCatalog.ranksPerGrade
    val nextGoal get() = if (rank.level == RankCatalog.levels) "finish"
        else RankCatalog.atLevel(rank.level + 1).title
    val remaining get() = RankCatalog.QUESTIONS_PER_RANK - rankQuestions
    val identity get() = "$nickname · ${picture.title}"
}
