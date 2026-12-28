package com.dirtyredz.astromath.cockpit

import kotlin.math.abs
import kotlin.math.hypot
import org.junit.Assert.*
import org.junit.Test

class FlightGeometryTest {
    @Test fun allThreeCloseFromTheirAimPositionsToDistinctShieldContacts() {
        for (view in listOf(FlightGeometry(412f, 915f), FlightGeometry(1080f, 1920f))) {
            for (kind in MissKind.entries) {
                val timeout = kind == MissKind.TIMEOUT
                val approach = if (timeout) 1f else .2f
                val duration = if (timeout) 600L else 1600L
                val contacts = (0..2).map { i ->
                    fun at(ms: Long) = view.closing(i, approach, false, Miss(ms, false, kind).travel)
                    val start = view.project(i, approach, false)
                    assertEquals(start, at(0))
                    val halfway = at(duration / 2)
                    val end = at(duration)
                    assertTrue(end.y > start.y)
                    assertEquals(start.y + (end.y - start.y) * .25f, halfway.y, .001f)
                    assertTrue(halfway.scale > start.scale && end.scale > halfway.scale)
                    assertEquals(end, view.closing(i, approach, true, 1f))
                    assertEquals(view.project(i, approach, true), view.closing(i, approach, true, 0f))
                    end
                }
                assertTrue(contacts.zipWithNext().all { (a, b) -> b.x - a.x > maxOf(a.radius, b.radius) })
            }
        }
    }

    private val views = listOf(240f, 320f, 360f, 412f, 768f).flatMap { width ->
        listOf(1.8f, 915f / 412, 16f / 9).map { FlightGeometry(width, width * it) }
    }

    @Test fun stableProjection() = with(FlightGeometry(412f, 915f)) {
        assertEquals(549f, deckY, .001f)
        assertEquals(476.846f, field, .001f)
        val early = project(0, -1f, false)
        assertEquals(103f, early.x, 0f)
        assertEquals(field - 140f, early.y, .001f)
        assertEquals(.68f, early.scale, 0f)
        assertEquals(206f, project(1, 0f, false).x, 0f)
        assertEquals(.32f * 669f - 7f + .04f * 669f - 42f, project(1, 0f, false).y, .001f)
        val late = project(2, 2f, false)
        assertEquals(329f, late.x, 0f)
        assertEquals(field - 68f, late.y, .001f)
        assertEquals(1.12f, late.scale, .001f)
        assertEquals(27f, late.tilt, 0f)
        // Motion OFF holds the full-sized ready triangle for the whole question.
        for (t in listOf(0f, .5f, 1f)) {
            assertEquals(Asteroid(83f, field - 69f, 1f, -19f), project(0, t, true))
            assertEquals(Asteroid(206f, .32f * 669f - 7f, 1f, 4f), project(1, t, true))
        }
    }

    @Test fun boardMatchesRaisedField() = with(FlightGeometry(1080f, 1920f)) {
        assertEquals(382f, field, 1f)
        assertEquals(138f, project(1, 0f, false).y, 1f)
        assertEquals(241.7f, project(2, 0f, false).y, 1f)
        assertEquals(148.6f, project(1, 0f, true).y, 1f)
        assertEquals(299.4f, project(2, 0f, true).y, 1f)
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
                    if (reduced) assertEquals(project(i, 0f, true), p)
                    else if (step == 0) assertEquals(incoming(i, 1f), p)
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

    @Test fun everyShotClearsTheEntireFrozenField() {
        for (view in views) for (step in 0..100) for (i in 0..2) {
            val t = step / 100f
            fun bolt(ms: Long, off: Boolean = false) = Miss(ms, off).bolt(view, i, t)
            val launch = checkNotNull(bolt(0))
            val pass = checkNotNull(bolt(450))
            val still = checkNotNull(bolt(0, true))
            assertTrue(launch.y > view.project(i, t, false).y)
            assertTrue(checkNotNull(bolt(225)).y in pass.y..launch.y)
            assertEquals(pass, bolt(999))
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
