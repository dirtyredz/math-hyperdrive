package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.drawing.*
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MissDrawTest {
    private class Recorder : Canvas(Bitmap.createBitmap(412, 915, Bitmap.Config.ARGB_8888)) {
        val drawn = mutableListOf<String>()
        override fun drawLine(x: Float, y: Float, toX: Float, toY: Float, paint: Paint) { drawn += "bolt" }
        override fun drawText(text: String, x: Float, y: Float, paint: Paint) { drawn += text }
    }

    private fun ready(): CockpitEngine {
        val engine = CockpitEngine(RunEngine(List(6) {
            RankedProblem(PatrolMix.forPatrol(0)[it], Arithmetic(3, Op.ADD, 4), listOf(8, 7, 5))
        }), 1, true) // Motion OFF here only skips ARRIVAL.
        engine.resume(0)
        engine.tick(0)
        engine.viewPresented(engine.viewToken, 0, reduced = false)
        return engine
    }

    @Test fun threeNumbersStayThroughTheRushAndImpactWithNoTimeoutBolt() {
        val view = FlightGeometry(412f, 915f)
        for (timeout in listOf(true, false)) for (off in listOf(true, false)) {
            val engine = ready()
            if (timeout) engine.tick(engine.deadline, off)
            else {
                engine.down(1, 0)
                engine.up(1)
            }
            fun checkFrame() {
                val canvas = Recorder()
                Art().render(canvas) { shieldHit(DashboardText(), engine, view, off) }
                assertTrue(canvas.drawn.containsAll(listOf("8", "7", "5")))
                if (timeout) assertFalse("bolt" in canvas.drawn)
            }
            val duration = when {
                timeout && off -> 0
                timeout -> 600
                off -> 900
                else -> 1600
            }
            repeat(duration / 50) {
                assertEquals(Phase.MISS, engine.phase)
                if (it % 5 == 0) checkFrame()
                engine.missDrawn(engine.elapsed)
                engine.tick(engine.elapsed + 50, off)
            }
            assertTrue(engine.impact)
            assertEquals(2, engine.shield)
            checkFrame()
        }
    }

    @Test fun missedBoltRunsBehindTheAsteroidForAtLeast800Ms() {
        val engine = ready()
        engine.down(1, 0)
        engine.up(1)
        assertEquals(Phase.MISS, engine.phase)
        val view = FlightGeometry(412f, 915f)
        val canvas = Recorder()
        Art().render(canvas) { shieldHit(DashboardText(), engine, view, false) }
        val bolt = canvas.drawn.lastIndexOf("bolt")
        assertTrue(bolt >= 0)
        assertTrue(bolt < canvas.drawn.indexOf("8"))
        assertNotNull(Miss(800, false).bolt(view, engine.fired, engine.approach))
    }
}
