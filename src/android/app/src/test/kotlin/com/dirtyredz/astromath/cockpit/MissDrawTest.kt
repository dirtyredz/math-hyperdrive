package com.dirtyredz.astromath.cockpit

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

    @Test fun missedBoltRunsBehindTheAsteroidForAtLeast800Ms() {
        val engine = CockpitEngine(RunEngine(List(6) {
            RankedProblem(PatrolMix.forPatrol(0)[it], Arithmetic(3, Op.ADD, 4), listOf(8, 7, 5))
        }), 1, true) // Motion OFF here only skips ARRIVAL.
        engine.resume(0)
        engine.tick(0)
        engine.viewPresented(engine.viewToken, 0)
        engine.down(1, 0)
        engine.up(1)
        assertEquals(Phase.MISS, engine.phase)
        val view = FlightGeometry(412f, 915f)
        val canvas = Recorder()
        Art().render(canvas) { shieldHit(engine, view, false) }
        val bolt = canvas.drawn.lastIndexOf("bolt")
        assertTrue(bolt >= 0)
        assertTrue(bolt < canvas.drawn.indexOf("8"))
        assertNotNull(Miss(800, false).bolt(view, engine.fired, engine.approach))
    }
}
