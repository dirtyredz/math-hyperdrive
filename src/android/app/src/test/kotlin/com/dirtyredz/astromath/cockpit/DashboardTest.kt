package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.drawing.*
import android.graphics.Bitmap
import com.dirtyredz.astromath.catching.CargoArt
import com.dirtyredz.astromath.catching.CARGO_SCALE
import org.robolectric.RuntimeEnvironment
import com.dirtyredz.astromath.moon.ledge
import com.dirtyredz.astromath.moon.moonPrompt
import com.dirtyredz.astromath.catching.cargoPrompt
import android.graphics.Canvas
import android.graphics.Rect
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.shop.Sidekick
import com.dirtyredz.astromath.learning.correction
import com.dirtyredz.astromath.math.*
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
    private val views = listOf(
        FlightGeometry(412f, 915f), FlightGeometry(360f, 800f), FlightGeometry(1080f, 1920f)
    )
    private val bitmap = Bitmap.createBitmap(412, 915, Bitmap.Config.ARGB_8888)
    private val cache = FlightRenderCache()
    private val art = Art()
    private val pixels = IntArray(bitmap.width * bitmap.height)

    private fun draw(body: Art.() -> Unit) {
        bitmap.eraseColor(0)
        art.render(Canvas(bitmap), body)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    }

    private fun bounds(color: Int, left: Int = 0, right: Int = 412, top: Int = 0, bottom: Int = 915): Rect {
        val result = Rect()
        for (i in pixels.indices) {
            if (pixels[i] != color) continue
            val x = i % bitmap.width
            val y = i / bitmap.width
            if (x in left until right && y in top until bottom) result.union(x, y, x + 1, y + 1)
        }
        assertFalse(result.isEmpty)
        return result
    }

    @Test fun moonPromptSeparatesBothLinesAndFitsSignedLabelsOnEveryLedge() {
        draw { moonPrompt("f(x) = (x − 9)² − 5\nFind f(−4)") }
        val first = bounds(ICE, bottom = 121)
        val second = bounds(ICE, top = 121)
        assertTrue(first.top > 87 && first.bottom < second.top && second.bottom < 155)
        for (lane in 0..2) {
            draw { group(206f, 100f) { ledge(lane, -99) } }
            val number = bounds(ICE, 158, 254, 122, 165)
            assertTrue(number.width() > 50)
        }
    }

    @Test fun cargoWellSeparatesBothLinesAndPodWindowContainsSignedLabels() {
        val q = RankedProblem(PatrolMix.forPatrol(263)[4], Quadratic(4, -9, -5), listOf(90, 72, -8))
        for (display in listOf(q.display(false), q.display(true), "999 km in 99 h\n999 km in 1 h")) {
            draw { cargoPrompt(display, false) }
            val upper = bounds(ICE, bottom = 151)
            val lower = bounds(ICE, top = 151)
            val well = Rect(92, 113, 320, 192)
            assertTrue(well.contains(upper) && well.contains(lower))
            assertTrue(upper.bottom < lower.top)
        }
        val cargo = CargoArt(StationSprites(RuntimeEnvironment.getApplication().resources))
        for (value in listOf(-99, 128, 7)) {
            draw { group(206f, 100f, CARGO_SCALE) { cargo.cargo(this, value, false) } }
            val number = bounds(ICE)
            assertTrue(Rect(177, 77, 235, 125).contains(number))
            assertTrue(number.width() > (if (value == 7) 14 else 40))
        }
    }

    @Test fun gradeFiveAndTwoLineQuestionsStayInsideTheRaisedDisplay() {
        val questions = ProblemGenerator(Random(42)).rankedPatrol(120)
        for (view in views) {
            val y = view.deckY
            val sy = view.deckScale
            val well = Rect(94, (y - 17 * sy).toInt(), 318, (y + 122 * sy).toInt())
            for (q in questions) {
                draw { console(cache.text, view, "${q.prompt} = ?", false, 0, 3, 5) }
                assertTrue(well.contains(bounds(ICE, 80, 332)))
                draw { console(cache.text, view, "${q.prompt} = ${q.answer}", true, 60, 2, 5) }
                assertTrue(well.contains(bounds(GOLD, 80, 332)))
            }
            val long = "99 + 99 + 99 + 99 + 99 + 99"
            for ((first, second) in listOf("f(x) = 9x \u2212 9" to "Find f(\u22129)",
                long to "Find the sum", "Find the sum" to long)) {
                draw { console(cache.text, view, "$first\n$second", false, 1240, 2, 40) }
                val upper = bounds(ICE, 80, 332)
                val lower = bounds(AURORA, 90, 322, y.toInt(), (y + 110 * sy).toInt())
                assertTrue(well.contains(upper))
                assertTrue(well.contains(lower))
                assertTrue(upper.bottom < lower.top)
                assertTrue((if (first == long) lower else upper).height() >= 18)
            }
        }
    }

    @Test fun longFunctionAndItsWorkedStepsFitEachViewport() {
        val q = RankedProblem(PatrolMix.forPatrol(263)[4], Quadratic(4, -9, -5), listOf(90, 72, -8))
        for (view in views) for (solved in listOf(false, true)) {
            draw { console(cache.text, view, q.display(solved), solved, 30, 1, 44) }
            val top = view.deckY.toInt()
            val upper = bounds(ICE, 80, 332)
            val lower = bounds(AURORA, 90, 322, top, top + 90)
            assertTrue(upper.bottom < lower.top)
            assertTrue(lower.bottom < view.deckY + 122 * view.deckScale)
            draw { correction(view.card, q, 90, solved, 1f) }
            val rows = bounds(MINT, 40, 90, 65, view.actionY.toInt())
            assertTrue(rows.top > view.cardTop && rows.bottom < view.actionY - 12)
        }
    }

    @Test fun countersStayInSeparateRowsAndShieldsDrainFromTheTop() {
        for (view in views) for (count in 0..3) {
            fun y(offset: Int) = (view.deckY + offset * view.deckScale).toInt()
            val level = listOf(1, 2, 44, 52)[count]
            val score = listOf(0, 60, 1240, 9999)[count]
            draw { console(cache.text, view, "3 + 4 = ?", false, score, count, level) }
            val scoreText = bounds(0xffffdc66.toInt(), 335)
            val levelText = bounds(ICE, 335, 412, y(135), y(230))
            val titles = 0xffc7e3ff.toInt()
            val scoreTitle = bounds(titles, 335, 412, y(48), y(135))
            val levelTitle = bounds(titles, 335, 412, y(135), y(230))
            val upper = Rect(348, y(61), 402, y(134))
            val lower = Rect(348, y(137), 402, y(210))
            assertTrue(upper.contains(scoreTitle) && upper.contains(scoreText))
            assertTrue(lower.contains(levelTitle) && lower.contains(levelText))
            assertTrue(scoreTitle.bottom < scoreText.top)
            assertTrue(levelTitle.bottom < levelText.top)
            for (i in 0..2) {
                val pixel = bitmap.getPixel(42, y(121 + i * 32))
                if (i < 3 - count) assertEquals(0xff273554.toInt(), pixel)
                else assertTrue(android.graphics.Color.green(pixel) > 190)
            }
        }
    }

    @Test fun repeatedFramesReuseLabelsAndPreservePixelsAcrossResizes() {
        // Freeze the former seed-42 opening frame independently of curriculum changes.
        val questions = ProblemGenerator(Random(42)).rankedPatrol(120).toMutableList()
        questions[0] = RankedProblem(questions[0].slot, Arithmetic(8, Op.MUL, 1), listOf(8, 9, 6))
        val engine = CockpitEngine(RunEngine(questions), 1, true)
        draw { flightView(cache, engine, false, views.first(), 5, Sidekick.TEMPO) }
        val frame = cache.window(views.first().deckY)
        assertSame(frame, cache.window(views.first().deckY))
        assertNotSame(frame, cache.window(views.last().deckY))
        val initial = pixels.copyOf()
        draw { flightView(cache, engine, false, views.last(), 5, Sidekick.TEMPO) }
        assertFalse(initial.contentEquals(pixels))
        // Native SDK 35 AIM frames. Re-recorded for dk-79007520: Motion ON now opens with far rocks.
        // The frames include the equipped companion.
        assertEquals(1443806865, initial.contentHashCode())
        assertEquals(2048962739, pixels.contentHashCode())
        draw { flightView(cache, engine, false, views.first(), 5, Sidekick.TEMPO) }
        assertArrayEquals(initial, pixels)
        assertSame(engine.wave(), engine.wave())
        val q = engine.run.current
        val text = cache.text
        assertSame(text.prompt(q, false), text.prompt(q, false))
        assertEquals("${q.prompt} = ${q.answer}", text.prompt(q, true))
        val next = checkNotNull(engine.run.next)
        assertEquals("${next.prompt} = ?", text.prompt(next, false))
    }

    @Test fun allSevenCompanionsStayOppositePauseAndClearOfInstruments() {
        val renders = mutableSetOf<Int>()
        for (item in Sidekick.entries) {
            draw { flightSidekick(item) }
            assertTrue(renders.add(pixels.contentHashCode()))
            assertTrue(pixels.any { it == INK })
            assertFalse(pixels.indices.any { pixels[it] != 0 && (it % 412 >= 90 || it / 412 >= 92) })
        }
        assertEquals(7, renders.size)
    }

    @Test fun statusAndPauseHaveSeparateWindows() {
        val engine = CockpitEngine(RunEngine(ProblemGenerator(Random(42)).rankedPatrol(120)), 5, true)
        draw { statusStrip(cache.text, engine) }
        assertTrue(Rect(106, 1, 198, 47).contains(bounds(ICE, 0, 330)))
        assertTrue(Rect(202, 1, 306, 47).contains(bounds(AURORA)))
        assertTrue(Rect(356, 10, 394, 47).contains(bounds(ICE, 330)))
    }

    @Test fun teachingAndActionFitBetweenStatusAndDeck() {
        val q = ProblemGenerator(Random(17)).rankedPatrol(120).first()
        for (view in views) for (reveal in listOf(false, true)) {
            draw { correction(view.card, q, null, reveal, 1f) }
            assertTrue(view.cardTop > 62f)
            assertTrue(view.cardTop + 345f * view.cardScale < view.actionY)
            assertTrue(view.actionY + 58 < view.field - 20)
            val text = bounds(INK, 80, 332)
            assertTrue(text.bottom > view.actionY + 29)
            assertTrue(text.bottom < view.actionY + 58)
        }
    }
}
