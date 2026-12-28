package com.dirtyredz.astromath.bonus

import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import com.dirtyredz.astromath.players.Picture
import com.dirtyredz.astromath.players.Player
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RushSemanticsTest {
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
