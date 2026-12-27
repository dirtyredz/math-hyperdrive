package com.dirtyredz.astromath.shop

enum class Sidekick(val id: String, val title: String, val price: Int) {
    TEMPO("tempo", "Tempo", 0),
    RIPPLE("ripple", "Ripple", 140),
    PURL("purl", "Purl", 160),
    FIZZ("fizz", "Fizz", 180),
    BUD("bud", "Bud", 200),
    PRISM("prism", "Prism", 220),
    NIMBUS("nimbus", "Nimbus", 240),
}

data class Shop(
    val balance: Long = 0,
    val owned: Set<Sidekick> = setOf(Sidekick.TEMPO),
    val equipped: Sidekick = Sidekick.TEMPO,
) {
    fun canBuy(item: Sidekick) = item !in owned && balance >= item.price
}

enum class ShopAction { BUY, EQUIP }

/** Receipt rules versions whose points are shop credit. A rules bump adds its version here. */
val CREDIT_RULES = setOf(1, 2)

fun shopCredit(rules: Int, points: Int) = if (rules in CREDIT_RULES) points else 0
