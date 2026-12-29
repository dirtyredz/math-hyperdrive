package com.dirtyredz.astromath.math

import kotlin.random.Random

class ProblemGenerator(private val random: Random = Random.Default) {
    fun rankedPatrol(savedPatrols: Int, nonnegative: Boolean = false): List<RankedProblem> {
        val slots = PatrolMix.forPatrol(savedPatrols)
        val related = introductoryFacts(slots)
        val used = related.values.mapTo(mutableSetOf()) { it.prompt }
        return slots.mapIndexed { index, slot ->
            val expression = related[index] ?: unused(slot.band, used, nonnegative)
            used.add(expression.prompt)
            val range = when (slot.band) {
                in 0..12 -> 0..Curriculum.limits[slot.band]
                in 13..24 -> 0..198
                in 29..32, in 34..40 -> -99..99
                else -> 0..999
            }
            val wrong = listOf(-1, 1, -2, 2, -3, 3).map { expression.answer + it }
                .filter { it in range }.shuffled(random).take(2)
            RankedProblem(slot, expression, (wrong + expression.answer).shuffled(random))
        }
    }

    private fun introductoryFacts(slots: List<PatrolMix.Slot>): Map<Int, Arithmetic> {
        if (slots.count { it.role == PatrolMix.Role.DESTINATION } != 1) return emptyMap()
        return when (slots.last().band) {
            13 -> {
                val half = random.nextInt(5, Curriculum.limits[slots[3].band] / 2 + 1)
                mapOf(3 to Arithmetic(half, Op.ADD, half), 5 to Arithmetic(half, Op.MUL, 2))
            }
            14 -> {
                val x = random.nextInt(2, 11)
                val y = if (random.nextBoolean()) 2 else 5
                mapOf(1 to Arithmetic(x, Op.MUL, y), 5 to Arithmetic(x * y, Op.DIV, y))
            }
            else -> emptyMap()
        }
    }

    private fun unused(band: Int, used: Set<String>, nonnegative: Boolean): Expression {
        fun eligible(e: Expression) = (!nonnegative || e.answer >= 0) && e.prompt !in used
        repeat(8) {
            val candidate = Curriculum.candidate(band, Curriculum.indices.random(random))
            if (eligible(candidate)) return candidate
        }
        return Curriculum.indices.asSequence().map { Curriculum.candidate(band, it) }
            .first(::eligible)
    }
}
