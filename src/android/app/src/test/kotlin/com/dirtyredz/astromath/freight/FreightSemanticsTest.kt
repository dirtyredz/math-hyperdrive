package com.dirtyredz.astromath.freight

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import com.dirtyredz.astromath.math.spoken
import com.dirtyredz.astromath.session.GameViewModel
import com.dirtyredz.astromath.session.GameViewModelTest
import com.dirtyredz.astromath.session.Screen
import java.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h800dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FreightSemanticsTest {
    @Test fun accessibleStepsPauseStillRejectionsAndWorkedRetryWithoutAnimation() {
        val store = GameViewModelTest.Guest().apply { device = device.withMotion(false) }
        val vm = GameViewModel(store, { 0L }, Dispatchers.Unconfined, CoroutineScope(Dispatchers.Unconfined))
        vm.visibility(true)
        vm.startFreight()
        val controller = vm.game as FreightController
        val g = controller.engine
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        activity.setContent { FreightScreen(controller, vm, board = false, paused = vm.screen == Screen.PAUSE) }
        val looper = shadowOf(activity.mainLooper)
        looper.idle()
        val host = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup
        val view = host.getChildAt(0)
        val provider = checkNotNull(view.accessibilityNodeProvider)
        val canvas = Canvas(Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888))
        fun refresh(): Map<String, Int> {
            Snapshot.sendApplyNotifications()
            looper.idleFor(Duration.ofMillis(80))
            view.draw(canvas)
            looper.idleFor(Duration.ofMillis(40))
            val nodes = (view as RootForTest).semanticsOwner.getAllSemanticsNodes(mergingEnabled = false)
            return nodes.mapNotNull { node ->
                val title = node.config.getOrNull(SemanticsProperties.ContentDescription)?.singleOrNull()
                    ?: return@mapNotNull null
                title to node.id
            }.toMap()
        }
        var nodes = refresh()
        fun id(prefix: String) = nodes.entries.single { it.key.startsWith(prefix) }.value
        fun info(prefix: String): AccessibilityNodeInfo {
            val result = checkNotNull(provider.createAccessibilityNodeInfo(id(prefix)))
            assertTrue(result.contentDescription.toString().startsWith(prefix))
            assertFalse(result.className.isNullOrEmpty())
            assertFalse(Rect().apply { result.getBoundsInScreen(this) }.isEmpty)
            return result
        }
        fun click(prefix: String) {
            assertTrue(info(prefix).isClickable)
            assertTrue(provider.performAction(id(prefix), AccessibilityNodeInfo.ACTION_CLICK, null))
            nodes = refresh()
        }
        fun summary() = info("Freight Snake").contentDescription.toString()
        assertTrue(summary().contains("Dock column 3 row 1"))
        assertTrue(summary().contains("Shelves") && summary().contains("Crates"))
        assertFalse(info("Deliver").isEnabled)
        val bounds = Direction.entries.map { d ->
            val button = info("Move ${d.name.lowercase()}")
            Rect().apply { button.getBoundsInScreen(this) }
        }
        for ((i, rect) in bounds.withIndex()) {
            assertTrue(minOf(rect.width(), rect.height()) >= 48 * view.resources.displayMetrics.density - 1)
            assertTrue(bounds.take(i).none { Rect.intersects(it, rect) })
        }
        click("Adjacent up")
        val aisle = g.board.path()[1]
        click("Move ${aisle.name.lowercase()}")
        assertTrue(summary().contains("Load ${g.train.load}."))
        assertTrue(summary().contains("undo pickup"))
        click("Pause")
        assertEquals(Screen.PAUSE, vm.screen)
        assertTrue(nodes.isEmpty())
        vm.resume()
        nodes = refresh()
        repeat(2) { attempt ->
            val path = g.board.path(wrong = true)
            path.drop(if (attempt == 0) 2 else 0).forEach { controller.move(it, g.token) }
            nodes = refresh()
            assertTrue(info("Deliver").isEnabled)
            click("Deliver")
            assertTrue(summary().contains("TOO MUCH"))
            assertTrue(nodes.keys.none { it.startsWith("Move") || it.startsWith("Adjacent") || it == "Deliver" })
            click("Next")
            assertTrue(summary().contains("Backed out"))
            click("Next")
            if (attempt == 0) {
                assertTrue(summary().contains(g.run.current.display(false)))
                assertFalse(info("Deliver").isEnabled)
            }
        }
        assertTrue(summary().contains("Your load"))
        assertTrue(summary().contains(g.makeTen()?.solved ?: g.run.current.steps.spoken()))
        click("Try again")
        assertTrue(g.assisted)
        assertTrue(summary().contains(g.run.current.display(true)))
        click("Pause")
        vm.configure(vm.settings.withMotion(true))
        vm.resume()
        nodes = refresh()
        click("Move up")
        assertEquals(Cell(2, 5), g.train.head)
    }
}
