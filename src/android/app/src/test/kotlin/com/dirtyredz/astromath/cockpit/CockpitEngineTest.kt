package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.*
import org.junit.Assert.*
import org.junit.Test

class CockpitEngineTest {
    private fun patrol(reduced: Boolean = false, level: Int = 1) = CockpitEngine(RunEngine(List(6) {
        RankedProblem(PatrolMix.forPatrol(0)[it], Arithmetic(3, Op.ADD, 4), listOf(8, 7, 5))
    }), level, reduced).apply { resume(0) }

    // Tests that are not about drawing show every AIM view as soon as it exists.
    private fun CockpitEngine.shown(reduced: Boolean) = viewPresented(viewToken, Long.MAX_VALUE, reduced)
    private fun CockpitEngine.presented(now: Long) {
        tick(now)
        viewPresented(viewToken, now, reduced = false)
    }
    private fun CockpitEngine.step(now: Long, reduced: Boolean = false) {
        shown(reduced)
        tick(now, reduced)
        shown(reduced)
    }

    private fun CockpitEngine.finishRush() {
        assertEquals(Phase.MISS, phase)
        assertNull(run.wrong)
        repeat(12) {
            missDrawn(elapsed)
            step(elapsed + 50)
        }
    }

    private val engine = patrol(reduced = true)

    @Test fun answeringTimeStartsOnlyWhenTheAimViewIsDrawn() = with(patrol(reduced = true)) {
        tick(2_900)
        assertEquals(0L, age)
        assertEquals("25.0 s", status())
        presented(3_000)
        assertEquals(0L, age)
        // A stall after the first drawn frame is answering time.
        tick(5_000)
        assertEquals(2_000L, age)
        presented(6_000)
        tick(27_999)
        assertEquals(Phase.AIM, phase)
        tick(28_000, reduced = true)
        assertEquals(Phase.RETRY, phase)
    }

    // Presented at 3000, reported at 3600.
    private fun lateReport() = patrol(reduced = true).apply {
        listOf(100L, 2_900L, 3_400L, 3_600L).forEach { tick(it) }
        viewPresented(viewToken, 3_000, reduced = true)
    }

    @Test fun lateReportChargesFromThePresentedFrame() = with(lateReport()) {
        assertEquals(600L, age)
        assertEquals("24.4 s", status())
        assertEquals(3_600L, elapsed)
        viewPresented(viewToken, 3_000, reduced = true)
        assertEquals(600L, age)
        tick(27_999)
        assertEquals(Phase.AIM, phase)
        assertEquals("0.1 s", status())
        assertEquals(3, shield)
        tick(28_000, reduced = true)
        assertEquals(Phase.RETRY, phase)
        assertEquals(2, shield)
        assertNull(run.wrong)
        tick(28_400)
        assertEquals(2, shield)
    }

    @Test fun correctReleaseAtTheDeadlineStillExpires() {
        for ((release, expected) in listOf(27_999L to Phase.HIT, 28_000L to Phase.RETRY)) {
            with(lateReport()) {
                down(1, 1)
                tick(release, reduced = true)
                up(1)
                assertEquals(expected, phase)
            }
        }
    }

    @Test fun reportAfterTheDeadlineExpiresAtOnce() = with(patrol(reduced = true)) {
        tick(29_000)
        viewPresented(viewToken, 3_000, reduced = true)
        assertEquals(Phase.RETRY, phase)
        assertEquals(2, shield)
    }

    @Test fun everyNewAimViewWaitsForItsOwnDraw() = with(patrol()) {
        fun assertWaits() {
            assertEquals(Phase.AIM, phase)
            val before = age
            tick(elapsed + 3_000)
            assertEquals(before, age)
            presented(elapsed)
            tick(elapsed + 100)
            assertEquals(before + 100, age)
        }
        // Play, then resume with time already spent, with and without a Motion change.
        presented(0)
        tick(390)
        assertWaits()
        for (reduced in listOf(false, true)) {
            pause()
            resume(elapsed)
            tick(elapsed + 3_000, reduced)
            assertEquals(if (reduced) 200L else 100L, age)
            presented(elapsed)
            tick(elapsed + 100, reduced)
        }
        // Retry, then the jump to the next question.
        down(1, 0)
        up(1)
        missDrawn(elapsed)
        repeat(10) {
            tick(elapsed + 100)
            missDrawn(elapsed)
        }
        tick(elapsed + 600)
        tick(elapsed + 500)
        proceed(true)
        assertWaits()
        down(2, 1)
        up(2)
        tick(elapsed + 650)
        tick(elapsed + 1_100)
        assertWaits()
    }

    @Test fun arrivalRunsFromItsFirstPresentedFrameHoweverSlow() = with(patrol()) {
        // The first frame finishes at 144 and is reported at 200.
        tick(52)
        tick(200)
        assertEquals(0L, age)
        viewPresented(viewToken, 144, reduced = false)
        assertEquals(56L, age)
        tick(533)
        down(1, 1)
        up(1)
        assertEquals(Phase.ARRIVAL, phase)
        tick(534)
        assertEquals(Phase.AIM, phase)
        assertEquals(0L, age)
    }

    @Test fun pauseBeforeTheFirstArrivalFrameSpendsNothing() = with(patrol()) {
        val stale = viewToken
        tick(100)
        pause()
        resume(5_000)
        tick(5_100)
        viewPresented(stale, 50, reduced = false)
        assertEquals(0L, age)
        // Finished before the resume: charge from the resume only.
        viewPresented(viewToken, 50, reduced = false)
        assertEquals(100L, age)
        tick(5_389)
        assertEquals(Phase.ARRIVAL, phase)
        tick(5_390)
        assertEquals(Phase.AIM, phase)
    }

    @Test fun arrivalEndsTwoRefreshesEarlyAndStillLandsSettled() {
        for ((rate, end) in listOf(60f to 357L, 120f to 373L, 0f to 390L)) {
            with(patrol()) {
                refreshRate = rate
                presented(0)
                tick(end - 1)
                assertEquals(Phase.ARRIVAL, phase)
                assertTrue(arrivalDrawAge in 388L..389L)
                tick(end)
                assertEquals(Phase.AIM, phase)
                presented(end + 40)
                tick(end + 40 + deadline - 1)
                assertEquals(Phase.AIM, phase)
                tick(end + 40 + deadline)
                assertEquals(Phase.MISS, phase)
            }
        }
    }

    @Test fun skyKeepsMovingThroughMissAndTeachingButStopsOnPause() = with(patrol()) {
        val still = skyDrift(true)
        assertNull(still.trailOffset)
        fun moving(now: Long) {
            val before = skyDrift(false)
            step(now)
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
        step(7000)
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
            step(elapsed + ms)
            uninterrupted.step(elapsed)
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
        fun timeout() {
            advanceBy(deadline)
            repeat(12) {
                missDrawn(elapsed)
                advanceBy(50)
            }
            advanceBy(500)
        }
        timeout()
        proceed(false)
        advanceBy(390)
        timeout()
        assertEquals(Phase.REVEAL, phase)
        assertTrue(teaching)
        advanceBy(200)
    }

    @Test fun arrivalRejectsHeldTouchesAndGivesTheWholeDeadline() = with(patrol()) {
        step(389)
        assertEquals(Phase.ARRIVAL, phase)
        down(1, 1)
        step(390)
        up(1)
        assertEquals(Phase.AIM, phase)
        assertEquals(0L, age)
        step(25_389)
        assertEquals(Phase.AIM, phase)
        step(25_390)
        finishRush()
        assertEquals(Phase.RETRY, phase)
        step(elapsed + 499)
        proceed(false)
        assertFalse(teaching)
        step(elapsed + 1)
        proceed(false)
        assertEquals(Phase.ARRIVAL, phase)
        step(elapsed + 390)
        assertEquals(Phase.AIM, phase)
        assertEquals(0L, age)
        step(elapsed + deadline - 1)
        assertEquals(Phase.AIM, phase)
        step(elapsed + 1)
        finishRush()
        assertEquals(Phase.REVEAL, phase)
        step(elapsed + 500)
        proceed(false)
        assertEquals(Phase.JUMP, phase)
        assertNull(success)
        assertEquals(0, displayScore)
        step(elapsed + 1099)
        assertEquals(0, run.index)
        step(elapsed + 1)
        assertEquals(1, run.index)
        assertEquals(0L, age)
        step(elapsed + deadline - 1)
        assertEquals(Phase.AIM, phase)
        step(elapsed + 1)
        finishRush()
        assertEquals(Phase.GAME_OVER, phase)
        step(elapsed + 2120)
        assertEquals(Phase.ARRIVAL, phase)
        step(elapsed + 400)
        assertEquals(0L, age)
        step(elapsed + deadline - 1)
        assertEquals(Phase.AIM, phase)
        step(elapsed + 1)
        finishRush()
        assertEquals(Phase.RETRY, phase)
    }

    @Test fun reducedHoldAndFinalRevealEndWithoutExtraArrival() = with(engine) {
        repeat(5) {
            down(1, 1)
            up(1)
            step(elapsed + 434, true)
            step(elapsed + 359, true)
            assertEquals(Phase.JUMP, phase)
            step(elapsed + 1, true)
            assertEquals(Phase.AIM, phase)
        }
        repeat(2) {
            step(elapsed + deadline, reduced = true)
            step(elapsed + 500)
            proceed(it == 0)
        }
        assertEquals(Phase.DONE, phase)
        assertEquals(50, run.score)
    }

    @Test fun jumpPreviewsWithoutAcceptingTapsOrSpendingApproachTime() = with(engine) {
        down(1, 1)
        up(1)
        step(433)
        assertEquals(Chain.SPLIT, chain())
        step(434)
        assertEquals(Phase.JUMP, phase)
        assertEquals(0L, age)
        assertEquals(10, displayScore)
        assertEquals(0, run.index)
        assertNull(chain())
        step(1533)
        val preview = run.next
        down(2, 0)
        step(1534)
        up(2)
        assertEquals(Phase.AIM, phase)
        assertSame(preview, run.current)
        assertEquals(1, run.index)
        assertEquals(0L, age)
        step(26_533)
        assertEquals(Phase.AIM, phase)
        step(26_534)
        assertEquals(Phase.MISS, phase)
    }

    @Test fun previewDoesNotAnnounceAnswersAndAimRoundsTenthsUp() = with(patrol()) {
        assertFalse(description(false).contains("="))
        step(390)
        assertTrue(description(false).contains("8, 7, 5"))
        step(489)
        assertEquals("25.0 s", status())
        step(490)
        assertEquals("24.9 s", status())
        down(1, 1)
        up(1)
        step(1824)
        assertEquals(Attempt.FIRST, success)
        assertTrue(description(false).contains("= 7"))
        step(2534)
        assertFalse(description(false).contains("="))
        assertEquals("NEXT QUESTION", status())
        step(2924)
        assertEquals("2 / 6", wave())
        assertEquals("25.0 s", status())
    }

    @Test fun clearDescriptionWaitsForTheBursts() {
        for (corrected in listOf(false, true)) with(patrol(reduced = true)) {
            repeat(6) { index ->
                if (corrected && (index == 0 || index == 5)) {
                    step(elapsed + deadline, reduced = true)
                    step(elapsed + 500)
                    proceed(true)
                }
                down(1, 1)
                up(1)
                val clearAt = elapsed + if (phase == Phase.CORRECTED) 600L else 434L
                assertEquals("Sum Patrol", description(false))
                step(clearAt - 1)
                assertEquals("Sum Patrol", description(false))
                step(clearAt)
                assertEquals("All clear! 3 + 4 = 7", description(false))
                if (index < 5) {
                    assertEquals(Phase.JUMP, phase)
                    step(elapsed + 1100)
                } else {
                    assertEquals(Chain.CLEAR, chain())
                }
            }
        }
    }

    @Test fun continueAfterRevealDoesNotAnnounceAClear() = with(engine) {
        repeat(2) {
            step(elapsed + deadline, reduced = true)
            step(elapsed + 500)
            proceed(it == 0)
        }
        assertEquals(Phase.JUMP, phase)
        assertEquals("Next question.", description(false))
    }

    @Test fun perfectPatrol() = with(engine) {
        repeat(6) {
            down(1, 1)
            up(1)
            assertEquals(Phase.HIT, phase)
            step(elapsed + 650)
            if (it < 5) {
                assertEquals(Phase.JUMP, phase)
                step(elapsed + 1100)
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
        step(650)
        assertEquals(0L, age)
        step(2100)
        assertEquals(Phase.MISS, phase)
        assertEquals(3, shield)
        assertEquals(0L, age)
        missDrawn(3100)
        step(3116)
        assertEquals(16L, age)
        assertEquals(3116L, elapsed)
    }

    @Test fun midShotStallAndRepeatedTicksSpendOnlyOneDrawStep() = with(engine) {
        down(1, 2)
        up(1)
        repeat(4) {
            missDrawn(elapsed)
            step(elapsed + 100)
        }
        missDrawn(elapsed)
        step(1500)
        step(2600)
        assertEquals(2, fired)
        assertEquals(500L, age)
        assertEquals(Phase.MISS, phase)
        assertEquals(3, shield)
        val view = FlightGeometry(412f, 915f)
        val rock = view.project(fired, approach, false)
        assertTrue(checkNotNull(Miss(age, false).bolt(view, fired, approach)).y < rock.y - rock.radius)
        repeat(5) {
            missDrawn(elapsed)
            step(elapsed + 100)
        }
        assertEquals(1000L, age)
        missDrawn(elapsed)
        step(elapsed + 599)
        assertEquals(3, shield)
        step(elapsed + 1)
        assertEquals(Phase.RETRY, phase)
        assertEquals(2, shield)
    }

    @Test fun wrongShotStartsTheAsteroidAcceleratingWithTheBolt() = with(engine) {
        down(1, 0)
        up(1)
        missDrawn(elapsed)
        val frames = List(90) {
            step(elapsed + 16)
            missDrawn(elapsed)
            age to Miss(age, false).travel
        }
        val started = frames.first { it.second > 0f }.first
        assertTrue("asteroid started $started ms after the shot", started <= 16)
        val gains = frames.map { it.second }.zipWithNext { a, b -> b - a }
        assertTrue(gains.zipWithNext().all { (a, b) -> b > a })
    }

    @Test fun disablingMotionDuringApproachCannotBringBackTheBeamOrHitTwice() = with(engine) {
        down(1, 0)
        up(1)
        drawShot()
        step(1200)
        pause()
        resume(5000)
        assertNull(Miss(age, true).bolt(FlightGeometry(412f, 915f), fired, approach))
        step(5000, reduced = true)
        assertEquals(Phase.RETRY, phase)
        step(7000)
        assertEquals(2, shield)
    }

    private fun CockpitEngine.drawShot() {
        repeat(10) {
            missDrawn(elapsed)
            step(elapsed + 100)
        }
        missDrawn(elapsed)
    }

    @Test fun eachImpactCostsOneShieldWithoutRecharging() = with(engine) {
        repeat(2) { miss ->
            down(1, 0)
            up(1)
            assertEquals("Missed! 3 + 4 = 7", missMessage)
            step(elapsed + 1100)
            assertEquals(0L, age)
            drawShot()
            step(elapsed + 599)
            proceed(true)
            assertEquals(Phase.MISS, phase)
            assertEquals(3 - miss, shield)
            step(elapsed + 1)
            assertEquals(2 - miss, shield)
            step(elapsed + 5000)
            assertEquals(2 - miss, shield)
            assertEquals(if (miss == 0) Phase.RETRY else Phase.REVEAL, phase)
            assertEquals(0, run.index)
            proceed(true)
            assertEquals(2 - miss, shield)
        }
        assertEquals(1, run.index)
        down(1, 1)
        up(1)
        step(elapsed + 434)
        step(elapsed + 1100)
        assertEquals(2, run.index)
        assertEquals(1, shield)
    }

    @Test fun thirdImpactEndsPatrolAndRestartsSameLevel() = with(engine) {
        val first = run.current
        down(1, 1)
        up(1)
        step(434)
        step(1534)
        repeat(3) {
            down(1, 0)
            up(1)
            drawShot()
            step(elapsed + if (it == 2) 3000L else 600L)
            step(elapsed + if (it < 2) 500L else 0L)
            proceed(true)
        }
        assertEquals(Phase.GAME_OVER, phase)
        assertEquals(0L, age)
        assertEquals(0, shield)
        assertEquals(2, run.index)
        assertEquals(10, run.score)
        down(2, 1)
        step(elapsed + 1499)
        assertEquals(Phase.GAME_OVER, phase)
        step(elapsed + 1)
        up(2)
        assertEquals(Phase.ARRIVAL, phase)
        step(elapsed + 390)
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
        step(1600)
        step(2100)
        proceed(true)
        down(2, 1)
        up(2)
        assertEquals(Phase.CORRECTED, phase)
        step(2700)
        assertEquals(Attempt.CORRECTED, success)
        assertEquals(Phase.JUMP, phase)
        assertEquals(0, displayScore)
        step(3800)
        assertEquals(Phase.AIM, phase)
        assertEquals(1, run.index)
        assertEquals(0, run.score)
    }

    @Test fun boundaryAndStaleGestures() = with(engine) {
        step(24_999)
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
        step(25_433)
        step(26_532)
        assertEquals(Phase.JUMP, phase)
        pause()
        step(99_000)
        resume(99_000)
        down(4, 2)
        step(99_001)
        up(4)
        assertEquals(Phase.AIM, phase)
        assertEquals(1, run.index)
        assertEquals(10, run.score)
    }

    @Test fun eachRankExpiresAtItsDeadlineInBothMotionModes() {
        for (level in 1..52) for (reduced in listOf(false, true)) {
            with(patrol(reduced, level)) {
                val start = if (reduced) 0L else Phase.ARRIVAL.duration
                step(start, reduced)
                val duration = maxOf(20_000L, 25_000L - 100L * (level - 1))
                assertEquals(duration, deadline)
                step(start + duration - 1, reduced)
                assertEquals(Phase.AIM, phase)
                step(start + duration, reduced)
                if (!reduced) finishRush()
                assertEquals(Phase.RETRY, phase)
                assertEquals(2, shield)
            }
        }
    }

    @Test fun expiryCancelsReleaseAndRetryHasFullTime() = with(engine) {
        step(24_999)
        down(1, 1)
        step(25_000, reduced = true)
        up(1)
        step(25_000, reduced = true)
        assertEquals(Phase.RETRY, phase)
        assertEquals(2, shield)
        assertNull(run.wrong)
        assertEquals("Time’s up! 3 + 4 = 7", missMessage)
        step(25_500)
        proceed(true)
        up(1)
        step(50_499)
        assertEquals(Phase.AIM, phase)
        down(2, 1)
        up(2)
        assertEquals(Phase.CORRECTED, phase)
        assertEquals(0, run.score)
        step(100_000)
        assertEquals(Phase.JUMP, phase)
        assertEquals(0L, age)
        step(110_000)
        assertEquals(Phase.AIM, phase)
        assertEquals(0L, age)
        assertEquals(2, shield)
    }

    @Test fun wrongThenTimeoutRevealsWithoutGuessing() = with(engine) {
        down(1, 2)
        up(1)
        drawShot()
        step(1600)
        step(2100)
        proceed(true)
        step(27_100)
        finishRush()
        assertEquals(Phase.REVEAL, phase)
        assertNull(run.wrong)
        assertEquals(1, shield)
        step(elapsed + 500)
        proceed(true)
        assertEquals(Phase.AIM, phase)
        assertEquals(1, run.index)
    }

    @Test fun singleBeamSplitsToBothOtherFrozenTargets() = with(engine) {
        for (i in 0..2) {
            assertEquals(setOf(0, 1, 2) - i, setOf(fragmentTarget(i, 0), fragmentTarget(i, 1)))
        }
        step(12_500)
        down(1, 1)
        up(1)
        assertEquals(Chain.BEAM, chain())
        step(12_800)
        assertEquals(Chain.SPLIT, chain())
        assertEquals(0, displayScore)
        step(13_000)
        assertEquals(10, displayScore)
        assertEquals(Phase.JUMP, phase)
        assertEquals(.5f, approach, 0f)
    }
}
