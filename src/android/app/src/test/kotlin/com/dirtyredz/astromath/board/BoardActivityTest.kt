package com.dirtyredz.astromath.board

import android.content.Intent
import android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
import com.dirtyredz.astromath.BuildConfig
import com.dirtyredz.astromath.MainActivity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BoardActivityTest {
    @Test fun onlyBoardLaunchKeepsScreenAwake() {
        fun awake(intent: Intent): Boolean {
            val controller = Robolectric.buildActivity(MainActivity::class.java, intent).create()
            try {
                return controller.get().window.attributes.flags and FLAG_KEEP_SCREEN_ON != 0
            } finally {
                controller.destroy()
            }
        }

        assertFalse(awake(Intent()))
        assertTrue(awake(Intent().putExtra("${BuildConfig.APPLICATION_ID}.extra.BOARD_MODE", true)))
    }
}
