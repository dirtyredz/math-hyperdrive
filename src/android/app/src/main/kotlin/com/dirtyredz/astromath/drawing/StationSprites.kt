package com.dirtyredz.astromath.drawing

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.res.imageResource

internal class StationSprites(private val resources: Resources) {
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val bounds = RectF()

    fun load(id: Int) = ImageBitmap.imageResource(resources, id).asAndroidBitmap()

    fun draw(canvas: Canvas, image: Bitmap, originX: Float, originY: Float, opacity: Float = 1f) {
        paint.alpha = (255 * opacity).toInt()
        bounds.set(-originX, -originY, image.width - originX, image.height - originY)
        canvas.drawBitmap(image, null, bounds, paint)
    }
}
