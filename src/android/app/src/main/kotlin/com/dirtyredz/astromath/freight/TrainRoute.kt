package com.dirtyredz.astromath.freight

internal data class Step(val cell: Cell, val pickup: Int? = null)

internal class TrainRoute(val board: FreightBoard, private val cars: Int) {
    private val history = mutableListOf(Step(board.start))
    val trail: List<Step> get() = history
    val head get() = history.last().cell
    val predecessor get() = history.getOrNull(history.lastIndex - 1)?.cell
    private val remaining = board.crates.toMutableMap()
    val crates: Map<Cell, Int> get() = remaining
    var load = 0
        private set
    var bumper: Direction? = null
        private set

    // Offset counts steps behind the head, including cars queued below the entrance.
    fun behind(offset: Int): Cell {
        val index = history.lastIndex - offset
        return if (index >= 0) history[index].cell else board.start.copy(row = board.start.row - index)
    }

    fun canMove(direction: Direction): Boolean {
        val next = head.adjacent(direction)
        return next == predecessor || (next.column in 0..4 && next.row in 0..6 &&
            next !in board.shelves && (1..cars).none { behind(it) == next })
    }

    fun move(direction: Direction): Boolean {
        if (!canMove(direction)) {
            bumper = direction
            return false
        }
        bumper = null
        val next = head.adjacent(direction)
        if (next == predecessor) {
            val step = history.removeAt(history.lastIndex)
            step.pickup?.let {
                remaining[step.cell] = it
                load -= it
            }
        } else {
            val pickup = remaining.remove(next)
            history.add(Step(next, pickup))
            load += pickup ?: 0
        }
        return true
    }
}
