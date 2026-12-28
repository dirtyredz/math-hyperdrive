package com.dirtyredz.astromath.reactor

internal enum class Danger { CALM, WARNING, CRITICAL, EXPLOSION }

internal class ReactorCountdown {
    var remaining = 30_000L
        private set
    val seconds get() = ((remaining + 999) / 1000).toInt()
    val display get() = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    val segments get() = minOf(15, (seconds + 1) / 2)
    val danger get() = when {
        remaining == 0L -> Danger.EXPLOSION
        remaining <= 5000 -> Danger.CRITICAL
        remaining <= 12000 -> Danger.WARNING
        else -> Danger.CALM
    }

    fun charge(ms: Long) {
        remaining -= ms.coerceIn(0L, remaining)
    }

    fun award() {
        remaining += 8000
    }
}
