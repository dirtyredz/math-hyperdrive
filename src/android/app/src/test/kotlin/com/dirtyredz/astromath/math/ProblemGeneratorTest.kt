package com.dirtyredz.astromath.math

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class ProblemGeneratorTest {
    @Test fun longestFunctionUsesTwoLinesAndShowsSubstitutionBeforeSquaring() {
        val q = RankedProblem(PatrolMix.forPatrol(263)[4], Quadratic(4, -9, -5), listOf(90, 72, -8))
        assertEquals("f(x) = (x − 4)² − 9\nFind f(−5)", q.display(false))
        assertEquals("f(x) = (x − 4)² − 9\nf(−5) = 72", q.display(true))
        assertEquals(listOf("(−5 − 4)² − 9", "(−9)² = 81", "81 − 9 = 72"), q.steps.map { it.equation })
    }

    @Test fun generatedAnswersAndCorrectionsFollowTheSameExpression() {
        val generator = ProblemGenerator(Random(42))
        for (saved in 0..312) for (problem in generator.rankedPatrol(saved)) {
            val expression = problem.expression
            assertEquals(expression.steps, problem.steps)
            val prompt = problem.display(false)
            if (expression is Affine || expression is Quadratic) {
                assertTrue(prompt.contains("\nFind f("))
                assertEquals(prompt.replace("\nFind ", "\n") + " = ${problem.answer}", problem.display(true))
            } else {
                assertTrue(prompt.endsWith("?") || expression is Rate)
                assertEquals(prompt.replace("?", problem.answer.toString()), problem.display(true))
            }
            assertTrue(problem.display(true).lines().size <= 2)
            if (expression is Equation || (expression is Power && expression.task == PowerTask.EXPONENT)) {
                assertEquals("${expression.prompt}\nx = ?", problem.display(false))
            }
        }
    }
}
