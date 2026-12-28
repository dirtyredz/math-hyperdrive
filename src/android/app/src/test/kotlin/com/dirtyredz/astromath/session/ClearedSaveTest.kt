package com.dirtyredz.astromath.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.dirtyredz.astromath.bonus.*
import com.dirtyredz.astromath.cockpit.Phase
import com.dirtyredz.astromath.storage.BonusReceipt
import com.dirtyredz.astromath.storage.GameDatabase
import com.dirtyredz.astromath.storage.PlayerStore
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class ClearedSaveTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val queued = ArrayDeque<Runnable>()
    private val io = object : CoroutineDispatcher() {
        override fun dispatch(context: CoroutineContext, block: Runnable) {
            queued.addLast(block)
        }
    }
    private var time = 0L

    @Before fun reset() {
        context.deleteDatabase("patrol.db")
        context.getSharedPreferences("cadet", 0).edit().clear().commit()
    }

    private fun drain() {
        while (queued.isNotEmpty()) queued.removeFirst().run()
    }

    // Dispatchers.IO may run a later request before an earlier one.
    private fun drainNewestFirst() {
        while (queued.isNotEmpty()) queued.removeLast().run()
    }

    private fun open(store: PlayerStore): Pair<GameViewModel, ViewModelStore> {
        val vm = GameViewModel(store, { time }, io, CoroutineScope(Dispatchers.Unconfined))
        val owner = ViewModelStore()
        ViewModelProvider(owner, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>) = vm as T
        })[GameViewModel::class.java]
        return vm to owner
    }

    private fun RushController.choose() {
        steer(engine.ring.choices.indexOf(engine.ring.answer), gesture)
        fly()
        fly()
    }

    /** Flies all eight rings and leaves the finished flight's write queued. */
    private fun finishRush(vm: GameViewModel) {
        vm.visibility(true)
        vm.startRush()
        val rush = vm.game as RushController
        rush.startFlight()
        repeat(7) {
            rush.choose()
            time += Wave.CROSS.duration
            rush.advanceFrame()
            time += Wave.MATCH.duration
            rush.advanceFrame()
        }
        rush.choose()
        time += Wave.CROSS.duration
        vm.visibility(false)
        assertEquals(Screen.SAVING, vm.screen)
    }

    /** Flies a ranked patrol with Motion OFF and leaves the finished round's write queued. */
    private fun finishPatrol(vm: GameViewModel) {
        vm.visibility(true)
        vm.start()
        repeat(6) {
            val question = vm.flight.current
            vm.flight.press(1, question.choices.indexOf(question.answer))
            vm.flight.release(1)
            time += Phase.HIT.duration
            vm.flight.advanceFrame()
            if (vm.flight.phase == Phase.JUMP) {
                time += Phase.JUMP.duration
                vm.flight.advanceFrame()
            }
        }
        assertEquals(Screen.SAVING, vm.screen)
    }

    private fun openMuted(store: PlayerStore) = open(store).also { (vm, _) ->
        drain()
        vm.configure(vm.settings.copy(muted = true, reduced = false))
    }

    private fun storedStars() = GameDatabase(context).use { it.load()!!.bonusStars }

    @Test fun finishedFlightIsBankedWhenTheViewModelClearsBeforeTheWriteStarts() {
        val (vm, owner) = openMuted(GameDatabase(context))
        finishRush(vm)
        owner.clear()
        drain()
        repeat(2) { assertEquals(8L, storedStars()) }
    }

    @Test fun finishedFlightIsBankedWhenTheViewModelClearsInsideTheWriteTransaction() {
        val db = GameDatabase(context)
        var clear = {}
        var failure: IllegalStateException? = null
        val store = object : PlayerStore by db {
            // The outer transaction keeps the real bonus write uncommitted while the ViewModel clears.
            override fun saveBonus(receipt: BonusReceipt): Long? = try {
                val sql = db.writableDatabase
                sql.beginTransaction()
                try {
                    val total = db.saveBonus(receipt)
                    clear()
                    sql.setTransactionSuccessful()
                    total
                } finally {
                    sql.endTransaction()
                }
            } catch (error: IllegalStateException) {
                failure = error
                throw error
            }
        }
        val (vm, owner) = openMuted(store)
        clear = owner::clear
        finishRush(vm)
        drain()
        assertNull(failure)
        assertEquals(8L, storedStars())
    }

    @Test fun pilotReopenedBeforeTheBonusWriteLandsSeesEightThenBanksSixteen() {
        val db = GameDatabase(context)
        val (first, owner) = openMuted(db)
        finishRush(first)
        owner.clear()
        val (second, _) = open(db)
        drainNewestFirst()
        assertEquals(Screen.HUB, second.screen)
        assertEquals(8L, second.session.bonusStars)
        finishRush(second)
        drain()
        assertEquals(Screen.RESULTS, second.screen)
        assertEquals(16L, second.session.bonusStars)
        assertEquals(16L, storedStars())
    }

    @Test fun pilotReopenedBeforeTheRankedWriteLandsCanSaveTheNextPatrol() {
        val db = GameDatabase(context)
        val (first, owner) = openMuted(db)
        first.configure(first.settings.copy(reduced = true))
        finishPatrol(first)
        owner.clear()
        val (second, _) = open(db)
        drainNewestFirst()
        finishPatrol(second)
        drain()
        assertEquals(Screen.RESULTS, second.screen)
        assertEquals(2, second.player.savedPatrols)
    }
}
