package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.cockpit.Phase
import com.dirtyredz.astromath.catching.*
import com.dirtyredz.astromath.moon.*
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.storage.PlayerStore
import com.dirtyredz.astromath.shop.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import org.junit.Assert.*
import org.junit.Test

internal val GameViewModel.flight get() = game as com.dirtyredz.astromath.cockpit.PatrolController

class GameViewModelTest {
    internal class Guest : PlayerStore {
        var profile = Player("Guest", Picture.SHIP)
        var device = DeviceSettings(muted = true)
        val scores = mutableMapOf<Int, Int>()
        var unavailable = false
        var loadFailed = false
        val attempts = mutableListOf<RunCommit>()
        override fun saveBonus(receipt: com.dirtyredz.astromath.storage.BonusReceipt): Long? = error("Unexpected bonus")
        override fun settings() = device
        override fun configure(settings: DeviceSettings) { device = settings }
        override fun load(): PlayerSession? {
            if (loadFailed) return null
            val points = scores[profile.rank.grade]
            val records = if (unavailable || points == null) emptyMap() else mapOf(profile.id to points)
            return PlayerSession(profile, listOf(profile), records, shop = shop)
        }
        override fun select(id: String) = load()
        override fun save(player: Player): PlayerSession? {
            profile = player
            return load()
        }
        override fun complete(run: RunCommit): CommittedRun? {
            attempts.add(run)
            if (unavailable) return null
            val grade = run.launch.grade
            val previous = scores[grade] ?: 0
            val best = maxOf(run.score, previous)
            scores[grade] = best
            profile = profile.copy(savedPatrols = profile.savedPatrols + 1)
            return CommittedRun(run, best, best > previous, checkNotNull(load()))
        }
        var shop = Shop()
        var shopWrites = 0
        override fun updateShop(pilot: String, item: Sidekick, action: ShopAction): PlayerSession? {
            assertEquals(profile.id, pilot)
            shopWrites++
            if (unavailable) return null
            shop = when (action) {
                ShopAction.BUY -> shop.copy(balance = shop.balance - item.price, owned = shop.owned + item)
                ShopAction.EQUIP -> shop.copy(equipped = item)
            }
            return load()
        }
        override val queue = kotlinx.coroutines.sync.Mutex()
    }

    private val store = Guest()
    private var time = 0L
    private fun queuedIo(queue: ArrayDeque<Runnable>) = object : kotlinx.coroutines.CoroutineDispatcher() {
        override fun dispatch(context: kotlin.coroutines.CoroutineContext, block: Runnable) {
            queue.addLast(block)
        }
    }

    private fun session() = GameViewModel(store, { time }, Dispatchers.Unconfined,
        CoroutineScope(Dispatchers.Unconfined))

    private fun GameViewModel.customize(value: Cadet) {
        navigate(Screen.LOCKER)
        navigate(Screen.CUSTOMIZE)
        savePilot(player.copy(cadet = value))
        hub()
    }

    private fun settle(vm: GameViewModel) {
        if (!vm.settings.reduced) {
            assertEquals(Phase.ARRIVAL, vm.flight.phase)
            vm.shown()
            time += Phase.ARRIVAL.duration
            vm.flight.advanceFrame()
        }
        assertEquals(Phase.AIM, vm.flight.phase)
        assertEquals(0L, vm.flight.age)
        vm.shown()
    }

    private fun GameViewModel.shown(agoMs: Long = 0) = flight.viewPresented(flight.viewToken, agoMs)

    @Test fun catchExitDiscardsAndFinalPauseSavesOnceThenReplaysAtEarnedRank() {
        store.profile = store.profile.copy(savedPatrols = 5)
        store.device = store.device.copy(reduced = true)
        val vm = session()
        vm.visibility(true)
        vm.startCatch()
        vm.pause()
        vm.hub()
        assertTrue(store.attempts.isEmpty())
        vm.startCatch()
        val game = vm.game as CatchController
        store.unavailable = true
        repeat(6) {
            val question = game.engine.run.current
            game.select(question.choices.indexOf(question.answer))
            game.submit()
            time += CatchEngine.HOLD
            if (it == 5) vm.pause() else game.advanceFrame()
        }
        assertEquals(Screen.FAILED, vm.screen)
        assertEquals(Station.CATCH, store.attempts.single().launch.station)
        store.unavailable = false
        vm.retry()
        assertSame(store.attempts.first(), store.attempts.last())
        assertEquals(Screen.RESULTS, vm.screen)
        vm.start()
        val replay = vm.game as CatchController
        assertNotSame(game, replay)
        assertEquals(2, replay.player.rank.level)
        vm.pause()
        vm.hub()
        vm.start()
        assertEquals(24_900L, vm.flight.deadline)
    }

    @Test fun moonExitAndReplayKeepExactlyOneResolvedSixthEvenDuringBounce() {
        for (misses in 0..2) for (background in listOf(false, true)) {
            store.attempts.clear()
            store.profile = store.profile.copy(savedPatrols = 5)
            store.device = store.device.copy(reduced = true)
            val vm = session()
            vm.visibility(true)
            vm.startMoon()
            vm.back()
            vm.hub()
            assertTrue(store.attempts.isEmpty())
            vm.startMoon()
            val game = vm.game as MoonController
            repeat(5) {
                val q = game.engine.run.current
                game.select(q.choices.indexOf(q.answer))
                game.submit()
                time += Hop.LANDED.duration
                game.advanceFrame()
            }
            val q = game.engine.run.current
            val right = q.choices.indexOf(q.answer)
            if (misses > 0) {
                game.select((right + 1) % 3)
                game.submit()
                game.proceed()
            }
            vm.pause()
            vm.configure(vm.settings.copy(reduced = false))
            vm.resume()
            game.begin()
            game.aim(if (misses == 2) (right + 1) % 3 else right)
            game.release()
            time += Hop.JUMP.duration
            store.unavailable = true
            if (background) vm.visibility(false) else vm.back()
            vm.hub()
            vm.visibility(true)
            assertEquals(Screen.FAILED, vm.screen)
            val receipt = store.attempts.single()
            assertEquals("moon-hop", receipt.launch.station.activity)
            assertEquals(if (misses == 0) 60 else 50, receipt.score)
            store.unavailable = false
            vm.retry()
            assertEquals(listOf(receipt, receipt), store.attempts)
            assertSame(receipt, store.attempts.last())
            assertEquals(Screen.RESULTS, vm.screen)
            vm.start()
            assertEquals(2, (vm.game as MoonController).player.rank.level)
        }
    }

    @Test fun resolvedSixthCatchIsSavedOnceWhateverThePlayerDoesNext() {
        store.device = store.device.copy(reduced = true)
        for (revealed in listOf(false, true)) {
            for (background in listOf(false, true)) {
                store.attempts.clear()
                val vm = session()
                vm.visibility(true)
                vm.startCatch()
                val game = vm.game as CatchController
                repeat(6) { index ->
                    val question = game.engine.run.current
                    val correct = question.choices.indexOf(question.answer)
                    if (index == 5 && revealed) {
                        game.select((correct + 1) % 3)
                        game.submit()
                        game.proceed()
                        game.select((correct + 1) % 3)
                    } else {
                        game.select(correct)
                    }
                    game.submit()
                    if (index < 5) {
                        time += CatchEngine.HOLD
                        game.advanceFrame()
                    }
                }
                if (background) {
                    vm.visibility(false)
                    vm.visibility(true)
                } else {
                    vm.pause()
                }
                vm.hub()
                val case = "revealed=$revealed background=$background"
                assertEquals(case, 1, store.attempts.size)
                assertEquals(case, if (revealed) 50 else 60, store.attempts.single().score)
                assertEquals(case, Screen.HUB, vm.screen)
            }
        }
    }

    // misses: 0 hit, 1 corrected after Try again, 2 revealed (miss animation, or the card when reduced).
    @Test fun resolvedSixthPatrolAnswerIsSavedOnceWhateverThePlayerDoesNext() {
        val lost = mutableListOf<String>()
        for (misses in 0..2) {
            for (reduced in listOf(false, true)) {
                for (background in listOf(false, true)) {
                    store.attempts.clear()
                    store.device = store.device.copy(reduced = reduced)
                    val vm = session()
                    vm.visibility(true)
                    vm.start()
                    settle(vm)
                    fun shoot(correct: Boolean) {
                        val question = vm.flight.current
                        val choice = question.choices.indexOfFirst { (it == question.answer) == correct }
                        vm.flight.press(1, choice)
                        vm.flight.release(1)
                    }
                    repeat(5) {
                        shoot(true)
                        time += Phase.HIT.duration
                        vm.flight.advanceFrame()
                        if (vm.flight.phase == Phase.JUMP) {
                            time += Phase.JUMP.duration
                            vm.flight.advanceFrame()
                        }
                        assertEquals(Phase.AIM, vm.flight.phase)
                        vm.shown()
                    }
                    // Motion off has a still miss too, so both modes have to sit it out.
                    fun finishMiss() {
                        while (vm.flight.phase == Phase.MISS) {
                            vm.flight.missDrawn()
                            time += 100
                            vm.flight.advanceFrame()
                        }
                    }
                    if (misses > 0) {
                        shoot(false)
                        finishMiss()
                        time += 500
                        vm.flight.proceed()
                        settle(vm)
                    }
                    shoot(misses < 2)
                    if (misses == 2 && reduced) finishMiss()
                    val case = "misses=$misses reduced=$reduced background=$background"
                    val revealing = if (reduced) Phase.REVEAL else Phase.MISS
                    val during = listOf(Phase.HIT, Phase.CORRECTED, revealing)[misses]
                    assertEquals(case, during, vm.flight.phase)
                    if (background) {
                        vm.visibility(false)
                        vm.visibility(true)
                    } else {
                        vm.pause()
                    }
                    vm.hub()
                    val saved = store.attempts.map { it.score } == listOf(if (misses == 0) 60 else 50)
                    if (!saved || vm.screen != Screen.HUB) lost.add(case)
                }
            }
        }
        assertEquals(emptyList<String>(), lost)
    }

    @Test fun settingsOnlyOpensFromLockerAndBackPreservesPilotAndPreferences() {
        val vm = session()
        val pilot = vm.player
        vm.navigate(Screen.SETTINGS)
        assertEquals(Screen.HUB, vm.screen)
        vm.navigate(Screen.LOCKER)
        vm.navigate(Screen.SETTINGS)
        assertEquals(Screen.SETTINGS, vm.screen)
        vm.start()
        assertEquals(Screen.SETTINGS, vm.screen)
        val changed = DeviceSettings(muted = false, reduced = true)
        vm.configure(changed)
        vm.back()
        assertEquals(Screen.LOCKER, vm.screen)
        assertEquals(changed, store.device)
        assertSame(pilot, vm.player)
        vm.back()
        vm.start()
        vm.navigate(Screen.SETTINGS)
        assertEquals(Screen.FLIGHT, vm.screen)
        vm.pause()
        vm.navigate(Screen.SETTINGS)
        assertEquals(Screen.PAUSE, vm.screen)
    }

    @Test fun arrivalFreezesAcrossPauseAndBackgroundAndReplayStartsLocked() {
        val vm = session()
        vm.visibility(true)
        playPatrol(vm)
        vm.start()
        vm.shown()
        time += 389
        vm.flight.advanceFrame()
        vm.pause()
        time += 5000
        vm.resume()
        vm.visibility(false)
        time += 5000
        vm.visibility(true)
        vm.shown()
        vm.flight.advanceFrame()
        assertEquals(Phase.ARRIVAL, vm.flight.phase)
        assertEquals(389L, vm.flight.age)
        vm.pause()
        vm.configure(vm.settings.withMotion(false))
        vm.resume()
        vm.flight.advanceFrame()
        settle(vm)
        assertEquals(1, store.attempts.size)
    }

    @Test fun missLocksInputAndCostsOneShieldOnlyAfterResumedFlight() {
        for (motion in listOf(true, false)) {
            val vm = session()
            vm.configure(vm.settings.withMotion(motion))
            vm.visibility(true)
            vm.start()
            settle(vm)
            val q = vm.flight.current
            val wrong = q.choices.indexOfFirst { it != q.answer }
            val correct = q.choices.indexOf(q.answer)
            vm.flight.press(1, wrong)
            vm.flight.release(1)
            time += 1100
            vm.flight.advanceFrame()
            assertEquals(0L, vm.flight.age)
            vm.flight.missDrawn()
            time += 100
            vm.flight.press(2, correct)
            vm.flight.release(2)
            vm.flight.proceed()
            vm.pause()
            time += 5000
            vm.resume()
            vm.flight.advanceFrame()
            assertEquals(100L, vm.flight.age)
            repeat(if (motion) 9 else 7) {
                vm.flight.missDrawn()
                time += 100
                vm.flight.advanceFrame()
            }
            vm.flight.missDrawn()
            time += if (motion) 599L else 99L
            vm.flight.press(3, correct)
            vm.flight.release(3)
            vm.flight.proceed()
            vm.visibility(false)
            time += 5000
            vm.flight.advanceFrame()
            vm.visibility(true)
            vm.flight.advanceFrame()
            assertEquals(Phase.MISS, vm.flight.phase)
            assertEquals("Shot missed. Asteroids incoming!", vm.flight.description)
            assertEquals(3, vm.flight.shield)
            time++
            vm.flight.advanceFrame()
            assertEquals(Phase.RETRY, vm.flight.phase)
            assertEquals(0L, vm.flight.age)
            assertEquals(2, vm.flight.shield)
            time += 500
            vm.flight.advanceFrame()
            assertEquals(2, vm.flight.shield)
            assertSame(q, vm.flight.current)
        }
    }

    @Test fun jumpKeepsItsPreviewThroughPauseAndBackgroundUntilSettlement() {
        val vm = session()
        vm.visibility(true)
        vm.start()
        settle(vm)
        val q = vm.flight.current
        vm.flight.press(1, q.choices.indexOf(q.answer))
        vm.flight.release(1)
        time += 434
        vm.flight.advanceFrame()
        time += 1099
        vm.flight.advanceFrame()
        val preview = vm.flight.description
        vm.pause()
        time += 5000
        vm.resume()
        vm.visibility(false)
        time += 5000
        vm.visibility(true)
        vm.flight.advanceFrame()
        assertEquals(Phase.JUMP, vm.flight.phase)
        assertSame(q, vm.flight.current)
        assertEquals(preview, vm.flight.description)
        time++
        vm.flight.advanceFrame()
        assertEquals(Phase.AIM, vm.flight.phase)
        assertEquals("Next question. ${vm.flight.current.prompt}.", preview)
        assertEquals(0L, vm.flight.age)
        assertTrue(store.attempts.isEmpty())
    }

    @Test fun motionOffHoldsOnlyFor360ResumedMilliseconds() {
        val vm = session()
        vm.configure(vm.settings.withMotion(false))
        vm.visibility(true)
        vm.start()
        val q = vm.flight.current
        vm.flight.press(1, q.choices.indexOf(q.answer))
        vm.flight.release(1)
        time = 434
        vm.flight.advanceFrame()
        assertEquals(Phase.JUMP, vm.flight.phase)
        vm.visibility(false)
        time += 5000
        vm.visibility(true)
        time += 359
        vm.flight.advanceFrame()
        assertEquals(Phase.JUMP, vm.flight.phase)
        assertSame(q, vm.flight.current)
        time++
        vm.flight.advanceFrame()
        assertEquals(Phase.AIM, vm.flight.phase)
        assertEquals(0L, vm.flight.age)
        assertNotSame(q, vm.flight.current)
    }

    private fun finishRush(vm: GameViewModel, frames: Int = 12) {
        repeat(frames) {
            assertEquals(Phase.MISS, vm.flight.phase)
            vm.flight.missDrawn()
            time += 50
            vm.flight.advanceFrame()
        }
    }

    @Test fun losingLastShieldOnFinalQuestionRestartsWithoutSaving() {
        val vm = session()
        vm.visibility(true)
        vm.start()
        settle(vm)
        val first = vm.flight.current
        fun shoot(correct: Boolean) {
            val question = vm.flight.current
            val choice = question.choices.indexOfFirst { (it == question.answer) == correct }
            vm.flight.press(1, choice)
            vm.flight.release(1)
            if (!correct) {
                repeat(10) {
                    vm.flight.missDrawn()
                    time += 100
                    vm.flight.advanceFrame()
                }
                vm.flight.missDrawn()
            }
            time += vm.flight.phase.duration - vm.flight.age
            vm.flight.advanceFrame()
            if (correct) {
                time += Phase.JUMP.duration
                vm.flight.advanceFrame()
            }
        }
        shoot(false)
        time += 500
        vm.flight.proceed()
        settle(vm)
        shoot(true)
        repeat(4) { shoot(true) }
        assertEquals(Phase.AIM, vm.flight.phase)
        shoot(false)
        time += 500
        vm.flight.proceed()
        settle(vm)
        time += 25_000
        vm.flight.advanceFrame()
        assertEquals(1, vm.flight.shield)
        // Pausing this miss must not save: it is about to take the last shield.
        vm.pause()
        vm.resume()
        finishRush(vm)
        assertEquals(Phase.GAME_OVER, vm.flight.phase)
        assertTrue(store.scores.isEmpty())
        assertEquals(0, vm.flight.shield)
        vm.pause()
        time += 5000
        vm.resume()
        vm.flight.advanceFrame()
        assertEquals(0, vm.flight.shield)
        time += 1500
        vm.flight.advanceFrame()
        assertEquals(Screen.FLIGHT, vm.screen)
        assertSame(first, vm.flight.current)
        assertEquals(3, vm.flight.shield)
        assertTrue(store.scores.isEmpty())
    }

    @Test fun pausedAndBackgroundTimeCannotConsumeAttempt() {
        val vm = session()
        vm.visibility(true)
        vm.start()
        val q = vm.flight.current
        settle(vm)
        time += 24_999
        vm.flight.press(1, q.choices.indexOf(q.answer))
        vm.pause()
        time += 50_000
        vm.resume()
        vm.flight.release(1)
        assertEquals(Phase.AIM, vm.flight.phase)
        vm.flight.press(2, 0)
        vm.visibility(false)
        time += 50_000
        vm.flight.advanceFrame()
        vm.visibility(true)
        vm.flight.release(2)
        assertEquals(Phase.AIM, vm.flight.phase)
        vm.shown()
        vm.flight.press(3, q.choices.indexOf(q.answer))
        time++
        vm.flight.release(3)
        assertEquals("Asteroids incoming!", vm.flight.description)
        finishRush(vm, 6)
        vm.pause()
        time += 5_000
        vm.resume()
        assertEquals(300L, vm.flight.age)
        assertEquals(3, vm.flight.shield)
        finishRush(vm, 6)
        assertEquals(Phase.RETRY, vm.flight.phase)
        assertEquals(2, vm.flight.shield)
        assertEquals("Time’s up! Shield hit!", vm.flight.description)
    }

    @Test fun lateReportsKeepSpentTimeAcrossPauseAndBackground() {
        for (background in listOf(false, true)) {
            time = 0
            val vm = session()
            vm.configure(vm.settings.withMotion(false))
            vm.visibility(true)
            vm.start()
            time = 3_000
            vm.shown()
            val stale = vm.flight.viewToken
            time = 5_500
            vm.flight.advanceFrame()
            time = 5_600
            if (background) vm.visibility(false) else vm.pause()
            assertEquals(2_600L, vm.flight.age)
            time = 10_600
            if (background) vm.visibility(true) else vm.resume()
            time = 11_200
            vm.flight.viewPresented(stale, 8_000)
            assertEquals(2_600L, vm.flight.age)
            vm.shown(agoMs = 600)
            assertEquals(3_200L, vm.flight.age)
            time = 32_999
            vm.flight.advanceFrame()
            assertEquals(Phase.AIM, vm.flight.phase)
            time = 33_000
            vm.flight.advanceFrame()
            assertEquals(Phase.RETRY, vm.flight.phase)
            assertEquals(2, vm.flight.shield)
        }
    }

    @Test fun olderBestsDisplayInWholeHitsWithinThePatrolCeiling() {
        assertEquals(60, displayBest(72))
        assertEquals(40, displayBest(48))
    }

    @Test fun failedPromotionWaitsForRetryAndReplayUsesEarnedGrade() {
        store.profile = store.profile.copy(savedPatrols = 23)
        val vm = session()
        vm.visibility(true)
        store.unavailable = true
        playPatrol(vm)
        assertEquals(Screen.FAILED, vm.screen)
        assertEquals(138, vm.player.completedQuestions)
        assertEquals(24_700L, vm.flight.deadline)
        store.unavailable = false
        vm.retry()
        assertTrue(vm.result.gradeChanged)
        assertEquals(0, vm.result.receipt.launch.grade)
        assertEquals(60, vm.result.best)
        assertNull(vm.best)
        assertEquals("Scout I", vm.player.rank.title)
        vm.start()
        assertEquals(24_600L, vm.flight.deadline)
        assertEquals(1, vm.flight.current.slot.band)
    }

    @Test fun unavailableRecordsAllowPlayAndRetry() {
        store.scores[0] = 10
        store.unavailable = true
        val vm = session()
        assertEquals(Screen.HUB, vm.screen)
        assertNull(vm.best)
        vm.visibility(true)
        playPatrol(vm)
        assertEquals(Screen.FAILED, vm.screen)
        assertNull(vm.best)
        assertEquals(10, store.scores[0])

        store.unavailable = false
        vm.hub()
        vm.navigate(Screen.PILOTS)
        vm.start()
        assertEquals(Screen.FAILED, vm.screen)
        vm.retry()
        assertSame(store.attempts.first(), store.attempts.last())
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(60, vm.best)
        assertEquals(60, store.scores[0])
    }

    @Test fun mutedPatrolReplayAndReopen() {
        val vm = session()
        vm.visibility(true)
        vm.navigate(Screen.LOCKER)
        val pilot = Cadet(2, 3, 3, eyes = 5)
        vm.configure(vm.settings.withMotion(false))
        vm.customize(pilot)
        vm.hub()
        assertEquals(Screen.HUB, vm.screen)
        playPatrol(vm)
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(60, store.scores[0])
        vm.start()
        assertEquals(Screen.FLIGHT, vm.screen)
        assertEquals(0, vm.flight.score)
        vm.pause()
        vm.hub()
        val restored = session()
        assertEquals(pilot, restored.player.cadet)
        assertEquals(60, restored.best)
        assertFalse(restored.settings.motionOn)
        restored.customize(pilot.copy(style = 0))
        assertEquals(60, restored.best)
    }

    @Test fun shopRequiresConfirmationLocksPendingWritesAndRetriesThroughReview() {
        store.shop = Shop(150)
        val queue = ArrayDeque<Runnable>()
        val io = queuedIo(queue)
        val vm = GameViewModel(store, { time }, io, CoroutineScope(Dispatchers.Unconfined))
        queue.removeFirst().run()
        vm.navigate(Screen.SHOP)
        assertEquals(Sidekick.TEMPO, vm.preview)
        vm.preview(Sidekick.NIMBUS)
        vm.reviewPurchase(Sidekick.NIMBUS)
        assertEquals(ShopStep.PREVIEW, vm.shopStep)
        val item = Sidekick.RIPPLE
        vm.preview(item)
        vm.updateShop(item, ShopAction.EQUIP)
        vm.updateShop(item, ShopAction.BUY)
        assertTrue(queue.isEmpty())
        vm.reviewPurchase(item)
        vm.back()
        assertEquals(ShopStep.PREVIEW, vm.shopStep)
        assertEquals(item, vm.preview)
        vm.reviewPurchase(item)
        vm.preview(Sidekick.FIZZ)
        assertEquals(item, vm.preview)
        store.unavailable = true
        repeat(2) { vm.updateShop(item, ShopAction.BUY) }
        vm.back()
        vm.hub()
        vm.start()
        assertEquals(Screen.SHOP, vm.screen)
        assertEquals(ShopStep.SAVING, vm.shopStep)
        assertEquals(1, queue.size)
        queue.removeFirst().run()
        assertEquals(ShopStep.FAILED, vm.shopStep)
        assertEquals(Shop(150), vm.session.shop)
        store.unavailable = false
        vm.reviewPurchase(item)
        assertEquals(ShopStep.CONFIRM, vm.shopStep)
        assertTrue(queue.isEmpty())
        vm.updateShop(item, ShopAction.BUY)
        queue.removeFirst().run()
        vm.updateShop(item, ShopAction.BUY)
        assertTrue(queue.isEmpty())
        assertEquals(Shop(10, setOf(Sidekick.TEMPO, item)), vm.session.shop)
        vm.updateShop(item, ShopAction.EQUIP)
        queue.removeFirst().run()
        assertEquals(3, store.shopWrites)
        assertEquals(item, vm.session.shop.equipped)
        vm.back()
        assertEquals(Screen.HUB, vm.screen)
        vm.navigate(Screen.SHOP)
        assertEquals(item, vm.preview)
    }

    @Test fun delayedLoadAndSaveBlockSwitchingAndBindResultsToLaunch() {
        val queue = ArrayDeque<Runnable>()
        val io = queuedIo(queue)
        store.loadFailed = true
        val vm = GameViewModel(store, { time }, io, CoroutineScope(Dispatchers.Unconfined))
        vm.start()
        assertEquals(Screen.LOADING, vm.screen)
        queue.removeFirst().run()
        assertEquals(Screen.LOAD_FAILED, vm.screen)
        store.loadFailed = false
        vm.retry()
        queue.removeFirst().run()
        val first = vm.player
        vm.navigate(Screen.PILOTS)
        vm.navigate(Screen.ADD)
        val other = Player(first.nickname, Picture.MOON)
        vm.savePilot(other)
        vm.select(first, true)
        assertEquals(Screen.LOADING, vm.screen)
        queue.removeFirst().run()
        vm.visibility(true)
        vm.start()
        vm.navigate(Screen.PILOTS)
        vm.select(first, true)
        assertEquals(Screen.FLIGHT, vm.screen)
        vm.pause()
        vm.hub()
        assertTrue(store.attempts.isEmpty())
        playPatrol(vm)
        assertEquals(Screen.SAVING, vm.screen)
        vm.back()
        vm.select(first, false)
        vm.retry()
        assertEquals(Screen.SAVING, vm.screen)
        queue.removeFirst().run()
        assertEquals(Screen.RESULTS, vm.screen)
        assertEquals(other, vm.result.receipt.launch.player)
        assertEquals(0, vm.result.receipt.launch.grade)
        assertEquals(1, store.attempts.size)
        playPatrol(vm)
        queue.removeFirst().run()
        assertNotEquals(store.attempts.first().launch.id, vm.result.receipt.launch.id)
    }

    @Test fun finalTickAtPauseOrBackgroundSavesOnceWithoutChangingRoute() {
        for (background in listOf(false, true)) {
            val queue = ArrayDeque<Runnable>()
            val io = queuedIo(queue)
            val vm = GameViewModel(store, { time }, io, CoroutineScope(Dispatchers.Unconfined))
            queue.removeFirst().run()
            vm.visibility(true)
            fun suspendFlight() = if (background) vm.visibility(false) else vm.pause()
            playPatrol(vm, ::suspendFlight)
            assertEquals(Screen.SAVING, vm.screen)
            val receipt = vm.pending
            suspendFlight()
            vm.back()
            assertEquals(1, queue.size)
            queue.removeFirst().run()
            assertEquals(Screen.RESULTS, vm.screen)
            assertSame(receipt, vm.result.receipt)
            assertEquals(60, receipt.score)
        }
    }

    private fun playPatrol(vm: GameViewModel, finalTick: () -> Unit = { vm.flight.advanceFrame() }) {
        vm.start()
        settle(vm)
        repeat(6) {
            val q = vm.flight.current
            val choice = q.choices.indexOf(q.answer)
            vm.flight.press(1, choice)
            vm.flight.release(1)
            time += Phase.HIT.duration
            if (it == 5) finalTick() else vm.flight.advanceFrame()
            if (vm.flight.phase == Phase.JUMP) {
                time += Phase.JUMP.duration
                vm.flight.advanceFrame()
            }
        }
    }
}
