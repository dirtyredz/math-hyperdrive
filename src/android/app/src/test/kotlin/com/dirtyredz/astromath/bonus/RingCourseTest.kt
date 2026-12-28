package com.dirtyredz.astromath.bonus

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class RingCourseTest {
    @Test fun allLevelsCycleBeforeRepeatingAndHaveExactlyOneSolution() {
        for (level in 1..52) repeat(50) { seed ->
            val grade = (level - 1) / 4
            val rings = RingCourse(level, Random(seed)).rings
            assertEquals(8, rings.size)
            val cycle = when (grade) {
                0 -> 5
                4, 5 -> 4
                11, 12 -> 6
                else -> 8
            }
            val prompts = rings.map { it.prompt to it.dots }
            assertTrue(prompts.zipWithNext().none { it.first == it.second })
            prompts.chunked(cycle).forEach { assertEquals(it.size, it.distinct().size) }
            for (ring in rings) {
                val (prompt, choices, answer, work, dots) = ring
                assertEquals(3, choices.distinct().size)
                assertEquals(3, choices.size)
                for (text in listOf(prompt, work)) {
                    assertTrue(text.lines().size <= 2)
                    assertTrue(text.lines().all { it.length in 1..26 })
                }
                val n = Regex("−?[0-9]+").findAll(prompt).lastOrNull()?.value?.replace('−', '-')?.toInt() ?: dots
                assertEquals(listOf(answer), choices.filter { x ->
                    when (grade) {
                        0 -> dots in 1..5 && x == dots
                        1 -> n in 1..19 && x == n + 1
                        2 -> n in 10..89 && x == n + 10
                        3 -> n in 1..10 && x == 2 * n
                        4 -> n in 2..5 && x % n == 0
                        5 -> n in listOf(12, 18, 24, 36) && n % x == 0
                        6 -> n in 10..100 && x * 10 == n
                        7 -> n != 0 && n in -10..10 && x == -n
                        8 -> x in 1..10 && x * x == n
                        9 -> n in 1..9 && x == 2 * n + 1
                        10 -> n in 1..9 && x == n * n + 1
                        11 -> x == (1 shl "⁰¹²³⁴⁵⁶".indexOf(prompt.last()))
                        else -> x in 1..6 && (1 shl x) == n
                    }
                })
                assertTrue(work.contains(answer.ringLabel()))
                assertTrue(choices.all { it.ringLabel().length <= 3 })
                if (grade == 7) assertTrue(choices.single { it < 0 }.ringLabel().startsWith("−"))
            }
        }
    }
}
