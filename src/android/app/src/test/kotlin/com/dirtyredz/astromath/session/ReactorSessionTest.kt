package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.game.Attempt
import com.dirtyredz.astromath.reactor.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test

class ReactorSessionTest {
    private val store = GameViewModelTest.Guest()
    private var time = 0L

    private fun launch(): GameViewModel {
        store.attempts.clear()
        store.profile = store.profile.copy(savedPatrols = 5)
        store.device = store.device.copy(reduced = false)
        val vm = GameViewModel(store, { time }, Dispatchers.Unconfined, CoroutineScope(Dispatchers.Unconfined))
        vm.visibility(true)
        vm.startRepair()
        return vm
    }

    private fun ReactorController.fit(wrong: Boolean = false) {
        val puzzle = engine.puzzle
        select(Socket.SIGN, puzzle.signs.indexOf(checkNotNull(puzzle.solution.sign)))
        select(Socket.NUMBER, puzzle.numbers.indexOf(checkNotNull(puzzle.solution.number)))
        val i = puzzle.answers.indexOf(puzzle.problem.answer)
        select(Socket.ANSWER, if (wrong) (i + 1) % 3 else i)
    }

    @Test fun teachingUndoAndClockSurvivePauseAndMotionChangeUntilEarlyExit() {
        val vm = launch()
        val game = vm.game as ReactorController
        game.fit(true)
        assertEquals(Socket.ANSWER, game.engine.moving)
        val draft = game.engine.draft
        time += 75
        vm.pause()
        game.reset()
        time += 5000
        vm.configure(vm.settings.copy(reduced = true))
        vm.resume()
        assertEquals(75L, game.engine.elapsed)
        assertNull(game.engine.moving)
        assertEquals(draft, game.engine.draft)
        game.submit()
        vm.visibility(false)
        time += 5000
        game.proceed()
        vm.visibility(true)
        assertEquals(Attempt.RETRY, game.engine.outcome)
        assertEquals(75L, game.engine.elapsed)
        game.proceed()
        game.undo()
        assertEquals(draft.copy(answer = null), game.engine.draft)
        game.fit()
        assertNull(game.engine.moving)
        game.submit()
        assertEquals(Attempt.CORRECTED, game.engine.outcome)
        assertEquals(37925L, game.engine.clock.remaining)
        vm.pause()
        vm.hub()
        assertTrue(store.attempts.isEmpty())
        assertEquals(5, vm.player.savedPatrols)
    }

    @Test fun expiryBeatsSubmitAndBackgroundFreezesBlastWithoutCredit() {
        val vm = launch()
        val game = vm.game as ReactorController
        repeat(2) {
            game.fit()
            game.submit()
            time += 1200
            game.advanceFrame()
        }
        game.fit()
        time += 46000
        game.submit()
        assertTrue(game.engine.exploding)
        assertEquals(2, game.engine.repairs)
        time += 500
        vm.visibility(false)
        time += 60000
        vm.visibility(true)
        time += 999
        game.advanceFrame()
        assertTrue(game.engine.exploding)
        time++
        game.advanceFrame()
        assertEquals(0, game.engine.run.score)
        assertEquals(0, game.engine.repairs)
        assertEquals(30000L, game.engine.clock.remaining)
        assertTrue(store.attempts.isEmpty())
        assertEquals(5, vm.player.savedPatrols)
        assertEquals(Screen.FLIGHT, vm.screen)
    }

    @Test fun sixthFirstCorrectedAndRevealedEachSettleOnceOnPauseAndBackground() {
        for (background in listOf(false, true)) for (misses in 0..2) {
            val vm = launch()
            val game = vm.game as ReactorController
            repeat(5) {
                game.fit()
                game.submit()
                time += 1500
                game.advanceFrame()
            }
            if (misses > 0) {
                game.fit(true)
                game.submit()
                vm.pause()
                assertTrue(store.attempts.isEmpty())
                vm.resume()
                game.proceed()
            }
            game.fit(misses == 2)
            game.submit()
            assertEquals(listOf(Attempt.FIRST, Attempt.CORRECTED, Attempt.REVEAL)[misses], game.engine.outcome)
            store.unavailable = true
            if (background) vm.visibility(false) else vm.pause()
            vm.visibility(true)
            vm.pause()
            game.proceed()
            assertEquals(Screen.FAILED, vm.screen)
            val receipt = store.attempts.single()
            assertEquals("reactor-repair", receipt.launch.activity)
            assertEquals("six", receipt.launch.mission)
            assertEquals(2, receipt.launch.rules)
            assertEquals(if (misses == 0) 60 else 50, receipt.score)
            store.unavailable = false
            vm.retry()
            assertEquals(Screen.RESULTS, vm.screen)
            assertEquals(2, store.attempts.size)
            assertSame(receipt, store.attempts.last())
            assertEquals(36, vm.player.completedQuestions)
            vm.start()
            assertEquals(2, (vm.game as ReactorController).player.rank.level)
        }
    }
}
