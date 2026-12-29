package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.freight.*
import com.dirtyredz.astromath.storage.PlayerStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.junit.Assert.*
import org.junit.Test

class FreightSessionTest {
    private class Store(val guest: GameViewModelTest.Guest = GameViewModelTest.Guest()) : PlayerStore by guest {
        val writes = mutableListOf<RunCommit>()
        private var committed: CommittedRun? = null

        override fun complete(run: RunCommit): CommittedRun? {
            writes.add(run)
            if (guest.unavailable) return null
            return committed?.takeIf { it.receipt == run } ?: guest.complete(run).also { committed = it }
        }
    }

    private class Round(delayed: Boolean = false) {
        val store = Store().apply { guest.profile = guest.profile.copy(savedPatrols = 5) }
        private val scope = CoroutineScope(Dispatchers.Unconfined)
        private val queue = ArrayDeque<Runnable>()
        var time = 0L
        val vm = GameViewModel(store, { time }, if (delayed) queuedIo(queue) else Dispatchers.Unconfined, scope)
        val game: FreightController
        val engine get() = game.engine

        init {
            drain()
            vm.visibility(true)
            vm.startFreight()
            game = vm.game as FreightController
            repeat(5) {
                game.submitRoute()
                finishPhase()
                finishPhase()
            }
            assertEquals(5, engine.cars)
        }

        fun drain() {
            while (queue.isNotEmpty()) queue.removeFirst().run()
        }

        fun clear() = scope.cancel()

        fun frame() {
            game.presented(engine.token)
            time += 50
            game.advanceFrame()
        }

        fun finishPhase() {
            val phase = engine.phase
            repeat(30) {
                frame()
                if (engine.phase != phase) return
            }
            error("Stuck in $phase")
        }

        fun miss() {
            game.submitRoute(wrong = true)
            repeat(3) { finishPhase() }
        }

        fun finishPractice() {
            while (engine.phase != FreightPhase.LESSON) finishPhase()
            game.presented(engine.token)
            game.tryAgain(engine.token)
            game.submitRoute()
            finishPhase()
            finishPhase()
        }
    }

    @Test fun pauseAndHomeFreezeEntryUntilTheLastLoadIsInsideAndLocked() {
        for (home in listOf(false, true)) with(Round()) {
            game.submitRoute()
            repeat(9) { frame() }
            if (home) vm.visibility(false) else vm.pause()
            time += 60_000
            game.advanceFrame()
            assertEquals(if (home) Screen.FLIGHT else Screen.PAUSE, vm.screen)
            assertEquals(60, store.writes.single().score)
            if (home) vm.visibility(true) else vm.resume()
            game.advanceFrame()
            assertEquals(450L, engine.elapsed)
            assertEquals(FreightPhase.CHECK, engine.phase)
            finishPhase()
            assertEquals(FreightPhase.LOCKED, engine.phase)
            assertEquals(Screen.FLIGHT, vm.screen)
            finishPhase()
            assertEquals(Screen.RESULTS, vm.screen)
            assertSame(store.writes.first(), store.writes.last())
            assertEquals(1, store.guest.attempts.size)
        }
    }

    @Test fun pauseAndHomeProtectSixthWithoutCuttingShortAnyRejectionPhase() {
        for (home in listOf(false, true)) for (skip in 0..2) with(Round()) {
            miss()
            game.submitRoute(wrong = true)
            repeat(skip) { finishPhase() }
            frame()
            val phase = listOf(FreightPhase.CHECK, FreightPhase.SPILL, FreightPhase.BACK_OUT)[skip]
            val elapsed = engine.elapsed
            val load = engine.submitted
            if (home) vm.visibility(false) else vm.pause()
            time += 60_000
            game.advanceFrame()
            assertEquals(if (home) Screen.FLIGHT else Screen.PAUSE, vm.screen)
            assertEquals(50, store.writes.single().score)
            assertEquals(6, vm.player.savedPatrols)
            if (home) vm.visibility(true) else vm.resume()
            game.advanceFrame()
            assertEquals(phase, engine.phase)
            assertEquals(elapsed, engine.elapsed)
            assertSame(load, engine.submitted)
            finishPractice()
            assertEquals(Screen.RESULTS, vm.screen)
            assertEquals("planet-catch", vm.result.receipt.launch.activity)
            assertEquals(50, vm.result.credit)
            assertSame(store.writes.first(), store.writes[1])
            assertEquals(1, store.guest.attempts.size)
            assertTrue(vm.result.promoted)
            vm.start()
            val replay = vm.game as FreightController
            assertNotSame(game, replay)
            assertEquals(6, replay.player.savedPatrols)
            assertEquals(2, replay.player.rank.level)
            assertEquals(0, replay.engine.cars)
        }
    }

    @Test fun quietFailureDoesNotNavigateAndNormalRetryKeepsReceipt() = with(Round()) {
        store.guest.unavailable = true
        miss()
        game.submitRoute(wrong = true)
        vm.pause()
        assertEquals(Screen.PAUSE, vm.screen)
        vm.resume()
        finishPractice()
        assertEquals(Screen.FAILED, vm.screen)
        store.guest.unavailable = false
        vm.retry()
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(3, store.writes.size)
        store.writes.forEach { assertSame(vm.pending, it) }
    }

    @Test fun failedQuietSaveHoldsHubUntilRetryCommitsTheReceiptOnce() = with(Round()) {
        store.guest.unavailable = true
        miss()
        game.submitRoute(wrong = true)
        vm.pause()
        vm.hub()
        assertEquals(Screen.FAILED, vm.screen)
        assertTrue(store.guest.attempts.isEmpty())
        store.guest.unavailable = false
        vm.retry()
        assertEquals(Screen.HUB, vm.screen)
        assertEquals(6, vm.player.savedPatrols)
        assertSame(store.writes.first(), store.guest.attempts.single())
        store.writes.forEach { assertSame(store.writes.first(), it) }
    }

    @Test fun delayedSuccessPrecedesHubReloadAndSurvivesScopeCancellation() {
        for (exit in listOf("hub", "clear", "finish")) with(Round(delayed = true)) {
            game.submitRoute()
            vm.pause()
            assertTrue(store.writes.isEmpty())
            when (exit) {
                "hub" -> {
                    vm.hub()
                    assertEquals(Screen.LOADING, vm.screen)
                }
                "clear" -> clear()
                else -> {
                    vm.resume()
                    finishPhase()
                    finishPhase()
                    assertEquals(Screen.SAVING, vm.screen)
                }
            }
            drain()
            assertEquals(60, store.guest.attempts.single().score)
            if (exit == "hub") {
                assertEquals(Screen.HUB, vm.screen)
                assertEquals(6, vm.player.savedPatrols)
            }
            if (exit == "finish") assertEquals(Screen.RESULTS, vm.screen)
        }
    }

    @Test fun firstMissIsStillUnresolvedOnExit() = with(Round()) {
        game.submitRoute(wrong = true)
        vm.pause()
        vm.hub()
        assertEquals(Screen.HUB, vm.screen)
        assertTrue(store.writes.isEmpty())
    }

    @Test fun motionOffOnHomeKeepsBothStillsThenProtectsPractice() = with(Round()) {
        miss()
        game.submitRoute(wrong = true)
        vm.visibility(false)
        vm.configure(vm.settings.copy(reduced = true))
        vm.visibility(true)
        for (phase in listOf(FreightPhase.SPILL, FreightPhase.BACK_OUT)) {
            game.presented(engine.token)
            time += 60_000
            game.advanceFrame()
            assertEquals(phase, engine.phase)
            game.next(engine.token)
        }
        assertEquals(FreightPhase.LESSON, engine.phase)
        game.presented(engine.token)
        game.tryAgain(engine.token)
        vm.pause()
        assertEquals(50, store.writes.single().score)
        vm.resume()
        game.submitRoute()
        finishPhase()
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(6, vm.player.savedPatrols)
    }
}
