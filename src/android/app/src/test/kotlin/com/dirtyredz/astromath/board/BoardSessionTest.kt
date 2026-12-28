package com.dirtyredz.astromath.board

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BoardSessionTest {
    private var time = 500_000L
    private fun open(saved: Long? = null) = checkNotNull(BoardSession.open(true, saved) { time })

    @Test fun phoneIgnoresEvenSavedBoardState() {
        assertNull(BoardSession.open(false, time) { time })
    }

    @Test fun onlyInputMovesTheDeadline() {
        val session = open()
        assertEquals(180_000L, session.remainingMillis())
        time += 179_999L
        assertEquals(1L, session.remainingMillis())
        session.interaction()
        time++
        assertEquals(179_999L, session.remainingMillis())
        session.interaction()
        time += 180_000L
        assertEquals(0L, session.remainingMillis())
        time++
        assertEquals(0L, session.remainingMillis())
    }

    @Test fun recreationPreservesOnlyAnActiveDeadline() {
        val session = open()
        time += 1_000L
        session.interaction()
        time += 179_999L
        assertEquals(1L, open(session.lastInput).remainingMillis())
        time++
        for (saved in listOf(session.lastInput, time + 1, -1L)) {
            assertEquals(180_000L, open(saved).remainingMillis())
        }
    }
}
