package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.ProblemGenerator
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

// dk-79007520: an unanswered asteroid starts far away and keeps closing in for the whole question.
class ApproachTest {
    // Reference phone, a 16:9 board, and the smallest supported width at that shortest aspect.
    private val views = listOf(
        FlightGeometry(412f, 915f), FlightGeometry(1080f, 1920f), FlightGeometry(240f, 240f * 16 / 9))

    @Test fun unansweredRocksCloseInForTheWholeQuestion() {
        val failures = mutableListOf<String>()
        for (level in listOf(1, 26, 51, 52)) {
            val questions = ProblemGenerator(Random(79007520)).rankedPatrol((level - 1) * 6)
            val f = CockpitEngine(RunEngine(questions), level, reduced = false)
            f.refreshRate = 60f
            f.resume(0)
            f.viewPresented(f.viewToken, 0, reduced = false)
            f.tick(390)
            assertEquals(Phase.AIM, f.phase)
            f.viewPresented(f.viewToken, 390, reduced = false)
            val deadline = f.deadline
            val samples = listOf(0L, deadline / 4, deadline / 2, 3 * deadline / 4, deadline - 1).map { ms ->
                f.tick(390 + ms)
                assertEquals(Phase.AIM, f.phase)
                assertEquals(ms, f.age)
                views.flatMap { view -> (0..2).map { view.project(it, f.approach, false) } }
            }
            for (slot in samples.first().indices) {
                val path = samples.map { it[slot] }
                val growth = path.last().scale / path.first().scale
                val descent = path.last().y - path.first().y
                val scaleStep = path.zipWithNext { a, b -> b.scale - a.scale }.min()
                val downStep = path.zipWithNext { a, b -> b.y - a.y }.min()
                if (growth < 1.5f || descent < 40f || scaleStep < .09f || downStep < 9f) {
                    failures += "level=$level slot=$slot growth=$growth descent=$descent " +
                        "scaleStep=$scaleStep downStep=$downStep"
                }
            }
            f.aimDrawn()
            f.tick(390 + deadline + 800)
            assertEquals(Phase.MISS, f.phase)
            assertEquals(3, f.shield)
            val firstRush = views.flatMap { view -> (0..2).map { view.closing(it, f.approach, false, 0f) } }
            assertEquals(samples.last(), firstRush)
            assertEquals("0.0 s", f.status())
            f.tick(f.elapsed + 900)
            assertEquals(0L, f.age)
            repeat(12) {
                f.missDrawn(f.elapsed)
                f.tick(f.elapsed + 50)
            }
            assertEquals(Phase.RETRY, f.phase)
            assertEquals(2, f.shield)
        }
        assertTrue("${failures.size} paths failed:\n${failures.joinToString("\n")}", failures.isEmpty())
    }
}
