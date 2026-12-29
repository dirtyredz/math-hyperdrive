package com.dirtyredz.astromath.freight

import android.graphics.Path
import com.dirtyredz.astromath.drawing.Art
import androidx.compose.ui.geometry.Offset
import kotlin.math.atan2
import kotlin.math.sin

internal val night = 0xff07111f.toInt()
internal val snow = 0xffeaf7ff.toInt()
internal val aqua = 0xff58ffec.toInt()
internal val amber = 0xffffb349.toInt()
internal val reject = 0xffff7654.toInt()
internal val pale = 0xffabc6df.toInt()
internal val alloy = 0xffd8e8f6.toInt()
internal val slate = 0xff182534.toInt()

internal fun Art.plate(x: Float, y: Float, w: Float, h: Float, edge: Int = 0xff526980.toInt(),
                       radius: Float = 14f, line: Float = 2f) =
    box(x, y, w, h, radius, 0xff293c53.toInt(), edge, line, 0xff091322.toInt())

internal fun Art.stripes(x: Float, y: Float, count: Int) {
    repeat(count) { group(x + it * 20, y) { path("M0 12L7 0H17L10 12Z", amber) } }
}

private fun Art.lamp(x: Float, y: Float, w: Float, h: Float, color: Int, blur: Float? = null) {
    val radius = maxOf(w, h) * .8f + 10
    group(x + w / 2, y + h / 2) {
        if (blur != null) c.scale(w / 2 + blur, h / 2 + blur) else c.scale(radius, radius)
        glow(0f, 0f, 1f, (color and 0xffffff) or 0x50000000)
    }
    box(x, y, w, h, 3f, color)
}

internal fun Art.warehouse(l: FreightLayout, g: FreightEngine, signal: Int) {
    box(0f, 0f, 720f, l.height / 2, 0f, 0xff030918.toInt(), bottom = 0xff193457.toInt())
    box(0f, l.height / 2, 720f, l.height / 2, 0f, 0xff193457.toInt(), bottom = 0xff090f1c.toInt())
    for (i in 1..329) {
        box((i * 113.7f) % 720, kotlin.math.abs(sin(i * 61f)) * l.top,
            i % 3 + 1f, 2f, 1f, 0x85d9f3ff.toInt())
    }
    val rim = maxOf(68f, l.pitch / 2 + 5)
    box(9f, l.top - rim, 702f, 6 * l.pitch + 2 * rim, 17f, alloy, night, 5f, slate)
    box(20f, l.top - rim + 9, 680f, 6 * l.pitch + 2 * rim - 18, 11f, 0xff060e18.toInt())
    for (row in 0..6) {
        for (x in listOf(24f, 681f)) {
            val y = l.top + row * l.pitch
            box(x, y - 42, 15f, 84f, 4f, alloy, bottom = slate)
            lamp(x + 4, y - 25, 7f, 50f, if (row % 3 == 0) amber else 0xff6884a4.toInt())
        }
        for (col in 0..4) {
            val cell = Cell(col, row)
            val p = l.point(cell)
            group(p.x, p.y, l.scale) {
                box(-62f, -62f, 124f, 124f, 6f, 0xff24394d.toInt(), 0xff3b5166.toInt(), 1f, 0xff132331.toInt())
                for (x in listOf(-53f, 53f)) for (y in listOf(-53f, 53f)) dot(x, y, 2f, 0xff60758a.toInt())
                path("M-8 0H8M0 -8V8", 0xff527089.toInt(), 3f)
                if (cell in g.board.shelves) shelf()
                g.train.crates[cell]?.let { crate(it) }
            }
        }
    }
    group(360f, l.top, l.scale) {
        box(-102f, -63f, 204f, 118f, 9f, alloy, night, 4f, slate)
        box(-92f, -54f, 184f, 113f, 6f, 0xff04111b.toInt())
        stripes(-87f, -50f, 9)
        for (x in listOf(-86f, 76f)) lamp(x, -28f, 10f, 80f, signal)
        if (g.train.head != g.board.dock || g.reverseSteps > 1.5f) {
            label("DOCK", 0f, -8f, 34f, signal)
            path("M-20 34L0 20L20 34", signal, 6f)
        }
    }
}

private fun Art.shelf() {
    box(-57f, -48f, 114f, 112f, 9f, 0xff050b13.toInt())
    box(-56f, -57f, 112f, 108f, 6f, alloy, night, 3f, slate)
    box(-50f, -50f, 100f, 92f, 4f, night)
    repeat(3) { row ->
        val y = -45f + row * 29
        repeat(3) {
            val x = -45f + it * 31
            box(x, y, 27f, 24f, 2f, 0xff718395.toInt(), bottom = slate)
            box(x + 5, y + 6, 17f, 5f, 1f, night)
        }
        box(-51f, y + 22, 102f, 5f, 1f, alloy, bottom = slate)
    }
    stripes(-48f, 39f, 5)
}

internal fun Art.crate(n: Int, hot: Boolean = false) {
    val color = if (hot) reject else amber
    box(-50f, -40f, 100f, 99f, 10f, 0xbb020810.toInt())
    box(-49f, -49f, 98f, 99f, 9f, if (hot) 0xffffceb1.toInt() else 0xfffff2b0.toInt(),
        night, 4f, if (hot) 0xffae2618.toInt() else 0xffc25a0d.toInt())
    box(-39f, -38f, 78f, 76f, 7f, 0xff352817.toInt(), color, 2f, 0xff110f11.toInt())
    label(n.toString(), 0f, 0f, 53f, 0xfffff9dd.toInt(), 73f)
    for (x in listOf(-38f, 24f)) for (y in listOf(-47f, 39f))
        box(x, y, 14f, 9f, 2f, alloy, bottom = slate)
}

private fun Art.car() {
    box(-45f, -52f, 90f, 110f, 12f, night)
    box(-42f, -50f, 84f, 100f, 9f, alloy, bottom = slate)
    box(-37f, -45f, 74f, 90f, 7f, 0xff0c202b.toInt())
    box(-32f, -36f, 64f, 72f, 5f, 0xff6be5df.toInt(), bottom = 0xff0c4356.toInt())
    repeat(5) { box(-25f, -23f + it * 11, 50f, 7f, 1f, 0xff8bdddb.toInt(), bottom = 0xff155365.toInt()) }
    for (x in listOf(-44f, 36f)) lamp(x, -32f, 8f, 64f, aqua, blur = 8f)
}

private fun Art.locomotive() {
    box(-51f, -36f, 102f, 102f, 13f, night)
    for (x in listOf(-55f, 39f)) {
        box(x, -34f, 16f, 83f, 5f, alloy, night, 3f, slate)
        lamp(x + 3, -23f, 10f, 53f, aqua)
    }
    path("M-46 51V-27L-28 -56H28L46 -27V51Z", alloy)
    path("M-46 51V-27L-28 -56L-39 -24V51Z", 0xff597080.toInt())
    path("M46 51V-27L28 -56L39 -24V51Z", snow)
    box(-36f, -35f, 72f, 45f, 12f, 0xff25758a.toInt(), night, 4f, 0xff04111d.toInt())
    lamp(-26f, -29f, 52f, 6f, aqua)
    plate(-32f, 17f, 64f, 28f, radius = 4f)
    repeat(4) { box(-25f, 21f + it * 7, 50f, 3f, 1f, 0xff688099.toInt()) }
    for (x in listOf(-28f, 12f)) lamp(x, -50f, 16f, 9f, 0xffffffc8.toInt())
    lamp(-33f, 49f, 66f, 6f, amber, blur = 16f)
}

internal fun Art.train(l: FreightLayout, g: FreightEngine, input: FreightInput?) {
    val route = g.train
    val next = input?.direction?.let { route.head.adjacent(it) }
    val progress = input?.progress ?: 0f
    val shift = when {
        next == null -> g.reverseSteps
        next == route.predecessor -> progress
        else -> -progress
    }
    fun point(i: Int) = l.point(if (i < 0) checkNotNull(next) else route.behind(i))
    fun at(offset: Float): Offset {
        val i = kotlin.math.floor(offset).toInt()
        val a = point(i)
        return a + (point(i + 1) - a) * (offset - i)
    }
    val head = at(shift)
    val rail = Path()
    rail.moveTo(head.x, head.y)
    for (i in shift.toInt().coerceAtLeast(0)..route.trail.lastIndex) {
        if (i < shift) continue
        val p = point(i)
        rail.lineTo(p.x, p.y)
    }
    fun stroke(color: Int, width: Float) = c.drawPath(rail, brush(color, width * l.scale))
    stroke(night, 35f)
    stroke(0xff20868f.toInt(), 26f)
    stroke(0xff083846.toInt(), 19f)
    stroke(aqua, 7f)
    c.save()
    c.clipRect(12f, l.top - 68, 708f, l.end + l.pitch / 2)
    for (i in g.cars downTo 0) {
        val p = at(i + shift)
        val delta = p - at(i + shift + .001f)
        val angle = atan2(delta.x, -delta.y) * 57.29578f
        group(p.x, p.y, l.scale, angle) { if (i == 0) locomotive() else car() }
    }
    c.restore()
    if (g.phase != FreightPhase.DRIVING) return
    route.bumper?.let {
        group(head.x, head.y, l.scale, atan2(it.dx.toFloat(), -it.dy.toFloat()) * 57.29578f) {
            lamp(-33f, -61f, 66f, 11f, reject)
        }
    }
    if (next != null) {
        var p = head
        var cell = route.head
        for (d in checkNotNull(input).lead) {
            cell = cell.adjacent(d)
            val to = l.point(cell)
            val length = (to - p).getDistance()
            var distance = 0f
            while (distance < length) {
                val a = p + (to - p) * (distance / length)
                val b = p + (to - p) * minOf(1f, (distance + 8) / length)
                c.drawLine(a.x, a.y, b.x, b.y, brush(aqua, 7f))
                distance += 22
            }
            p = to
        }
        dot(p.x, p.y, 39 * l.scale, 0x42c6ffff)
        dot(p.x, p.y, 39 * l.scale, snow, 4f)
    } else if (route.head == g.board.start && !g.still) {
        group(head.x, head.y, l.scale) {
            path("M0 -66V-74M0 -88V-96M0 -110V-118M-20 -69L0 -83L20 -69", aqua, 7f)
        }
    }
}
