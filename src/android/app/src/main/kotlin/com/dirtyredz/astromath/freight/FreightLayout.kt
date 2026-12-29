package com.dirtyredz.astromath.freight

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.math.floor

// All painters and hit tests use a surface WIDTH units wide inside the safe area.
internal class FreightLayout(widthDp: Float, heightDp: Float, val board: Boolean, still: Boolean) {
    val unit = widthDp / WIDTH
    val height = heightDp / unit
    private val minimum = 48f / unit
    private val touch = minOf(58f / unit, 132f)
    val bar = if (board) 8f else 32f
    val pause = Rect(651f - maxOf(47f, touch / 2), maxOf(0f, bar + 45 - maxOf(45f, touch / 2)),
        minOf(720f, 651f + maxOf(47f, touch / 2)), bar + 45 + maxOf(45f, touch / 2))
    val compact = board || height < 1460
    val equation = if (board) 155f else if (compact) 185f else 211f
    val equationHalf = if (compact) 47f else 67f
    val hints = !board && height >= 1490
    private val padHeight = maxOf(if (board) 94f else 136f, if (still) touch * 2 else touch)
    private val clearance = maxOf(20f, touch - padHeight / 2 + 4)
    private val bottomGap = if (hints) (height - 1314 - padHeight).coerceIn(clearance, 150f) else clearance
    val foot = height - bottomGap - padHeight - 6
    val pad = Rect(25f, foot + 6, 427f, foot + 6 + padHeight)
    val action = Rect(448f, pad.top, 695f, pad.bottom)
    val arrows = Direction.entries.associateWith { direction ->
        val mid = pad.center.y
        val half = maxOf(touch, pad.height / 2)
        when (direction) {
            Direction.UP -> Rect(159f, mid - half, 291f, mid)
            Direction.DOWN -> Rect(159f, mid, 291f, mid + half)
            Direction.LEFT -> Rect(25f, pad.top, 157f, pad.bottom)
            Direction.RIGHT -> Rect(293f, pad.top, 427f, pad.bottom)
        }
    }

    private val first = if (board) 283f else if (compact) 308f else 405f
    val pitch = minOf(if (board) 103f else 126f, (foot - first - 129f) / 6)
    val top = first + (foot - first - pitch * 6 - if (board) 129 else 147).coerceAtLeast(0f) / 2
    val end = top + 6 * pitch
    val scale = pitch / 126f
    val lessonTop = (height - 850) * .47f
    val retry = Rect(90f, lessonTop + 718, 630f, lessonTop + 818)
    val sharedY = (height * 412 / 720 - 390) / 2
    private val factor = 720f / 412
    val sharedRetry = Rect(46 * factor, (sharedY + 319) * factor, 366 * factor, (sharedY + 377) * factor)
    fun button(rect: Rect): Rect {
        val extra = maxOf(0f, (touch - rect.height) / 2)
        return Rect(rect.left, rect.top - extra, rect.right, rect.bottom + extra)
    }

    fun point(cell: Cell) = Offset(360 + (cell.column - 2) * pitch, top + cell.row * pitch)
    fun cell(p: Offset) = Cell(floor((p.x - 360) / pitch + 2.5f).toInt(),
        floor((p.y - top) / pitch + .5f).toInt())

    fun adjacent(head: Cell, d: Direction): Rect {
        val side = maxOf(minimum, pitch)
        val p = point(head)
        val x = p.x + d.dx * side
        val y = p.y + d.dy * side
        return Rect(x - side / 2, y - side / 2, x + side / 2, y + side / 2)
    }

    companion object {
        const val WIDTH = 720f
    }
}
