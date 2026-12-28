package com.dirtyredz.astromath.reactor

import com.dirtyredz.astromath.game.*
import com.dirtyredz.astromath.math.*
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class ReactorEngineTest {
    @Test fun resumedHeadingTracksMotionWithoutAdvancingTheCircuit() {
        val game = ReactorEngine(RunEngine(ProblemGenerator().rankedPatrol(0)), false)
        assertEquals("Circuit 1 of 6", game.circuitHeading)
        game.motionOff(true)
        assertEquals("Motion OFF \u00b7 Circuit 1 of 6", game.circuitHeading)
        game.motionOff(false)
        assertEquals("Circuit 1 of 6", game.circuitHeading)
    }

    @Test fun everyRankedSlotPreservesItsSingleTruthAndTeaching() {
        val random = Random(117)
        val generator = ProblemGenerator(random)
        val bands = mutableSetOf<Int>()
        for (saved in 0..312) {
            val questions = generator.rankedPatrol(saved)
            assertEquals(PatrolMix.forPatrol(saved), questions.map { it.slot })
            val game = ReactorEngine(RunEngine(questions), true)
            for (q in questions) {
                val p = game.puzzle
                bands.add(q.slot.band)
                assertSame(q, p.problem)
                assertSame(q.choices, p.answers)
                val fact = q.expression
                if (fact is Arithmetic) {
                    assertEquals(Socket.entries, p.sockets)
                    val truths = mutableListOf<Draft>()
                    for (op in p.signs) for (b in p.numbers) {
                        if (op == Op.DIV) {
                            assertNotEquals(0, b)
                            assertEquals(0, fact.a % b)
                        }
                        val value = op.evaluate(fact.a, b)
                        if (q.slot.band < 29) assertTrue(value >= 0)
                        for (answer in p.answers) if (value == answer) truths.add(Draft(op, b, answer))
                    }
                    assertEquals(listOf(p.solution), truths)
                    assertEquals(q.display(true).replace('-', '−'), p.row(p.solution))
                    game.select(Socket.SIGN, p.signs.indexOf(fact.op))
                    game.select(Socket.NUMBER, p.numbers.indexOf(fact.b))
                } else {
                    assertEquals(listOf(Socket.ANSWER), p.sockets)
                    assertEquals(q.display(false).replace('-', '−').lines(), p.lines)
                    assertEquals(q.display(true).replace('-', '−').lines().last(), p.row(p.solution))
                }
                game.select(Socket.ANSWER, p.answers.indexOf(q.answer))
                game.submit()
                game.submit()
                assertEquals(Attempt.FIRST, game.outcome)
                game.tick(5000)
            }
            assertTrue(game.done)
            assertEquals(60, game.run.score)
        }
        assertEquals((0..52).toSet(), bands)
    }

    private val question = RankedProblem(PatrolMix.Slot(PatrolMix.Role.REVIEW, 3),
        Arithmetic(3, Op.ADD, 2), listOf(6, 5, 7))

    @Test fun wrongSignWithRightTotalKeepsOriginalLessonAndDraftUntilReveal() {
        val game = ReactorEngine(RunEngine(List(6) { question }), false)
        val p = game.puzzle
        game.select(Socket.SIGN, p.signs.indexOf(Op.SUB))
        game.select(Socket.NUMBER, p.numbers.indexOf(2))
        game.submit()
        assertNull(game.outcome)
        game.select(Socket.ANSWER, 0)
        game.select(Socket.ANSWER, 1)
        val wrong = Draft(Op.SUB, 2, 5)
        assertEquals(wrong, game.draft)
        game.reset()
        assertEquals(Draft(), game.draft)
        game.undo()
        assertEquals(wrong, game.draft)
        game.tick(600_000)
        game.submit()
        game.submit()
        game.undo()
        assertEquals(Attempt.RETRY, game.outcome)
        assertEquals("You tried 3 − 2 = 5", game.heading)
        assertEquals(listOf("3 + 2 = 5"), p.problem.steps.map { it.equation })
        game.proceed()
        assertSame(p, game.puzzle)
        assertEquals(wrong, game.draft)
        game.undo()
        assertEquals(6, game.draft.answer)
        game.submit()
        game.tick(600_000)
        assertEquals(Attempt.REVEAL, game.outcome)
        assertEquals("You tried 3 − 2 = 6", game.heading)
        assertEquals(p.solution, game.displayed)
        game.proceed()
        game.proceed()
        assertEquals(1, game.run.index)
        assertEquals(0, game.run.score)
        assertFalse(game.canUndo)
    }

    @Test fun singletonsAndRateKeepUnits() {
        val single = EquationPuzzle(question.copy(slot = question.slot.copy(band = 0),
            expression = Arithmetic(1, Op.ADD, 1), choices = listOf(2, 3, 4)))
        assertEquals(listOf(Op.ADD), single.signs)
        assertEquals(listOf(1), single.numbers)
        val rate = EquationPuzzle(question.copy(slot = question.slot.copy(band = 25),
            expression = Rate(12, 2)))
        assertEquals("6 km in 1 h", rate.row(rate.solution))
        assertEquals(listOf("12 ÷ 2 = 6", "6 km in 1 h"), rate.problem.steps.map { it.equation })
    }
}
