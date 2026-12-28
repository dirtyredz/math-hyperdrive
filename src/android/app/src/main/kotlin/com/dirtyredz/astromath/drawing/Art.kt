package com.dirtyredz.astromath.drawing

import android.graphics.*
import android.util.SparseArray
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.core.graphics.PathParser

const val INK = -0xf7f1ce
const val ICE = -0xa0001
const val MINT = -0xad0015
const val GOLD = -0x20ac
const val HOT = -0xaf9c
const val STEEL = -0xaca257
const val SOFT = -0x463101
const val GLASS = -0xdacb8b
const val BLUE = -0xf96c28
const val ORANGE = -0xb8c9

@Composable
fun Illustration(modifier: Modifier, height: Float = 915f, width: Float = 412f,
                 draw: Art.() -> Unit) {
    val art = remember { Art() }
    ComposeCanvas(modifier) {
        val canvas = drawContext.canvas.nativeCanvas
        canvas.save()
        canvas.scale(size.width / width, size.height / height)
        art.render(canvas, draw)
        canvas.restore()
    }
}

class Art {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val paths = mutableMapOf<String, Path>()
    private val glows = SparseArray<Shader>()
    private class Gradient(val y: Int, val h: Int, val top: Int, val bottom: Int, val shader: Shader)
    private val gradients = ArrayList<Gradient>()

    private fun gradient(y: Float, h: Float, top: Int, bottom: Int): Shader {
        for (i in gradients.indices) {
            val g = gradients[i]
            if (g.y == y.toInt() && g.h == h.toInt() && g.top == top && g.bottom == bottom) return g.shader
        }
        val shader = LinearGradient(0f, y, 0f, y + h, top, bottom, Shader.TileMode.CLAMP)
        gradients.add(Gradient(y.toInt(), h.toInt(), top, bottom, shader))
        return shader
    }

    private var target: Canvas? = null
    val c get() = checkNotNull(target)

    fun render(canvas: Canvas, draw: Art.() -> Unit) {
        target = canvas
        draw()
        target = null
    }

    fun brush(color: Int, stroke: Float = 0f, shader: Shader? = null): Paint {
        paint.shader = shader
        paint.color = color
        paint.style = if (stroke > 0) Paint.Style.STROKE else Paint.Style.FILL
        paint.strokeWidth = stroke
        return paint
    }

    inline fun group(x: Float, y: Float, scale: Float = 1f, angle: Float = 0f, body: Art.() -> Unit) {
        c.save()
        c.translate(x, y)
        c.rotate(angle)
        c.scale(scale, scale)
        body()
        c.restore()
    }

    inline fun mirror(x: Float = 206f, body: Art.() -> Unit) {
        body()
        c.save()
        c.translate(2 * x, 0f)
        c.scale(-1f, 1f)
        body()
        c.restore()
    }

    fun path(data: String, color: Int, stroke: Float = 0f, shader: Shader? = null) {
        val path = paths.getOrPut(data) { requireNotNull(PathParser.createPathFromPathData(data)) }
        c.drawPath(path, brush(color, stroke, shader))
    }

    fun dot(x: Float, y: Float, r: Float, color: Int, stroke: Float = 0f) =
        c.drawCircle(x, y, r, brush(color, stroke))

    fun glow(x: Float, y: Float, radius: Float, color: Int) = group(x, y, radius) {
        val shader = glows[color] ?: RadialGradient(0f, 0f, 1f, color, color and 0xffffff, Shader.TileMode.CLAMP)
            .also { glows.put(color, it) }
        c.drawCircle(0f, 0f, 1f, brush(ICE, shader = shader))
    }

    fun box(x: Float, y: Float, w: Float, h: Float, r: Float, color: Int,
            edge: Int = 0, line: Float = 3f, bottom: Int = color) {
        val shader = if (color == bottom) null else gradient(y, h, color, bottom)
        c.drawRoundRect(x, y, x + w, y + h, r, r, brush(color, shader = shader))
        if (edge != 0) c.drawRoundRect(x, y, x + w, y + h, r, r, brush(edge, line))
    }

    fun label(text: String, x: Float, y: Float, size: Float, color: Int = ICE, max: Float = 400f,
              align: Paint.Align = Paint.Align.CENTER, outline: Boolean = false) {
        val p = brush(color)
        p.textSize = size
        if (p.measureText(text) > max) p.textSize *= max / p.measureText(text)
        p.textAlign = align
        val baseline = y - (p.ascent() + p.descent()) / 2
        if (outline) c.drawText(text, x, baseline, brush(INK, 4f))
        c.drawText(text, x, baseline, brush(color))
        p.textAlign = Paint.Align.CENTER
    }
}

fun Art.button(y: Float, title: String, primary: Boolean = false) {
    box(46f, y, 320f, 58f, 18f, if (primary) 0xfffff99d.toInt() else GLASS,
        if (primary) ICE else STEEL, 3f, if (primary) 0xffff961a.toInt() else INK)
    label(title, 206f, y + 28, 23f, if (primary) INK else ICE, 288f)
}
