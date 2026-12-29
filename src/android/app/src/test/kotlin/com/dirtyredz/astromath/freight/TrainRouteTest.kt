package com.dirtyredz.astromath.freight

import com.dirtyredz.astromath.freight.Direction.*
import org.junit.Assert.*
import org.junit.Test

class TrainRouteTest {
    private val board = FreightBoard(13)
    private fun TrainRoute.drive(vararg steps: Direction) {
        steps.forEach { assertTrue(move(it)) }
    }

    @Test fun fifthCarBlocksClosingLoopButFirstCarAlwaysAllowsRewind() {
        val train = TrainRoute(board, 5)
        assertEquals(Cell(2, 11), train.behind(5))
        train.drive(UP, LEFT, DOWN, RIGHT, RIGHT, UP)
        assertEquals(Cell(2, 5), train.behind(5))
        assertFalse(train.move(LEFT))
        assertEquals(LEFT, train.bumper)
        assertEquals(10, train.load)
        train.drive(DOWN, LEFT, LEFT, UP, RIGHT, DOWN)
        assertEquals(1, train.trail.size)
        assertEquals(board.crates, train.crates)
        assertEquals(0, train.load)
    }

    @Test fun crossingVacatedPickupDoesNotCollectOrRestoreItTwice() {
        val train = TrainRoute(board, 2)
        train.drive(UP, LEFT, DOWN, RIGHT, UP, LEFT)
        assertEquals(10, train.load)
        assertNull(train.trail.last().pickup)
        train.drive(RIGHT)
        assertFalse(Cell(1, 5) in train.crates)
        train.drive(DOWN, LEFT, UP, RIGHT)
        assertEquals(board.crates, train.crates)
    }

    @Test fun boundaryShelfAndDuplicateValues() {
        val train = TrainRoute(board, 5)
        assertFalse(train.move(DOWN))
        train.drive(UP, RIGHT, RIGHT, UP, UP)
        assertFalse(train.move(LEFT))
        assertFalse(train.move(RIGHT))
        assertEquals(10, train.load)
        train.drive(DOWN)
        assertEquals(5, train.load)
        assertEquals(5, train.crates[Cell(4, 3)])
        assertFalse(Cell(4, 5) in train.crates)
    }
}
