package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.bonus.*
import com.dirtyredz.astromath.storage.BonusReceipt
import com.dirtyredz.astromath.storage.PlayerStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test

class RushSessionTest {
    private val guest = GameViewModelTest.Guest()
    private val attempts = mutableListOf<BonusReceipt>()
    private var fail = false
    private val store = object : PlayerStore by guest {
        override fun saveBonus(receipt: BonusReceipt): Long? {
            attempts.add(receipt)
            return if (fail) null else 8L * attempts.distinct().size
        }
    }
    private var time = 0L
    private val vm = GameViewModel(store, { time }, Dispatchers.Unconfined, CoroutineScope(Dispatchers.Unconfined))
    private val rush get() = vm.game as RushController
    private val engine get() = rush.engine

    private fun launch() {
        vm.visibility(true)
        vm.startRush()
        rush.startFlight()
    }

    private fun choose(correct: Boolean = true) {
        val lane = engine.ring.choices.indexOf(engine.ring.answer)
        rush.steer(if (correct) lane else (lane + 1) % 3, rush.gesture)
        rush.fly()
        rush.fly()
    }

    private fun lastCrossing() {
        repeat(7) {
            choose()
            time += Wave.CROSS.duration
            rush.advanceFrame()
            time += Wave.MATCH.duration
            rush.advanceFrame()
        }
        choose()
        time += Wave.CROSS.duration
    }

    @Test fun pauseAtEighthCrossingSettlesExactlyOnceAndReplayUsesANewReceipt() {
        launch()
        val before = vm.session
        lastCrossing()
        vm.pause()
        vm.pause()
        vm.visibility(false)
        vm.visibility(true)
        rush.advanceFrame()
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(rush.receipt, attempts.single())
        assertEquals(before.copy(bonusStars = 8), vm.session)
        vm.start()
        assertEquals(Wave.INTRO, engine.phase)
        assertNotEquals(attempts.single().flight, rush.receipt.flight)
        rush.startFlight()
        lastCrossing()
        rush.advanceFrame()
        assertEquals(Wave.MATCH, engine.phase)
        vm.visibility(false)
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(before.copy(bonusStars = 16), vm.session)
        assertEquals(2, attempts.size)
        assertTrue(guest.attempts.isEmpty())
    }

    @Test fun backgroundAtLastCrossingAndFailedSaveRetryReuseTheFlight() {
        launch()
        lastCrossing()
        fail = true
        vm.visibility(false)
        assertEquals(Screen.FAILED, vm.screen)
        assertEquals(0L, vm.session.bonusStars)
        vm.visibility(true)
        fail = false
        vm.retry()
        vm.retry()
        assertEquals(2, attempts.size)
        assertSame(attempts.first(), attempts.last())
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(8L, vm.session.bonusStars)
    }

    @Test fun motionOffBanksAllEightCorrectedRingsOnlyAfterTheLastMatch() {
        vm.configure(vm.settings.copy(reduced = true))
        launch()
        repeat(8) { i ->
            val ring = engine.ring
            choose(false)
            vm.pause()
            assertEquals(Wave.WRONG, engine.phase)
            vm.resume()
            rush.retry()
            assertSame(ring, engine.ring)
            choose()
            assertEquals(i + 1, engine.matches)
            assertEquals(Wave.MATCH, engine.phase)
            assertTrue(attempts.isEmpty())
            time += 5000
            rush.advanceFrame()
        }
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(8L, vm.session.bonusStars)
        assertEquals(1, attempts.size)
        assertEquals(0L, engine.motion)
        assertTrue(guest.attempts.isEmpty())
    }

    @Test fun committedCrossingFreezesBeforeTheLastMillisecond() {
        launch()
        lastCrossing()
        time--
        vm.pause()
        assertEquals(Screen.PAUSE, vm.screen)
        assertTrue(attempts.isEmpty())
        time += 50000
        vm.resume()
        rush.advanceFrame()
        assertEquals(7, engine.matches)
        time++
        vm.visibility(false)
        assertEquals(8, engine.matches)
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(1, attempts.size)
    }

    @Test fun expiryRequiresRetryAndKeepsTrioUntilCorrected() {
        launch()
        val first = engine.ring
        val old = rush.gesture
        rush.steer(first.choices.indexOf(first.answer), old)
        time += 4400
        rush.fly()
        assertEquals(Wave.WRONG, engine.phase)
        assertNull(engine.chosen)
        assertFalse(engine.locked)
        assertEquals("Missed the rings!", engine.failureHeading)
        time += 50000
        rush.advanceFrame()
        assertEquals(Wave.WRONG, engine.phase)
        assertEquals(0, engine.matches)
        rush.retry()
        rush.steer(1, old)
        assertNull(engine.lane)
        assertSame(first, engine.ring)
        assertEquals(0f, engine.depth, 0f)
        choose(false)
        assertTrue(engine.locked)
        val wrong = engine.lane
        rush.steer((wrong!! + 1) % 3, rush.gesture)
        assertEquals(Wave.CROSS, engine.phase)
        time += Wave.CROSS.duration - 1
        vm.pause()
        assertEquals(0, engine.matches)
        time += 50000
        vm.configure(vm.settings.copy(reduced = true))
        vm.resume()
        assertEquals(Wave.WRONG, engine.phase)
        assertEquals(wrong, engine.lane)
        vm.visibility(false)
        rush.retry()
        vm.visibility(true)
        repeat(3) {
            assertEquals(Wave.WRONG, engine.phase)
            rush.retry()
            assertNull(engine.lane)
            assertSame(first, engine.ring)
            choose(false)
        }
        rush.retry()
        choose()
        assertEquals(1, engine.matches)
        vm.pause()
        vm.hub()
        assertEquals(Screen.HUB, vm.screen)
        assertTrue(attempts.isEmpty())
    }
}
