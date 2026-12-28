package com.dirtyredz.astromath.game

import com.dirtyredz.astromath.session.displayBest
import com.dirtyredz.astromath.session.scoreText
import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreDisplayTest {
    @Test fun olderBestsDisplayInWholeHitsWithinThePatrolCeiling() {
        assertEquals(60, displayBest(72))
        assertEquals(40, displayBest(48))
        assertEquals(0, displayBest(0))
        assertEquals("40 / 60", scoreText(displayBest(48)))
        assertEquals("0 / 60", scoreText(0))
        assertEquals("60 / 60", scoreText(60))
    }
}
