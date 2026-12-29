package com.dirtyredz.astromath.freight

import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.*
import org.junit.Assert.*
import org.junit.Test

class FreightEngineTest {
    private fun engine(still: Boolean = false, target: Int = 13): FreightEngine {
        val question = RankedProblem(PatrolMix.forPatrol(0).first(),
            Arithmetic(target, Op.ADD, 0), listOf(target, target + 1, target + 2))
        return FreightEngine(RunEngine(List(6) { question }), still)
    }

    private fun FreightEngine.submit(wrong: Boolean = false, side: Boolean = false) {
        board.path(side, wrong).forEach { move(it) }
        assertEquals(board.dock, train.head)
        assertNotNull(submitted)
    }

    private fun FreightEngine.play(ms: Int) {
        presented(token)
        repeat(ms / 50) { tick(50) }
        if (ms % 50 != 0) tick((ms % 50).toLong())
    }

    private fun FreightEngine.stillRejection() {
        assertEquals(FreightPhase.SPILL, phase)
        play(2000)
        next()
        assertEquals(FreightPhase.BACK_OUT, phase)
        next()
        assertEquals(FreightPhase.BACK_OUT, phase)
        play(2000)
        next()
    }

    @Test fun checkSpillAndReverseRequireSeparateDrawsAndDiscardOvershoot() = with(engine()) {
        val original = board
        submit(wrong = true)
        assertEquals(Attempt.RETRY, outcome)
        assertEquals(listOf(10, 3, 2), submitted?.crates?.sortedDescending())
        assertTrue(checkNotNull(submitted).tooMuch)
        val load = submitted
        move(Direction.DOWN)
        tick(60_000)
        assertEquals(0L, elapsed)
        play(899)
        assertEquals(FreightPhase.CHECK, phase)
        tick(60_000)
        assertEquals(FreightPhase.SPILL, phase)
        tick(60_000)
        assertEquals(0L, elapsed)
        presented(token)
        tick(60_000)
        assertEquals(50L, elapsed)
        play(949)
        assertEquals(FreightPhase.SPILL, phase)
        tick(1)
        assertEquals(FreightPhase.BACK_OUT, phase)
        assertEquals(board.dock, train.head)
        assertEquals(Cell(2, 1), train.behind(1))
        assertEquals(Cell(if (board.reflected) 1 else 3, 1), train.behind(2))
        play(400)
        assertEquals(1f, reverseSteps, 0f)
        play(400)
        assertEquals(2f, reverseSteps, 0f)
        play(399)
        assertSame(load, submitted)
        tick(1)
        assertEquals(FreightPhase.DRIVING, phase)
        assertSame(original, board)
        assertFalse(assisted)
        assertEquals(board.start, train.head)
        assertEquals(board.crates, train.crates)
        assertTrue(run.canRetry)
    }

    @Test fun motionChangesKeepRejectedLoadAndOutsideStillBeforeCorrection() = with(engine()) {
        repeat(6) { move(Direction.UP) }
        assertEquals(3, submitted?.total)
        assertFalse(checkNotNull(submitted).tooMuch)
        play(900)
        play(300)
        settle()
        motionOff(true)
        play(1000)
        assertEquals(300L, elapsed)
        next()
        assertEquals(2f, reverseSteps, 0f)
        motionOff(false)
        assertEquals(2f, reverseSteps, 0f)
        play(399)
        assertEquals(FreightPhase.BACK_OUT, phase)
        tick(1)
        assertEquals(FreightPhase.DRIVING, phase)
        submit(side = true)
        assertEquals(Attempt.CORRECTED, outcome)
        assertEquals(0, run.score)
        play(900)
        play(1399)
        assertEquals(FreightPhase.LOCKED, phase)
        tick(1)
        assertEquals(1, run.index)
        assertEquals(1, cars)
    }

    @Test fun secondMissResolvesOnceAndPracticeRepeatsWithoutAnotherLesson() = with(engine(true)) {
        repeat(6) { index ->
            val original = board
            submit(wrong = true)
            stillRejection()
            submit(wrong = true)
            assertEquals(Attempt.REVEAL, outcome)
            stillRejection()
            assertEquals(FreightPhase.LESSON, phase)
            play(5000)
            tryAgain()
            assertTrue(assisted)
            assertSame(original, board)
            assertEquals(index == 5, finalResolved)
            submit(wrong = true)
            stillRejection()
            assertEquals(FreightPhase.DRIVING, phase)
            assertTrue(assisted)
            assertSame(original, board)
            submit()
            assertEquals(Attempt.REVEAL, outcome)
            assertEquals(FreightPhase.LOCKED, phase)
            assertEquals(index + 1, cars)
            play(1400)
        }
        assertTrue(done)
        assertEquals(0, run.score)
        settle()
        tick(60_000)
        assertEquals(6, run.index)
    }

    @Test fun arrivalResolvesTheScoreButShowsTheAwardOnlyAfterEntry() = with(engine()) {
        submit()
        assertEquals(10, run.score)
        assertEquals(0, displayScore)
        play(899)
        assertEquals(0, displayScore)
        tick(1)
        assertEquals(10, displayScore)
        assertEquals(FreightPhase.LOCKED, phase)
    }

    @Test fun zeroCargoCountsAndCorrectStillAdvancesWithoutNext() = with(engine(true, 0)) {
        assertTrue(Delivery(emptyList(), 0).correct)
        repeat(6) {
            submit()
            assertEquals(listOf(0, 0), submitted?.crates)
            assertFalse(needsNext)
            play(1399)
            assertEquals(FreightPhase.LOCKED, phase)
            tick(1)
        }
        assertTrue(done)
        assertEquals(60, run.score)
    }
}
