package com.dirtyredz.astromath.cockpit.jump

import com.dirtyredz.astromath.cockpit.FlightGeometry
import org.junit.Assert.*
import org.junit.Test

class JumpTest {
    @Test fun passageAndArrivalShareTheSettledFrame() {
        assertEquals(1f, Jump(0).flash, 0f)
        assertEquals(1f, Jump(0).near, 0f)
        assertEquals(0f, Jump(0).travel, 0f)
        assertFalse(Jump(0).incoming)
        assertTrue(Jump(710).incoming)
        assertEquals(0f, Jump(710).scale, 0f)
        assertEquals(0f, Jump(710).flash, 0f)
        assertEquals(Jump(710), arrival(0))
        assertEquals(Jump(1099), arrival(389))
        assertTrue(Jump(1099).scale < 1f)
        assertTrue(Jump(1099).trails > 0f)
        val end = arrival(390)
        assertEquals(Jump(1100), end)
        assertEquals(1f, end.scale, 0f)
        assertEquals(1f, end.far, 0f)
        assertEquals(0f, end.trails, 0f)
        assertEquals(0f, end.rush, 0f)
        val view = FlightGeometry(412f, 915f)
        for (i in 0..2) assertEquals(view.project(i, 0f, false), view.incoming(i, end.scale))
    }
}
