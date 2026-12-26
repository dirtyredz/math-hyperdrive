package com.dirtyredz.astromath.math

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class ProblemGeneratorTest {
    @Test fun generatedAnswersAndCorrectionsFollowTheSameExpression() {
        val generator = ProblemGenerator(Random(42))
        for (saved in 0..312) for (problem in generator.rankedPatrol(saved)) {
            val expression = problem.expression
            assertEquals(expression.steps, problem.steps)
            assertTrue(problem.display(false).endsWith("?") || expression is Rate)
            assertEquals(problem.display(false).replace("?", problem.answer.toString()), problem.display(true))
            assertTrue(problem.display(true).lines().size <= 2)
            if (expression is Equation || (expression is Power && expression.task == PowerTask.EXPONENT)) {
                assertEquals("${expression.prompt}\nx = ?", problem.display(false))
            }
        }
    }
}
