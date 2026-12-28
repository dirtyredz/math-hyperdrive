package com.dirtyredz.astromath.moon

import com.dirtyredz.astromath.game.*
import com.dirtyredz.astromath.math.*
import com.dirtyredz.astromath.players.*
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class MoonEngineTest {
    private val generator = ProblemGenerator(Random(42))

    @Test fun everyRankHasTheOrderedMixAndOneSolutionPerFork() {
        var signed = false
        var twoLines = false
        repeat(RankCatalog.levels * 6) { saved ->
            val questions = generator.rankedPatrol(saved)
            val game = MoonEngine(RunEngine(questions), true)
            val slots = PatrolMix.forPatrol(saved)
            questions.forEachIndexed { index, q ->
                assertSame(q, game.run.current)
                assertEquals(slots[index], q.slot)
                assertEquals(3, q.choices.distinct().size)
                assertEquals(1, q.choices.count { it == q.answer })
                assertEquals(q.expression.steps, q.steps)
                signed = signed || q.choices.any { it < 0 }
                twoLines = twoLines || q.display(false).lines().size == 2
                game.submit()
                game.select((q.choices.indexOf(q.answer) + 1) % 3)
                game.select(q.choices.indexOf(q.answer))
                game.tick(60_000)
                assertNull(game.outcome)
                game.submit()
                game.submit()
                assertEquals(Attempt.FIRST, game.outcome)
                assertEquals(index + 1, game.cells)
                game.tick(Hop.LANDED.duration)
            }
            assertTrue(game.done)
            assertEquals(6, game.cells)
            assertEquals(60, game.run.score)
        }
        assertTrue(signed && twoLines)
    }

    @Test fun aimCanChangeOrCancelAndArcsReachEveryRockFromEachFoothold() {
        val game = MoonEngine(RunEngine(generator.rankedPatrol(0)), false)
        for (height in listOf(732f, 915f, 927f)) {
            val route = MoonRoute(height)
            game.begin()
            route.rocks.forEachIndexed { lane, rock ->
                game.aim(route.aim((lane - 1) * 32f, -40f))
                assertEquals(lane, game.selected)
                assertEquals(lane, route.aim(rock.x - 206, rock.y - route.ground))
                assertEquals(Footing(206f, route.ground), route.arc(lane, 0f))
                assertEquals(rock, route.arc(lane, 1f))
                repeat(101) { assertTrue(route.arc(lane, it / 100f).y >= 293f) }
            }
            game.aim(route.aim(0f, 0f))
            game.release()
            game.begin()
            game.aim(1)
            game.cancel()
            game.release()
            assertNull(game.selected)
            assertEquals(Hop.READY, game.phase)
        }
    }

    @Test fun lateFramesAndAssistanceNeverResubmitOrSkipAFork() {
        val game = MoonEngine(RunEngine(generator.rankedPatrol(0)), false)
        repeat(6) { index ->
            val question = game.run.current
            val right = question.choices.indexOf(question.answer)
            val wrong = (right + 1) % 3
            fun jump(lane: Int) {
                game.begin()
                game.aim(lane)
                game.release()
                game.begin()
                game.aim((lane + 1) % 3)
                game.release()
                game.tick(Hop.JUMP.duration - 1)
                assertNull(game.outcome)
                assertEquals(lane, game.selected)
                game.tick(90_000)
            }
            jump(wrong)
            assertEquals(Hop.BOUNCE, game.phase)
            game.tick(90_000)
            assertEquals(Attempt.RETRY, game.outcome)
            assertEquals(index, game.cells)
            game.proceed()
            assertSame(question, game.run.current)
            if (index % 2 == 0) {
                jump(right)
                assertEquals(Attempt.CORRECTED, game.outcome)
            } else {
                jump(wrong)
                game.tick(Hop.BOUNCE.duration)
                assertEquals(Attempt.REVEAL, game.outcome)
                game.proceed()
                game.proceed()
                assertEquals(right, game.selected)
                assertEquals(index, game.cells)
                game.tick(Hop.GUIDE.duration)
            }
            assertEquals(index + 1, game.cells)
            game.tick(Hop.LANDED.duration)
            game.tick(Hop.RECENTER.duration)
            assertEquals(index + 1, game.run.index)
            assertEquals(0, game.run.score)
        }
        assertTrue(game.done)
    }

    @Test fun finalRevealSavesOnceBeforeDuringOrAfterContinue() {
        for (stop in listOf(Hop.TEACH, Hop.GUIDE, Hop.LANDED, Hop.DONE)) {
            var time = 0L
            var off = true
            val scores = mutableListOf<Int>()
            val controller = MoonController(Player("Mo", Picture.SHIP), true, { time }, { off }, {},
                { scores.add(it.score) })
            val game = controller.engine
            repeat(5) {
                val q = game.run.current
                controller.select(q.choices.indexOf(q.answer))
                controller.submit()
                time += Hop.LANDED.duration
                controller.advanceFrame()
            }
            val q = game.run.current
            val wrong = (q.choices.indexOf(q.answer) + 1) % 3
            controller.select(wrong)
            controller.submit()
            controller.pause()
            assertTrue(scores.isEmpty())
            off = stop != Hop.GUIDE
            controller.resume()
            controller.proceed()
            if (off) {
                controller.select(wrong)
                controller.submit()
            } else {
                controller.begin()
                controller.aim(wrong)
                controller.release()
                time += Hop.JUMP.duration
                controller.advanceFrame()
                time += Hop.BOUNCE.duration
                controller.advanceFrame()
            }
            if (stop != Hop.TEACH) {
                controller.proceed()
                if (stop == Hop.DONE) {
                    time += Hop.LANDED.duration
                    controller.advanceFrame()
                }
            }
            assertEquals(stop, game.phase)
            controller.pause()
            controller.resume()
            controller.proceed()
            controller.advanceFrame()
            controller.pause()
            assertEquals(listOf(50), scores)
        }
    }

    @Test fun pauseDropsAimFreezesBounceAndCutsCommittedJumpOnMotionChange() {
        var time = 0L
        var off = false
        val controller = MoonController(Player("Mo", Picture.SHIP), true, { time }, { off }, {}, {})
        val game = controller.engine
        val right = game.run.current.choices.indexOf(game.run.current.answer)
        controller.begin()
        controller.aim(right)
        controller.pause()
        controller.resume()
        controller.release()
        assertNull(game.selected)
        controller.begin()
        controller.aim((right + 1) % 3)
        controller.release()
        time += Hop.JUMP.duration
        controller.advanceFrame()
        time += 100
        controller.pause()
        assertEquals(Hop.BOUNCE, game.phase)
        val progress = game.progress
        time += 60_000
        controller.resume()
        assertEquals(progress, game.progress, 0f)
        time += Hop.BOUNCE.duration - 100
        controller.advanceFrame()
        controller.proceed()
        controller.begin()
        controller.aim(right)
        controller.release()
        time += 300
        controller.pause()
        off = true
        controller.resume()
        controller.submit()
        assertEquals(Attempt.CORRECTED, game.outcome)
        assertEquals(1, game.cells)
        assertEquals(0, game.run.score)
    }
}
