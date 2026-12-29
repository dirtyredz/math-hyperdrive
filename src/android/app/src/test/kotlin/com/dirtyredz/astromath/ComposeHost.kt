package com.dirtyredz.astromath

import android.os.Handler
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getAllSemanticsNodes
import java.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.android.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.rules.ExternalResource
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

/** Keep the frame source local to the test even when Robolectric resets the main looper. */
class ComposeHost : ExternalResource() {
    private val clock = BroadcastFrameClock()
    private var frameTime = 0L
    private lateinit var host: ComposeView
    private var cleanup: (() -> Unit)? = null

    val view: View get() = host.getChildAt(0)

    fun show(content: @Composable () -> Unit) {
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val activity = controller.get()
        val scope = CoroutineScope(Handler(activity.mainLooper).asCoroutineDispatcher().immediate + clock)
        val recomposer = Recomposer(scope.coroutineContext)
        host = ComposeView(activity)
        cleanup = {
            host.disposeComposition()
            recomposer.cancel()
            scope.cancel()
            controller.pause().stop().destroy()
        }
        scope.launch { recomposer.runRecomposeAndApplyChanges() }
        host.setParentCompositionContext(recomposer)
        activity.setContentView(host)
        host.setContent(content)
        shadowOf(activity.mainLooper).idle()
    }

    fun nodes(draw: (() -> Unit)? = null): List<SemanticsNode> {
        val looper = shadowOf(host.context.mainLooper)
        Snapshot.sendApplyNotifications()
        looper.idle()
        frameTime += 16_000_000L
        clock.sendFrame(frameTime)
        looper.idleFor(Duration.ofMillis(80))
        if (draw != null) {
            draw()
            looper.idleFor(Duration.ofMillis(40))
        }
        return (view as RootForTest).semanticsOwner.getAllSemanticsNodes(mergingEnabled = false)
    }

    override fun after() {
        cleanup?.invoke()
    }
}
