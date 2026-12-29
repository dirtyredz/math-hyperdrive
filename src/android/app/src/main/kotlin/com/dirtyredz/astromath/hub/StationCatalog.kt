package com.dirtyredz.astromath.hub

enum class Station(val title: String, private val key: String? = null) {
    PATROL("Sum Patrol", "sum-patrol"),
    FREIGHT("Freight Snake", "planet-catch"),
    MOON("Moon Hop", "moon-hop"),
    REPAIR("Reactor Repair", "reactor-repair"),
    RUSH("Comet Rush");

    val ranked get() = key != null
    val activity get() = checkNotNull(key)
}
