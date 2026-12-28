package com.dirtyredz.astromath.catching

import com.dirtyredz.astromath.game.*
import com.dirtyredz.astromath.math.*
import com.dirtyredz.astromath.players.*
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class CatchEngineTest {
    private val generator = ProblemGenerator(Random(42))
    private fun game() = CatchEngine(RunEngine(generator.rankedPatrol(0)), false)

    @Test fun rankedRoundsRetainEverySlotAndChoiceAndStopAtSixty() {
        var signed = false
        var twoLines = false
        repeat(RankCatalog.levels) { rank ->
            repeat(6) { round ->
                val questions = generator.rankedPatrol(rank * 6 + round)
                val game = CatchEngine(RunEngine(questions), true)
                questions.forEachIndexed { index, q ->
                    assertSame(q, game.run.current)
                    assertEquals(index, game.run.index)
                    assertEquals(3, q.choices.distinct().size)
                    assertEquals(q.expression.steps, q.steps)
                    signed = signed || q.answer < 0
                    twoLines = twoLines || q.display(false).lines().size == 2
                    game.select(q.choices.indexOf(q.answer))
                    game.submit()
                    game.submit()
                    assertEquals(Attempt.FIRST, game.outcome)
                    game.tick(CatchEngine.HOLD)
                }
                assertTrue(game.done)
                assertEquals(60, game.run.score)
            }
        }
        assertTrue(signed && twoLines)
    }

    @Test fun bothRimEdgesCatchOnlyOnceEvenAcrossALongStall() {
        for (side in listOf(-1, 1)) {
            val game = game()
            game.begin(206f + side * CatchField.HALF_OPENING)
            game.tick(6199)
            assertNull(game.outcome)
            game.tick(CatchEngine.TURN * 5)
            assertEquals(1, game.selected)
            assertEquals(0, game.run.index)
            assertEquals(if (game.run.current.choices[1] == game.run.current.answer)
                Attempt.FIRST else Attempt.RETRY, game.outcome)
        }
    }

    @Test fun sameRimAndReturnOnBoardPhoneAndCompact() {
        for (height in listOf(412f * 1920 / 1080, 915f, 412f * 800 / 360)) {
            val field = CatchField(height)
            assertEquals(field.rim, field.planetY(1f) + CatchField.RADIUS, .001f)
            assertTrue(field.actionY + 58 < field.teachingRim - 2 * CatchField.RADIUS)
            val game = game()
            game.tick(1399)
            assertFalse(game.firstReturn)
            game.tick(1)
            assertTrue(game.firstReturn)
            game.begin(336f)
            game.tick(CatchEngine.RETURN)
            assertFalse(game.returning(2))
            assertEquals(0f, game.progress(2), 0f)
            assertNull(game.outcome)
        }
    }

    @Test fun rateRetryKeepsBothLinesAndWorkedSteps() {
        val questions = PatrolMix.forPatrol(0).map { RankedProblem(it, Rate(60, 3), listOf(19, 21, 20)) }
        val game = CatchEngine(RunEngine(questions), true)
        game.select(1)
        game.submit()
        assertEquals(21, game.run.wrong)
        assertEquals(listOf("60 ÷ 3 = 20", "20 km in 1 h"), game.run.current.steps.map { it.equation })
        game.proceed()
        assertEquals("60 km in 3 h\n? km in 1 h", game.run.current.display(false))
        assertEquals(listOf(19, 21, 20), game.run.current.choices)
    }

    @Test fun parkingThroughTwoReturnsAndCancellingCostsNothing() {
        val game = game()
        val answer = game.run.current
        val lane = answer.choices.indexOf(answer.answer)
        game.begin(CatchField.laneX(lane))
        game.cancel()
        game.drag(206f)
        repeat(2) {
            game.tick(CatchEngine.TURN)
            assertNull(game.outcome)
            assertFalse(game.run.canRetry)
        }
        game.begin(CatchField.laneX(lane))
        game.release()
        game.tick(CatchEngine.TURN)
        assertEquals(Attempt.FIRST, game.outcome)
        assertEquals(10, game.run.score)
    }

    @Test fun selectionAndMotionChangesPreserveRetriesAndRevealAdvancesOnce() {
        val game = game()
        repeat(2) { index ->
            val q = game.run.current
            val correct = q.choices.indexOf(q.answer)
            val wrong = (correct + 1) % 3
            game.motionOff(true)
            game.submit()
            game.select(correct)
            game.select(wrong)
            game.tick(90_000)
            assertNull(game.outcome)
            game.submit()
            assertEquals(q.choices[wrong], game.run.wrong)
            game.motionOff(false)
            assertEquals(Attempt.RETRY, game.outcome)
            game.proceed()
            assertSame(q, game.run.current)
            game.begin(CatchField.laneX(if (index == 0) correct else wrong))
            game.tick(CatchEngine.TURN)
            if (index == 0) {
                assertEquals(Attempt.CORRECTED, game.outcome)
                game.tick(CatchEngine.HOLD)
            } else {
                assertEquals(Attempt.REVEAL, game.outcome)
                game.proceed()
                game.proceed()
            }
            assertEquals(index + 1, game.run.index)
            assertEquals(0, game.run.score)
        }
    }

    @Test fun pauseExcludesBackgroundTimeAndDropsTheOldGesture() {
        var time = 0L
        var off = false
        val controller = CatchController(Player("Mo", Picture.SHIP), true, { time }, { off }, {}, {})
        controller.begin(141f)
        time += 900
        controller.pause()
        val game = controller.engine
        val position = game.progress(2)
        time += 60_000
        controller.resume()
        controller.drag(336f)
        assertEquals(position, game.progress(2), 0f)
        assertEquals(141f, game.basket, 0f)
        controller.pause()
        off = true
        controller.resume()
        controller.select(2)
        controller.pause()
        off = false
        controller.resume()
        assertNull(game.selected)
        assertEquals(141f, game.basket, 0f)
    }
}
