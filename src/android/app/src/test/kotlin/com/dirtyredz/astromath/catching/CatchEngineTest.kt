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
            game.begin(game.laneX(1) + side * CatchField.HALF_OPENING)
            game.tick(6299)
            assertNull(game.outcome)
            game.tick(CatchEngine.DROP * 5)
            assertEquals(1, game.selected)
            assertEquals(0, game.run.index)
            assertEquals(if (game.run.current.choices[1] == game.run.current.answer)
                Attempt.FIRST else Attempt.RETRY, game.outcome)
        }
    }

    @Test fun highRowHasSeparateOpeningsAndOneCrossingOnBoardPhoneAndCompact() {
        val game = game()
        repeat(6) {
            val xs = (0..2).map(game::laneX)
            val offsets = xs.mapIndexed { lane, x -> x - (76 + lane * 130) }
            assertTrue(offsets.all { it in -4f..4f })
            assertEquals(3, offsets.distinct().size)
            assertTrue(xs.zipWithNext().all { (a, b) -> b - a > 2 * CatchField.HALF_OPENING })
            assertTrue(xs.none { kotlin.math.abs(it - CatchField.PARK) <= CatchField.HALF_OPENING })
            for (height in listOf(412f * 1920 / 1080, 915f, 412f * 569 / 320)) {
                val field = CatchField(height)
                val ys = (0..2).map { field.planetY(game.run.index, it, 0f) }
                assertTrue(ys.all { it > 215 + CatchField.RADIUS && it <= 275f })
                assertTrue(ys.max() - ys.min() in 8f..20f)
                for (lane in 0..2) {
                    assertEquals(field.rim, field.planetY(game.run.index, lane, 1f) + CatchField.RADIUS, .001f)
                }
                assertTrue(field.actionY + 58 < field.teachingRim - 2 * CatchField.RADIUS)
            }
            game.begin(xs[game.run.current.choices.indexOf(game.run.current.answer)])
            game.tick(6300)
            game.tick(CatchEngine.HOLD)
        }
        assertEquals(60, game.run.score)
    }

    @Test fun netArtStaysOnScreenAcrossTheWholeDragRange() {
        val half = 139 * CARGO_SCALE
        for (x in 60..352) {
            val seat = netSeat(x.toFloat(), CARGO_SCALE)
            assertTrue(seat - half >= -.001f && seat + half <= 412.001f)
        }
        assertEquals(206f, netSeat(206f, CARGO_SCALE), 0f)
    }

    @Test fun wrongPodLandsFromItsDropLaneIntoTheNetWithoutASideJump() {
        for (question in 0..2) for (lane in 0..2) for (side in listOf(-1, 1)) {
            val from = CatchField.laneX(question, lane)
            val seat = netSeat((from + side * CatchField.HALF_OPENING).coerceIn(60f, 352f), CARGO_SCALE)
            assertEquals(from, landingX(from, seat, 0f), .001f)
            assertEquals(seat, landingX(from, seat, 1f), .001f)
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

    @Test fun wrongPodDelaysBothCardsUntilTheShellBreaks() {
        val game = game()
        val question = game.run.current
        val lane = question.choices.indexOfFirst { it != question.answer }
        for (expected in listOf(Attempt.RETRY, Attempt.REVEAL)) {
            game.begin(game.laneX(lane))
            game.tick(CatchEngine.DROP)
            assertFalse(game.teaching)
            assertEquals(expected, game.outcome)
            assertEquals(question.choices[lane], game.run.wrong)
            game.proceed()
            game.begin(CatchField.PARK)
            assertEquals(CatchImpact.LAND, game.impact)
            game.tick(179)
            assertEquals(CatchImpact.LAND, game.impact)
            game.tick(1)
            assertEquals(CatchImpact.MARK, game.impact)
            game.tick(499)
            assertEquals(CatchImpact.MARK, game.impact)
            game.tick(1)
            assertEquals(CatchImpact.BREAK, game.impact)
            game.tick(519)
            assertFalse(game.teaching)
            assertEquals(CatchImpact.BREAK, game.impact)
            game.tick(1)
            assertNull(game.impact)
            assertTrue(game.teaching)
            assertSame(question, game.run.current)
            assertEquals(lane, game.selected)
            game.proceed()
        }
        assertEquals(1, game.run.index)
        assertEquals(0, game.run.score)
    }

    @Test fun wrongPodFreezesOnPauseAndMotionOffSkipsTheRemainingImpactOnce() {
        var time = 0L
        var off = false
        val controller = CatchController(Player("Mo", Picture.SHIP), true, { time }, { off }, {}, {})
        val game = controller.engine
        val q = game.run.current
        controller.begin(game.laneX(q.choices.indexOfFirst { it != q.answer }))
        time += CatchEngine.DROP
        controller.advanceFrame()
        time += 679
        controller.pause()
        time += 60_000
        controller.resume()
        assertEquals(CatchImpact.MARK, game.impact)
        time++
        controller.advanceFrame()
        assertEquals(CatchImpact.BREAK, game.impact)
        controller.pause()
        off = true
        controller.resume()
        assertTrue(game.teaching)
        controller.pause()
        off = false
        controller.resume()
        assertTrue(game.teaching)
        assertEquals(Attempt.RETRY, game.outcome)
    }

    @Test fun pauseDuringFinalWrongPodSavesOnlyTheSecondMissAndOnlyOnce() {
        var time = 0L
        var saves = 0
        val controller = CatchController(Player("Mo", Picture.SHIP), true, { time }, { false }, {}, { saves++ })
        val game = controller.engine
        repeat(5) {
            val q = game.run.current
            controller.begin(game.laneX(q.choices.indexOf(q.answer)))
            time += CatchEngine.DROP
            controller.advanceFrame()
            time += CatchEngine.HOLD
            controller.advanceFrame()
        }
        val q = game.run.current
        val x = game.laneX(q.choices.indexOfFirst { it != q.answer })
        controller.begin(x)
        time += CatchEngine.DROP
        controller.pause()
        assertEquals(0, saves)
        controller.resume()
        time += 1200
        controller.proceed()
        controller.begin(x)
        time += CatchEngine.DROP
        controller.advanceFrame()
        assertEquals(Attempt.REVEAL, game.outcome)
        assertFalse(game.teaching)
        assertEquals(0, saves)
        time += 880
        controller.pause()
        controller.resume()
        controller.pause()
        assertTrue(game.done)
        assertEquals(50, game.run.score)
        assertEquals(1, saves)
    }

    @Test fun parkingCrashesOnceThenWaitsForRetryAndRevealsOnSecondMiss() {
        val game = game()
        val question = game.run.current
        game.begin(game.laneX(0))
        game.cancel()
        game.drag(206f)
        for (expected in listOf(Attempt.RETRY, Attempt.REVEAL)) {
            game.tick(6299)
            assertNull(game.outcome)
            game.tick(1)
            assertEquals(expected, game.outcome)
            assertNull(game.run.wrong)
            assertEquals(CatchImpact.EMPTY, game.impact)
            game.proceed()
            game.begin(206f)
            game.tick(449)
            assertFalse(game.teaching)
            game.tick(1)
            game.tick(90000)
            assertTrue(game.teaching)
            assertSame(question, game.run.current)
            assertEquals(expected, game.outcome)
            game.proceed()
        }
        assertEquals(1, game.run.index)
        assertEquals(0, game.run.score)
    }

    @Test fun correctedCrashAndFiveFirstCatchesEarnFifty() {
        val game = game()
        game.tick(90000)
        assertEquals(Attempt.RETRY, game.outcome)
        game.tick(CatchEngine.CRASH)
        game.proceed()
        repeat(6) { index ->
            val question = game.run.current
            game.begin(game.laneX(question.choices.indexOf(question.answer)))
            game.tick(CatchEngine.DROP)
            assertEquals(if (index == 0) Attempt.CORRECTED else Attempt.FIRST, game.outcome)
            game.tick(CatchEngine.HOLD)
        }
        assertTrue(game.done)
        assertEquals(1, game.run.assisted)
        assertEquals(50, game.run.score)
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
            assertTrue(game.teaching)
            game.motionOff(false)
            assertTrue(game.teaching)
            assertEquals(Attempt.RETRY, game.outcome)
            game.proceed()
            assertSame(q, game.run.current)
            game.begin(game.laneX(if (index == 0) correct else wrong))
            game.tick(CatchEngine.DROP)
            if (index == 0) {
                assertEquals(Attempt.CORRECTED, game.outcome)
                game.tick(CatchEngine.HOLD)
            } else {
                assertEquals(Attempt.REVEAL, game.outcome)
                game.tick(1200)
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
        val position = game.progress
        time += 60_000
        controller.resume()
        controller.drag(336f)
        assertEquals(position, game.progress, 0f)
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
