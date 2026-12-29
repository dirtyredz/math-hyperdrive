package com.dirtyredz.astromath.hub

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.view.View.MeasureSpec
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import com.dirtyredz.astromath.freight.FreightController
import com.dirtyredz.astromath.drawing.ICE
import com.dirtyredz.astromath.drawing.MINT
import com.dirtyredz.astromath.drawing.SOFT
import com.dirtyredz.astromath.session.GameViewModel
import com.dirtyredz.astromath.session.GameViewModelTest
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ShipHubTest {
    @Test fun stationArtKeepsItsProportionsThroughTheActualHubCanvas() {
        val tall = render(1007, 2150, 102f)
        for ((height, hatch) in listOf(1790 to 52f, 2079 to 91.17f, 2092 to 93.6f)) {
            render(1007, height, hatch).forEachIndexed { i, title ->
                assertTrue("$title vs ${tall[i]}", title.aspect() / tall[i].aspect() in .9f..1.1f)
                assertTrue(title.height() >= .9f * tall[i].height())
            }
        }
        render(824, 1830, 102f)
        render(824, 1734, 98.55f)
    }

    @Config(sdk = [35], qualifiers = "420dpi")
    @Test fun compactButtonsRespectTheHighDensityTouchFloor() {
        render(900, 1600, 69.7f)
    }

    private val vm by lazy {
        GameViewModel(GameViewModelTest.Guest(), { 0L }, Dispatchers.Unconfined,
            CoroutineScope(Dispatchers.Unconfined))
    }
    private val view by lazy {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        activity.setContent { ShipHub(vm) }
        shadowOf(activity.mainLooper).idle()
        (activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup).getChildAt(0)
    }

    @Test fun cargoHatchStartsFreight() {
        render(824, 1830, 102f)
        val hatch = (view as RootForTest).semanticsOwner.getAllSemanticsNodes(mergingEnabled = false)
            .single { it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf("Cargo hatch, Freight Snake") }
        assertTrue(hatch.config[SemanticsActions.OnClick].action!!.invoke())
        assertTrue(vm.game is FreightController)
    }

    private fun render(width: Int, height: Int, expectedHeight: Float): List<Rect> {
        view.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY))
        view.layout(0, 0, width, height)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val nodes = (view as RootForTest).semanticsOwner.getAllSemanticsNodes(mergingEnabled = false)
        val scale = width / 412f
        val compact = expectedHeight < 92f
        return listOf("Cargo hatch, Freight Snake", "Lunar airlock, Moon Hop").mapIndexed { index, name ->
            val node = nodes.single { it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf(name) }
            assertNotNull(node.config.getOrNull(SemanticsActions.OnClick))
            val bounds = node.boundsInRoot
            assertEquals((19 + 193 * index) * scale, bounds.left, 1f)
            assertEquals(181 * scale, bounds.width, 1f)
            assertEquals(expectedHeight * scale, bounds.height, 1f)
            val icon = Rect()
            val caption = Rect()
            val title = Rect()
            val pixels = IntArray(bounds.width.toInt() * bounds.height.toInt())
            val w = bounds.width.toInt()
            bitmap.getPixels(pixels, 0, w, bounds.left.roundToInt(), bounds.top.roundToInt(),
                w, bounds.height.toInt())
            pixels.forEachIndexed { i, color ->
                val x = i % w
                val y = i / w
                val inIcon = if (compact) x < 47 * scale else y < bounds.height * .46f
                when (color) {
                    MINT -> icon
                    SOFT -> caption
                    ICE -> if (inIcon) icon else title
                    else -> null
                }?.union(x, y, x + 1, y + 1)
            }
            for (ink in listOf(icon, caption, title)) {
                assertTrue("$name at $height, $ink", !ink.isEmpty && ink.left > 3 * scale &&
                    ink.top > 3 * scale && ink.right < w - 3 * scale && ink.bottom < bounds.height - 3 * scale)
            }
            assertTrue(caption.bottom < title.top)
            assertTrue("$name at $height, icon=$icon caption=$caption title=$title",
                if (compact) icon.right < minOf(caption.left, title.left) else icon.bottom < caption.top)
            if (index == 1) assertTrue("moon $icon", icon.aspect() in .95f..1.053f)
            title
        }
    }
    private fun Rect.aspect() = width().toFloat() / height()
}
