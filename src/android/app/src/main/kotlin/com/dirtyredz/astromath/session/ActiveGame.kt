package com.dirtyredz.astromath.session

internal interface ActiveGame {
    fun pause()
    fun resume()
    fun saveSucceeded()
}
