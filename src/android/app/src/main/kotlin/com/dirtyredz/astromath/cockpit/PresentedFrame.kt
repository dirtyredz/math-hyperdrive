package com.dirtyredz.astromath.cockpit

import android.os.Handler
import android.os.Looper
import android.view.FrameMetrics
import android.view.Window

private val UI_WORK = intArrayOf(
    FrameMetrics.UNKNOWN_DELAY_DURATION, FrameMetrics.INPUT_HANDLING_DURATION,
    FrameMetrics.ANIMATION_DURATION, FrameMetrics.LAYOUT_MEASURE_DURATION,
    FrameMetrics.DRAW_DURATION, FrameMetrics.SYNC_DURATION,
)

// Reports when the renderer finished the frame holding a marked draw. The frame carries its own
// timestamp, so a late delivery costs nothing. It listens before any traversal, from API 24.
internal class PresentedFrame(private val report: (token: Int, agoMs: Long) -> Unit) :
    Window.OnFrameMetricsAvailableListener {
    private var token = 0
    private var drawnAt: Long? = null

    fun drawn(view: Int) {
        if (drawnAt != null && view == token) return
        token = view
        drawnAt = System.nanoTime()
    }

    fun listen(window: Window): () -> Unit {
        window.addOnFrameMetricsAvailableListener(this, Handler(Looper.getMainLooper()))
        return { window.removeOnFrameMetricsAvailableListener(this) }
    }

    override fun onFrameMetricsAvailable(window: Window, metrics: FrameMetrics, dropped: Int) {
        val mark = drawnAt ?: return
        val vsync = metrics.getMetric(FrameMetrics.INTENDED_VSYNC_TIMESTAMP)
        // An earlier frame's UI work ended before the mark. A later one stands in for a lost report.
        if (vsync + UI_WORK.sumOf { metrics.getMetric(it) } < mark) return
        drawnAt = null
        val finished = vsync + metrics.getMetric(FrameMetrics.TOTAL_DURATION)
        report(token, ((System.nanoTime() - finished) / 1_000_000).coerceAtLeast(0))
    }
}
