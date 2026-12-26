package com.dirtyredz.astromath.cockpit

import kotlin.math.abs
import kotlin.math.hypot
import org.junit.Assert.*
import org.junit.Test

class FlightGeometryTest {
    private val views = listOf(240f, 320f, 360f, 412f, 768f).flatMap { width ->
        listOf(1.8f, 915f / 412, 16f / 9).map { FlightGeometry(width, width * it) }
    }

    @Test fun stableProjection() = with(FlightGeometry(412f, 915f)) {
        assertEquals(549f, deckY, .001f)
        assertEquals(476.846f, field, .001f)
        assertEquals(83f, project(0, -1f, false).x, 0f)
        assertEquals(414.47f, project(0, 0f, false).y, 8f)
        assertEquals(Asteroid(206f, .32f * 669f - 7f, 1f, 4f), project(1, 0f, false))
        val late = project(2, 2f, false)
        assertEquals(329f, late.x, 0f)
        assertEquals(field - 68f, late.y, .001f)
        assertEquals(1.12f, late.scale, 0f)
        assertEquals(27f, late.tilt, 0f)
    }

    @Test fun boardMatchesRaisedField() = with(FlightGeometry(1080f, 1920f)) {
        assertEquals(382f, field, 1f)
        assertEquals(148.6f, project(1, 0f, false).y, 1f)
        assertEquals(299.4f, project(2, 0f, false).y, 1f)
    }

    @Test fun controlsEncloseTheirArtworkAndStayClearOfTheDeck() {
        for (view in views) with(view) {
            with(pauseButton) {
                assertTrue(width >= 48f && height >= 48f)
                assertTrue(left >= 0f && top >= 0f)
                assertTrue(left <= 352f * unit + .001f && left + width >= 398f * unit - .001f)
                assertTrue(top <= 7f * unit + .001f && top + height >= 53f * unit - .001f)
                assertTrue(left + width <= 412f * unit + .001f)
            }
            with(teachingButton) {
                assertTrue(width >= 48f && height >= 48f)
                assertEquals(206f * unit, left + width / 2, .001f)
                assertEquals(actionY * unit, top, .001f)
                assertTrue(top + height < view.field * unit)
                assertTrue(top > (cardTop + 345f * cardScale) * unit)
            }
        }
    }

    @Test fun targetsFollowProjectionAndHaveRoomForFingerPads() {
        for (view in views) with(view) {
            for (step in 0..100) for (reduced in listOf(false, true)) {
                val t = step / 100f
                for (i in 0..2) {
                    val p = project(i, t, reduced)
                    if (reduced) assertEquals(incoming(i, 1f), p)
                    val reach = maxOf(29f / unit, p.radius)
                    assertTrue(p.x in reach..(412f - reach))
                    assertTrue(p.y in (62f + reach)..(field - 1f - reach))
                    for (j in 0 until i) {
                        val other = project(j, t, reduced)
                        assertTrue(maxOf(abs(other.x - p.x), abs(other.y - p.y)) > 2 * reach)
                    }
                    for (dx in listOf(-28.99f, 28.99f)) for (dy in listOf(-28.99f, 28.99f)) {
                        assertEquals(i, targetAt(p.x * unit + dx, p.y * unit + dy, t, reduced))
                    }
                }
                assertNull(targetAt(206 * unit, height * .9f * unit, t, reduced))
            }
        }
    }

    @Test fun missedBoltNeverTouchesTheAcceleratingAsteroid() {
        val screens = listOf(FlightGeometry(412f, 867f), FlightGeometry(1049f, 1864f))
        for (view in views + screens) for (step in 0..20) for (fired in 0..2) {
            val t = step / 20f
            val start = view.project(fired, t, false)
            val full = checkNotNull(Miss(350, false).bolt(view, fired, t))
            var gone = false
            for (age in 0L until PASS_MS) {
                val miss = Miss(age, false)
                val bolt = miss.bolt(view, fired, t)
                if (bolt == null) {
                    assertTrue("bolt gone at $age ms", age > 350)
                    gone = true
                    continue
                }
                assertFalse("bolt returned at $age ms", gone)
                if (age >= 350) assertEquals(full, bolt)
                val x = miss.along(start.x, view.impact.x) - bolt.tailX
                val y = miss.along(start.y, view.impact.y) - bolt.tailY
                val radius = miss.along(start.radius, view.impact.radius)
                val dx = bolt.x - bolt.tailX
                val dy = bolt.y - bolt.tailY
                val near = ((x * dx + y * dy) / (dx * dx + dy * dy)).coerceIn(0f, 1f)
                assertTrue("hit at $age ms", hypot(x - dx * near, y - dy * near) > radius + 5f)
            }
            assertTrue("bolt never ended", gone)
        }
    }

    @Test fun everyShotClearsTheEntireFrozenField() {
        for (view in views) for (step in 0..100) for (i in 0..2) {
            val t = step / 100f
            fun bolt(ms: Long, off: Boolean = false) = Miss(ms, off).bolt(view, i, t)
            val launch = checkNotNull(bolt(0))
            val pass = checkNotNull(bolt(350))
            val still = checkNotNull(bolt(0, true))
            assertTrue(launch.y > view.project(i, t, false).y)
            assertTrue(checkNotNull(bolt(225)).y in pass.y..launch.y)
            assertEquals(still, bolt(899, true))
            assertNull(bolt(1000))
            assertNull(bolt(900, true))
            assertEquals(206f, launch.tailX, 0f)
            assertEquals(view.field, launch.tailY, 0f)
            for (off in listOf(false, true)) {
                val end = if (off) still else pass
                assertEquals(launch.tailX, end.tailX, 0f)
                assertEquals(launch.tailY, end.tailY, 0f)
                assertEquals(view.project(i, t, off).y - 130f, end.y, .001f)
                assertTrue(end.x in 10f..402f)
                val dx = end.x - end.tailX
                val dy = end.y - end.tailY
                for (j in 0..2) {
                    val rock = view.project(j, t, off)
                    val clearance = abs(dx * (rock.y - end.tailY) - dy * (rock.x - end.tailX)) / hypot(dx, dy)
                    assertTrue(clearance > rock.radius + 5f)
                }
            }
        }
        assertEquals(0f, Miss(0, false).travel, 0f)
        assertEquals(.25f, Miss(800, false).travel, .001f)
        assertEquals(1f, Miss(1600, false).travel, 0f)
        assertEquals(0f, Miss(899, true).travel, 0f)
    }
}
