package com.dirtyredz.astromath.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.dirtyredz.astromath.bonus.*
import com.dirtyredz.astromath.storage.GameDatabase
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

    private fun RushController.choose() {
        steer(engine.ring.choices.indexOf(engine.ring.answer), gesture)
        fly()
        fly()
    }

    @Test fun finishedFlightIsBankedWhenTheViewModelClearsBeforeTheWriteStarts() {
        val vm = GameViewModel(GameDatabase(context), { time }, io, CoroutineScope(Dispatchers.Unconfined))
        val owner = ViewModelStore()
        ViewModelProvider(owner, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>) = vm as T
        })[GameViewModel::class.java]
        drain()
        vm.configure(vm.settings.copy(muted = true))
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
        owner.clear()
        drain()
        repeat(2) {
            GameDatabase(context).use { assertEquals(8L, it.load()!!.bonusStars) }
        }
    }
}
