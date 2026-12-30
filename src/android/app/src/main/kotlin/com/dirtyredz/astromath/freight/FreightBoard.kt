package com.dirtyredz.astromath.freight

internal data class Cell(val column: Int, val row: Int) {
    fun adjacent(direction: Direction) = Cell(column + direction.dx, row + direction.dy)
}

internal enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0)
}

internal class FreightBoard(
    target: Int,
    val late: Boolean = false,
    val reflected: Boolean = false,
    variant: Int = 0,
) {
    companion object {
        fun inBounds(cell: Cell) = cell.column in 0..4 && cell.row in 0..6
    }

    val start = Cell(2, 6)
    val dock = Cell(2, 0)
    private fun cell(x: Int, y: Int) = Cell(if (reflected) 4 - x else x, y)

    val shelves = setOf(
        cell(1, 1), cell(1, 2), cell(3, 3), cell(if (late) 0 else 1, 4),
        cell(3, 4), cell(0, 6), cell(4, 6),
    )
    val crates: Map<Cell, Int>

    init {
        require(target in 0..999 && variant in 0..5)
        // Both aisles converge on (2,2). Split the other part again on the long aisle.
        val part = when {
            target < 2 -> target
            target <= 10 -> 1 + (target / 2 - 1 + variant) % (target - 1)
            else -> {
                val tens = (target - 1) / 10
                10 * (tens - variant % tens)
            }
        }
        val first = if (variant % 2 == 0) part else target - part
        val side = if (first < 2) first else 1 + (first / 2 - 1 + variant) % (first - 1)
        crates = mapOf(
            cell(1, 5) to first, cell(2, 2) to target - first,
            cell(4, 5) to side, cell(4, 3) to first - side,
            cell(3, 1) to 2 + variant % 3, cell(0, 1) to target / 2 + 2,
            cell(4, 0) to target / 2 + 1,
        )
    }
}
