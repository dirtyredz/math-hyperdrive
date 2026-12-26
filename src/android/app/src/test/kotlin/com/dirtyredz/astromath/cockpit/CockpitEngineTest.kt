package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.Op
import com.dirtyredz.astromath.math.Problem
import org.junit.Assert.*
import org.junit.Test

class CockpitEngineTest {
    private fun patrol(reduced: Boolean = false) = CockpitEngine(RunEngine(List(6) {
        Problem(3, Op.ADD, 4, listOf(8, 7, 5))
    }), 1, reduced).apply { resume(0) }

    private val engine = patrol(reduced = true)

    @Test fun skyKeepsMovingThroughMissAndTeachingButStopsOnPause() = with(patrol()) {
        val still = skyDrift(true)
        assertNull(still.trailOffset)
        fun moving(now: Long) {
            val before = skyDrift(false)
            tick(now)
            val after = skyDrift(false)
            assertTrue(before.x != after.x || before.y != after.y)
            assertEquals(elapsed * 134f / 25_000, checkNotNull(after.trailOffset), .001f)
            assertEquals(still, skyDrift(true))
        }
        moving(390)
        moving(500)
        val aimed = skyDrift(false)
        down(1, 0)
        up(1)
        assertEquals(aimed, skyDrift(false))
        moving(800)
        assertEquals(0L, age)
        missDrawn(800)
        moving(1300)
        assertEquals(100L, age)
        repeat(9) {
            missDrawn(elapsed)
            moving(elapsed + 100)
        }
        assertEquals(PASS_MS, age)
        missDrawn(elapsed)
        moving(2500)
        assertEquals(Phase.MISS, phase)
        moving(2800)
        assertEquals(Phase.RETRY, phase)
        moving(3050)
        moving(3300)
        assertTrue(teaching)
        moving(3500)
        val paused = skyDrift(false)
        pause()
        tick(7000)
        resume(8000)
        assertEquals(paused, skyDrift(false))
        proceed(false)
        assertEquals(paused, skyDrift(false))
        moving(8390)
        down(2, 1)
        up(2)
        assertEquals(Phase.CORRECTED, phase)
        moving(8590)
    }

    @Test fun hitJumpAndRevealShareTheSameSkyAsUninterruptedFlight() = with(patrol()) {
        val uninterrupted = patrol()
        fun advanceBy(ms: Long) {
            val before = skyDrift(false)
            tick(elapsed + ms)
            uninterrupted.tick(elapsed)
            val after = skyDrift(false)
            assertTrue(before.x != after.x || before.y != after.y)
            assertEquals(elapsed * 134f / 25_000 % 221f, checkNotNull(after.trailOffset), .001f)
            assertEquals(uninterrupted.skyDrift(false), skyDrift(false))
        }
        advanceBy(390)
        down(1, 1)
        up(1)
        advanceBy(200)
        assertEquals(Phase.HIT, phase)
        advanceBy(234)
        assertEquals(Phase.JUMP, phase)
        advanceBy(1100)
        assertEquals(Phase.AIM, phase)
        advanceBy(deadline)
        advanceBy(500)
        proceed(false)
        advanceBy(390)
        advanceBy(deadline)
        advanceBy(500)
        assertEquals(Phase.REVEAL, phase)
        assertTrue(teaching)
        advanceBy(200)
    }

    @Test fun arrivalRejectsHeldTouchesAndGivesTheWholeDeadline() = with(patrol()) {
        tick(389)
        assertEquals(Phase.ARRIVAL, phase)
        down(1, 1)
        tick(390)
        up(1)
        assertEquals(Phase.AIM, phase)
        assertEquals(0L, age)
        tick(25_389)
        assertEquals(Phase.AIM, phase)
        tick(25_390)
        assertEquals(Phase.RETRY, phase)
        tick(25_889)
        proceed(false)
        assertFalse(teaching)
        tick(25_890)
        proceed(false)
        assertEquals(Phase.ARRIVAL, phase)
        tick(26_280)
        assertEquals(Phase.AIM, phase)
        assertEquals(0L, age)
        tick(51_279)
        assertEquals(Phase.AIM, phase)
        tick(51_280)
        assertEquals(Phase.REVEAL, phase)
        tick(51_780)
        proceed(false)
        assertEquals(Phase.JUMP, phase)
        assertNull(success)
        assertEquals(0, displayScore)
        tick(52_879)
        assertEquals(0, run.index)
        tick(52_880)
        assertEquals(1, run.index)
        assertEquals(0L, age)
        tick(77_879)
        assertEquals(Phase.AIM, phase)
        tick(77_880)
        assertEquals(Phase.GAME_OVER, phase)
        tick(80_000)
        assertEquals(Phase.ARRIVAL, phase)
        tick(80_400)
        assertEquals(0L, age)
        tick(105_399)
        assertEquals(Phase.AIM, phase)
        tick(105_400)
        assertEquals(Phase.RETRY, phase)
    }

    @Test fun reducedHoldAndFinalRevealEndWithoutExtraArrival() = with(engine) {
        repeat(5) {
            down(1, 1)
            up(1)
            tick(elapsed + 434, true)
            tick(elapsed + 359, true)
            assertEquals(Phase.JUMP, phase)
            tick(elapsed + 1, true)
            assertEquals(Phase.AIM, phase)
        }
        repeat(2) {
            tick(elapsed + deadline)
            tick(elapsed + 500)
            proceed(it == 0)
        }
        assertEquals(Phase.DONE, phase)
        assertEquals(50, run.score)
    }

    @Test fun jumpPreviewsWithoutAcceptingTapsOrSpendingApproachTime() = with(engine) {
        down(1, 1)
        up(1)
        tick(433)
        assertEquals(Chain.SPLIT, chain())
        tick(434)
        assertEquals(Phase.JUMP, phase)
        assertEquals(0L, age)
        assertEquals(10, displayScore)
        assertEquals(0, run.index)
        assertNull(chain())
        tick(1533)
        down(2, 0)
        tick(1534)
        up(2)
        assertEquals(Phase.AIM, phase)
        assertEquals(1, run.index)
        assertEquals(0L, age)
        tick(26_533)
        assertEquals(Phase.AIM, phase)
        tick(26_534)
        assertEquals(Phase.RETRY, phase)
    }

    @Test fun previewDoesNotAnnounceAnswersAndAimRoundsTenthsUp() = with(patrol()) {
        assertFalse(description(false).contains("="))
        tick(390)
        assertTrue(description(false).contains("8, 7, 5"))
        tick(489)
        assertEquals("25.0 s", status())
        tick(490)
        assertEquals("24.9 s", status())
        down(1, 1)
        up(1)
        tick(1824)
        assertEquals(Attempt.FIRST, success)
        assertTrue(description(false).contains("= 7"))
        tick(2534)
        assertFalse(description(false).contains("="))
        assertEquals("NEXT QUESTION", status())
        tick(2924)
        assertEquals("2 / 6", wave())
        assertEquals("25.0 s", status())
    }

    @Test fun perfectPatrol() = with(engine) {
        repeat(6) {
            down(1, 1)
            up(1)
            assertEquals(Phase.HIT, phase)
            tick(elapsed + 650)
            if (it < 5) {
                assertEquals(Phase.JUMP, phase)
                tick(elapsed + 1100)
            }
            assertEquals(it + 1, run.index)
            assertEquals(if (it == 5) Phase.DONE else Phase.AIM, phase)
        }
        assertEquals(60, RunEngine.MAX_SCORE)
        assertEquals(RunEngine.MAX_SCORE, run.score)
        assertEquals(0, run.assisted)
    }

    @Test fun stallBeforeFirstDrawCannotSkipLaunch() = with(engine) {
        down(1, 0)
        up(1)
        tick(650)
        assertEquals(0L, age)
        tick(2100)
        assertEquals(Phase.MISS, phase)
        assertEquals(3, shield)
        assertEquals(0L, age)
        missDrawn(3100)
        tick(3116)
        assertEquals(16L, age)
        assertEquals(3116L, elapsed)
    }

    @Test fun midShotStallAndRepeatedTicksSpendOnlyOneDrawStep() = with(engine) {
        down(1, 2)
        up(1)
        repeat(4) {
            missDrawn(elapsed)
            tick(elapsed + 100)
        }
        missDrawn(elapsed)
        tick(1500)
        tick(2600)
        assertEquals(500L, age)
        assertEquals(Phase.MISS, phase)
        assertEquals(3, shield)
        val view = FlightGeometry(412f, 915f)
        val rock = view.project(fired, approach, false)
        assertTrue(checkNotNull(Miss(age, false).bolt(view, fired, approach)).y < rock.y - rock.radius)
        repeat(5) {
            missDrawn(elapsed)
            tick(elapsed + 100)
        }
        assertEquals(1000L, age)
        assertEquals(0f, Miss(age, false).travel, 0f)
        missDrawn(elapsed)
        tick(elapsed + 599)
        assertEquals(3, shield)
        tick(elapsed + 1)
        assertEquals(Phase.RETRY, phase)
        assertEquals(2, shield)
    }

    @Test fun disablingMotionDuringApproachCannotBringBackTheBeamOrHitTwice() = with(engine) {
        down(1, 0)
        up(1)
        drawShot()
        tick(1200)
        pause()
        resume(5000)
        assertNull(Miss(age, true).bolt(FlightGeometry(412f, 915f), fired, approach))
        tick(5000, reduced = true)
        assertEquals(Phase.RETRY, phase)
        tick(7000)
        assertEquals(2, shield)
    }

    private fun CockpitEngine.drawShot() {
        repeat(10) {
            missDrawn(elapsed)
            tick(elapsed + 100)
        }
        missDrawn(elapsed)
    }

    @Test fun eachImpactCostsOneShieldWithoutRecharging() = with(engine) {
        repeat(2) { miss ->
            down(1, 0)
            up(1)
            assertEquals("Missed! 3 + 4 = 7", missMessage)
            tick(elapsed + 1100)
            assertEquals(0L, age)
            drawShot()
            tick(elapsed + 599)
            proceed(true)
            assertEquals(Phase.MISS, phase)
            assertEquals(3 - miss, shield)
            tick(elapsed + 1)
            assertEquals(2 - miss, shield)
            tick(elapsed + 5000)
            assertEquals(2 - miss, shield)
            assertEquals(if (miss == 0) Phase.RETRY else Phase.REVEAL, phase)
            assertEquals(0, run.index)
            proceed(true)
            assertEquals(2 - miss, shield)
        }
        assertEquals(1, run.index)
        down(1, 1)
        up(1)
        tick(elapsed + 434)
        tick(elapsed + 1100)
        assertEquals(2, run.index)
        assertEquals(1, shield)
    }

    @Test fun thirdImpactEndsPatrolAndRestartsSameLevel() = with(engine) {
        val first = run.current
        down(1, 1)
        up(1)
        tick(434)
        tick(1534)
        repeat(3) {
            down(1, 0)
            up(1)
            drawShot()
            tick(elapsed + if (it == 2) 3000L else 600L)
            tick(elapsed + if (it < 2) 500L else 0L)
            proceed(true)
        }
        assertEquals(Phase.GAME_OVER, phase)
        assertEquals(0L, age)
        assertEquals(0, shield)
        assertEquals(2, run.index)
        assertEquals(10, run.score)
        down(2, 1)
        tick(elapsed + 1499)
        assertEquals(Phase.GAME_OVER, phase)
        tick(elapsed + 1)
        up(2)
        assertEquals(Phase.ARRIVAL, phase)
        tick(elapsed + 390)
        assertEquals(Phase.AIM, phase)
        assertEquals(3, shield)
        assertEquals(0, run.index)
        assertSame(first, run.current)
        assertEquals(0, run.score)
        assertNull(run.wrong)
        down(3, 1)
        up(3)
        assertEquals(Phase.HIT, phase)
        assertEquals(10, run.score)
    }

    @Test fun correctedShotDestroysTargetWithoutPoints() = with(engine) {
        down(1, 0)
        up(1)
        drawShot()
        tick(1600)
        tick(2100)
        proceed(true)
        down(2, 1)
        up(2)
        assertEquals(Phase.CORRECTED, phase)
        tick(2700)
        assertEquals(Attempt.CORRECTED, success)
        assertEquals(Phase.JUMP, phase)
        assertEquals(0, displayScore)
        tick(3800)
        assertEquals(Phase.AIM, phase)
        assertEquals(1, run.index)
        assertEquals(0, run.score)
    }

    @Test fun boundaryAndStaleGestures() = with(engine) {
        tick(24_999)
        down(1, 0)
        cancel()
        up(1)
        down(2, 0)
        cancel()
        down(2, 1)
        down(3, 2)
        up(3)
        assertEquals(Phase.AIM, phase)
        up(2)
        up(2)
        tick(25_433)
        tick(26_532)
        assertEquals(Phase.JUMP, phase)
        pause()
        tick(99_000)
        resume(99_000)
        down(4, 2)
        tick(99_001)
        up(4)
        assertEquals(Phase.AIM, phase)
        assertEquals(1, run.index)
        assertEquals(10, run.score)
    }

    @Test fun expiryCancelsReleaseAndRetryHasFullTime() = with(engine) {
        for (grade in 0..5) assertEquals(25_000L, approachDuration(grade))
        tick(24_999)
        down(1, 1)
        tick(25_000)
        up(1)
        tick(25_000)
        assertEquals(Phase.RETRY, phase)
        assertEquals(2, shield)
        assertNull(run.wrong)
        assertEquals("Time’s up! 3 + 4 = 7", missMessage)
        tick(25_500)
        proceed(true)
        up(1)
        tick(50_499)
        assertEquals(Phase.AIM, phase)
        down(2, 1)
        up(2)
        assertEquals(Phase.CORRECTED, phase)
        assertEquals(0, run.score)
        tick(100_000)
        assertEquals(Phase.JUMP, phase)
        assertEquals(0L, age)
        tick(110_000)
        assertEquals(Phase.AIM, phase)
        assertEquals(0L, age)
        assertEquals(2, shield)
    }

    @Test fun wrongThenTimeoutRevealsWithoutGuessing() = with(engine) {
        down(1, 2)
        up(1)
        drawShot()
        tick(1600)
        tick(2100)
        proceed(true)
        tick(27_100)
        assertEquals(Phase.REVEAL, phase)
        assertNull(run.wrong)
        assertEquals(1, shield)
        tick(27_600)
        proceed(true)
        assertEquals(Phase.AIM, phase)
        assertEquals(1, run.index)
    }

    @Test fun singleBeamSplitsToBothOtherFrozenTargets() = with(engine) {
        for (i in 0..2) {
            assertEquals(setOf(0, 1, 2) - i, setOf(fragmentTarget(i, 0), fragmentTarget(i, 1)))
        }
        tick(12_500)
        down(1, 1)
        up(1)
        assertEquals(Chain.BEAM, chain())
        tick(12_800)
        assertEquals(Chain.SPLIT, chain())
        assertEquals(0, displayScore)
        tick(13_000)
        assertEquals(10, displayScore)
        assertEquals(Phase.JUMP, phase)
        assertEquals(.5f, approach, 0f)
    }
}
