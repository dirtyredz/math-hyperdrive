package com.dirtyredz.astromath.cockpit

internal class FlightRenderCache {
    val text = DashboardText()
    private var frame: WindowFrame? = null

    fun window(y: Float): WindowFrame =
        frame?.takeIf { it.y == y } ?: WindowFrame(y).also { frame = it }
}
