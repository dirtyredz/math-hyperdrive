package com.dirtyredz.astromath.shop

import org.junit.Assert.*
import org.junit.Test

class ShopCatalogTest {
    @Test fun starterAndUnlocks() {
        assertEquals(listOf("tempo", "ripple", "purl", "fizz", "bud", "prism", "nimbus"),
            Sidekick.entries.map { it.id })
        assertEquals(listOf(0, 140, 160, 180, 200, 220, 240), Sidekick.entries.map { it.price })
        assertEquals(setOf(Sidekick.TEMPO), Shop().owned)
        assertEquals(Sidekick.TEMPO, Shop().equipped)
        assertFalse(Shop().canBuy(Sidekick.TEMPO))
        for (item in Sidekick.entries.drop(1)) {
            assertFalse(Shop(item.price - 1L).canBuy(item))
            assertTrue(Shop(item.price.toLong()).canBuy(item))
        }
    }
}
