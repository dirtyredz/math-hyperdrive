package com.dirtyredz.astromath.cockpit

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import com.dirtyredz.astromath.learning.correction
import com.dirtyredz.astromath.math.ProblemGenerator
import com.dirtyredz.astromath.players.Cadet
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DashboardTest {
    private val bitmap = Bitmap.createBitmap(412, 915, Bitmap.Config.ARGB_8888)
    private val art = Art()
    private val pixels = IntArray(bitmap.width * bitmap.height)

    private fun draw(body: Art.() -> Unit) {
        bitmap.eraseColor(0)
        art.render(Canvas(bitmap), body)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    }

    private fun bounds(color: Int, left: Int = 0, right: Int = 412): Rect {
        val result = Rect()
        for (i in pixels.indices) {
            if (pixels[i] != color) continue
            val x = i % bitmap.width
            val y = i / bitmap.width
            if (x in left until right) result.union(x, y, x + 1, y + 1)
        }
        assertFalse(result.isEmpty)
        return result
    }

    @Test fun gradeFiveQuestionsAndTwoIndependentlyFittedLinesStayInsideTheWell() {
        val well = Rect(39, 33, 373, 120)
        for (q in ProblemGenerator(Random(42)).patrol(5)) {
            draw { questionWell("${q.prompt} = ?") }
            assertTrue(well.contains(bounds(ICE)))
            draw { questionWell("${q.prompt} = ${q.answer}", solved = true) }
            assertTrue(well.contains(bounds(GOLD)))
        }
        val long = "99 + 99 + 99 + 99 + 99 + 99"
        for ((first, second) in listOf(long to "Find the sum", "Find the sum" to long)) {
            draw { questionWell(first, second) }
            val top = bounds(ICE)
            val bottom = bounds(GOLD)
            assertTrue(well.contains(top))
            assertTrue(well.contains(bottom))
            assertTrue(top.bottom < bottom.top)
            assertTrue((if (first == long) bottom else top).height() >= 18)
        }
    }

    @Test fun scoreLevelAndAllThreeSocketsFitTheStrip() {
        for (count in 0..3) {
            draw { instruments(60, count, Cadet(grade = 0).level, count < 3) }
            assertTrue(Rect(17, 167, 125, 214).contains(bounds(GOLD)))
            assertTrue(Rect(287, 167, 395, 214).contains(bounds(ICE, 280)))
            for (i in 0..2) {
                val x = 169 + i * 37
                assertEquals(if (i < count) ICE else CORAL, bitmap.getPixel(x, 189))
            }
        }
    }

    @Test fun teachingAndActionFitBetweenStatusAndDeck() {
        val q = ProblemGenerator(Random(17)).patrol(5).first()
        for (height in listOf(915f, 412f * 16 / 9)) for (reveal in listOf(false, true)) {
            val view = FlightGeometry(412f, height)
            draw { correction(view, q, null, reveal, 1f) }
            assertTrue(view.cardTop > 62f)
            assertTrue(view.cardTop + 345f * view.cardScale < view.actionY)
            assertTrue(view.actionY + 58 < view.field - 20)
            val text = bounds(INK, 80, 332)
            assertTrue(text.bottom > view.actionY + 29)
            assertTrue(text.bottom < view.actionY + 58)
        }
    }
}
