package com.dirtyredz.astromath.freight

import org.junit.Assert.*
import org.junit.Test

internal fun FreightBoard.path(side: Boolean = false, wrong: Boolean = false): List<Direction> {
    val aisle = when {
        side -> "URRUUULL"
        late -> "LURULURU"
        else -> "ULLUURRU"
    }
    return (aisle + if (wrong) "RULU" else "UU").map {
        when (it) {
            'L' -> if (reflected) Direction.RIGHT else Direction.LEFT
            'R' -> if (reflected) Direction.LEFT else Direction.RIGHT
            else -> Direction.UP
        }
    }
}

class FreightBoardTest {
    @Test fun approvedThirteen() {
        val board = FreightBoard(13)
        assertEquals(mapOf(
            Cell(1, 5) to 10, Cell(2, 2) to 3, Cell(3, 1) to 2,
            Cell(4, 5) to 5, Cell(4, 3) to 5, Cell(0, 1) to 8, Cell(4, 0) to 7,
        ), board.crates)
        assertEquals(normalShelves, board.shelves)
        assertEquals(normalShelves - Cell(1, 4) + Cell(0, 4), FreightBoard(13, late = true).shelves)
    }

    private val normalShelves = setOf(
        Cell(1, 1), Cell(1, 2), Cell(3, 3), Cell(1, 4), Cell(3, 4), Cell(0, 6), Cell(4, 6),
    )

    @Test fun bothAislesWorkForEveryTargetLayoutAndTrain() {
        val flags = listOf(false, true)
        for (late in flags) for (mirror in flags) for (target in 0..999) {
            val board = FreightBoard(target, late, mirror, target % 6)
            assertEquals(16, (board.shelves + board.crates.keys + board.start + board.dock).size)
            assertTrue(board.crates.values.all { it >= 0 })
            for (side in flags) {
                val steps = board.path(side)
                for (cars in 0..5) {
                    val train = TrainRoute(board, cars)
                    for (direction in steps) assertTrue(train.move(direction))
                    assertEquals(board.dock, train.head)
                    assertEquals(target, train.load)
                    assertEquals(if (side) 3 else 2, 7 - train.crates.size)
                }
            }
        }
    }
}
