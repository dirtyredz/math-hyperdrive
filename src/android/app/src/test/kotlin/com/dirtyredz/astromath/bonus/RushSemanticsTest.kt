package com.dirtyredz.astromath.bonus

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import com.dirtyredz.astromath.players.Picture
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.GameViewModel
import com.dirtyredz.astromath.session.GameViewModelTest
import com.dirtyredz.astromath.session.Screen
import java.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RushSemanticsTest {
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test fun androidReportsTheChosenLaneAsSelectedEvenWithoutAnimation() {
        var time = 0L
        val store = GameViewModelTest.Guest().apply { device = device.withMotion(false) }
        val vm = GameViewModel(store, { time }, Dispatchers.Unconfined, CoroutineScope(Dispatchers.Unconfined))
        vm.visibility(true)
        vm.startRush()
        val controller = vm.game as RushController
        controller.startFlight()
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        activity.setContent { RushScreen(controller, vm, paused = vm.screen == Screen.PAUSE) }
        val looper = shadowOf(activity.mainLooper)
        looper.idle()
        val view = (activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup).getChildAt(0)
        val provider = checkNotNull(view.accessibilityNodeProvider)
        fun nodes(): List<SemanticsNode> {
            Snapshot.sendApplyNotifications()
            looper.idleFor(Duration.ofMillis(100))
            return (view as RootForTest).semanticsOwner.getAllSemanticsNodes(mergingEnabled = false)
        }
        fun verify(lane: Int?): List<Int> {
            val all = nodes()
            val choices = all.filter { it.config.getOrNull(SemanticsProperties.Selected) != null }
                .sortedBy { it.boundsInRoot.left }
            val ids = choices.map { it.id }
            assertEquals(3, ids.distinct().size)
            val numbers = controller.engine.ring.choices
            val info = ids.mapIndexed { i, id ->
                checkNotNull(provider.createAccessibilityNodeInfo(id)).also {
                    assertEquals("Choose ${numbers[i].ringLabel()}", it.contentDescription.toString())
                    assertTrue(!it.className.isNullOrEmpty())
                    assertTrue(!Rect().apply { it.getBoundsInScreen(this) }.isEmpty)
                }
            }
            val flags = (0..2).map { it == lane }
            assertEquals("semantics", flags, choices.map { it.config[SemanticsProperties.Selected] })
            assertEquals("checked=${info.map { it.isChecked }}", flags, info.map { it.isSelected })
            assertTrue(info.none { it.isChecked })
            assertEquals(flags.map { !it }, info.map { it.isClickable })
            val fly = if (lane == null) "Fly through" else "Fly through ${numbers[lane].ringLabel()}"
            assertTrue(all.any { it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf(fly) })
            return ids
        }
        verify(null)
        controller.steer(2, controller.gesture)
        val ids = verify(2)
        assertTrue(provider.performAction(ids[0], AccessibilityNodeInfo.ACTION_CLICK, null))
        verify(0)
        controller.steer(1, controller.gesture)
        verify(1)
        val ring = controller.engine.ring
        controller.steer(ring.choices.indexOf(ring.answer), controller.gesture)
        controller.fly()
        time += Wave.MATCH.duration
        controller.advanceFrame()
        assertEquals(1, controller.engine.matches)
        verify(null)
        vm.pause()
        assertTrue(nodes().none { it.config.getOrNull(SemanticsProperties.Selected) != null })
    }

    @Test fun cachedLaneFlagsFollowSteeringEvenWithoutAnimation() {
        val controller = RushController(Player("Sky", Picture.SHIP), true, { 0L }, { true }, {}, {})
        controller.startFlight()
        val flags = derivedStateOf {
            (0..2).map { i ->
                SemanticsConfiguration().apply {
                    laneChoice(controller, i, controller.engine.ring.choices[i], controller.gesture)
                }[SemanticsProperties.Selected]
            }
        }
        assertEquals(listOf(false, false, false), flags.value)
        for (lane in listOf(2, 0, 1)) {
            controller.steer(lane, controller.gesture)
            assertEquals((0..2).map { it == controller.engine.lane }, flags.value)
        }
    }
}
