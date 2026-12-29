package com.dirtyredz.astromath

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import com.dirtyredz.astromath.board.BoardChrome
import com.dirtyredz.astromath.session.*
import com.dirtyredz.astromath.storage.PlayerStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MathAppTest {
    @get:Rule val compose = ComposeHost()

    private val guest = GameViewModelTest.Guest()
    private val store = object : PlayerStore by guest {
        override fun load(): PlayerSession {
            val active = guest.profile
            return checkNotNull(guest.load()).copy(pilots = listOf(active.copy(id = "first"), active))
        }
    }
    private val vm = GameViewModel(store, { 0L }, Dispatchers.Unconfined, CoroutineScope(Dispatchers.Unconfined))

    private fun show(board: Boolean = false) {
        compose.show {
            val full = Modifier.fillMaxSize()
            if (board) BoardChrome(full, {}) { Routes(full, vm, true) {} }
            else Routes(full, vm, false) {}
        }
    }

    private fun nodes(): Map<String, SemanticsNode> {
        return compose.nodes().mapNotNull { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.singleOrNull()?.let { it to node }
        }.toMap()
    }

    private fun openCustomize() {
        vm.navigate(Screen.LOCKER)
        vm.navigate(Screen.CUSTOMIZE)
        assertEquals(Screen.CUSTOMIZE, vm.screen)
    }

    @Test fun customizeShowsRosterNumberAndPicture() {
        openCustomize()
        show()
        assertTrue("Guest #2 · Ship" in nodes())
    }

    @Test fun pendingSaveKeepsRosterNumberAndPicture() {
        openCustomize()
        assertTrue(store.queue.tryLock())
        try {
            guest.loadFailed = true
            vm.savePilot(vm.player)
            assertEquals(Screen.LOADING, vm.screen)
            show()
            assertTrue(nodes().keys.any { it.startsWith("Loading pilot. Guest #2 · Ship.") })
        } finally {
            store.queue.unlock()
        }
        assertEquals(Screen.LOAD_FAILED, vm.screen)
    }

    @Test fun failedSaveKeepsRosterNumberAndPicture() {
        openCustomize()
        guest.loadFailed = true
        vm.savePilot(vm.player)
        assertEquals(Screen.LOAD_FAILED, vm.screen)
        show()
        assertTrue(nodes().keys.any { it.startsWith("Couldn’t load pilot. Guest #2 · Ship.") })
    }

    @Test fun pendingAddsAndEditsUseTheIncomingRosterOrder() {
        val session = vm.session
        val first = session.pilots.first()
        assertEquals("Guest #3", session.displayName(first.copy(id = "new")))
        val beforeEdit = session.copy(pilots = listOf(first.copy(nickname = "Rio"), vm.player))
        assertEquals("Guest #1", beforeEdit.displayName(first))
    }

    @Test fun phonePause() = checkPause(false)

    @Config(sdk = [35], qualifiers = "w1080dp-h1920dp-mdpi")
    @Test fun boardPause() = checkPause(true)

    private fun checkPause(board: Boolean) {
        vm.start()
        vm.pause()
        show(board)
        val buttons = nodes()
        val bounds = listOf("Sound   OFF", "Motion   ON", "Resume", "Leave patrol").map { title ->
            val node = buttons.getValue(title)
            assertEquals(Role.Button, node.config[SemanticsProperties.Role])
            node.boundsInRoot.also { assertTrue("$title $it", it.width >= 48f && it.height >= 48f) }
        }
        assertTrue(bounds.zipWithNext().all { (a, b) -> a.bottom <= b.top })
        fun click(title: String, controls: Map<String, SemanticsNode> = nodes()) {
            assertTrue(controls.getValue(title).config[SemanticsActions.OnClick].action!!.invoke())
        }
        // Both taps can arrive before the next frame refreshes the callbacks.
        click("Sound   OFF", buttons)
        assertFalse(guest.device.muted)
        click("Motion   ON", if (board) buttons else nodes())
        assertFalse(guest.device.muted)
        assertTrue(guest.device.reduced)
        assertTrue(nodes().keys.containsAll(listOf("Sound   ON", "Motion   OFF")))
        click("Resume")
        assertEquals(Screen.FLIGHT, vm.screen)
        vm.pause()
        click("Leave patrol")
        assertEquals(Screen.HUB, vm.screen)
    }
}
