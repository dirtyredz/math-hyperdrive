package com.dirtyredz.astromath.board

internal class BoardSession private constructor(initial: Long, private val now: () -> Long) {
    var lastInput = initial
        private set

    fun interaction() {
        lastInput = now()
    }

    fun remainingMillis() = (TIMEOUT - (now() - lastInput)).coerceAtLeast(0L)

    companion object {
        private const val TIMEOUT = 180_000L

        fun open(boardMode: Boolean, restoredLastInput: Long?, now: () -> Long): BoardSession? {
            if (!boardMode) return null
            val start = now()
            val valid = restoredLastInput?.takeIf { it in 0L..start && start - it < TIMEOUT }
            return BoardSession(valid ?: start, now)
        }
    }
}
