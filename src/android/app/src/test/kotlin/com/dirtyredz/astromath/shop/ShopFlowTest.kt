package com.dirtyredz.astromath.shop

import com.dirtyredz.astromath.shop.ShopAction.*
import com.dirtyredz.astromath.shop.Sidekick.*
import org.junit.Assert.*
import org.junit.Test

class ShopFlowTest {
    private val flow = ShopFlow()
    private val shop = Shop(140, setOf(TEMPO, BUD), BUD)

    @Test fun entryAndInvalidRequestsKeepTheGalleryOpen() {
        flow.enter(shop)
        assertEquals(BUD, flow.item)
        assertNull(flow.galleryAction(shop))
        assertFalse(flow.submit(shop, BUD, EQUIP))
        flow.select(NIMBUS)
        assertNull(flow.galleryAction(shop))
        flow.review(shop, NIMBUS)
        assertFalse(flow.submit(shop, NIMBUS, BUY))
        assertFalse(flow.submit(shop, NIMBUS, EQUIP))
        flow.select(RIPPLE)
        flow.review(shop, TEMPO)
        assertFalse(flow.submit(shop, TEMPO, EQUIP))
        assertFalse(flow.submit(shop, RIPPLE, BUY))
        assertTrue(flow.back())
    }

    @Test fun purchaseLocksSelectionAndRetryRequiresAnotherConfirmation() {
        flow.enter(shop)
        flow.select(RIPPLE)
        assertEquals(BUY, flow.galleryAction(shop))
        flow.review(shop, RIPPLE)
        flow.select(BUD)
        assertEquals(RIPPLE, flow.item)
        assertEquals(ShopState.Review, flow.state)
        assertFalse(flow.submit(shop.copy(balance = 0), RIPPLE, BUY))
        assertFalse(flow.submit(shop, PURL, BUY))
        assertTrue(flow.submit(shop, RIPPLE, BUY))
        assertFalse(flow.submit(shop, RIPPLE, BUY))
        assertFalse(flow.back())
        assertEquals(ShopState.Saving(BUY), flow.state)
        flow.finish(false)
        assertEquals(ShopState.Failed(BUY), flow.state)
        assertFalse(flow.submit(shop, RIPPLE, BUY))
        flow.review(shop, RIPPLE)
        assertEquals(ShopState.Review, flow.state)
        assertFalse(flow.back())
        assertEquals(RIPPLE, flow.item)
        flow.review(shop, RIPPLE)
        assertTrue(flow.submit(shop, RIPPLE, BUY))
        flow.finish(true)
        assertEquals(ShopState.Preview, flow.state)
        assertEquals(EQUIP, flow.galleryAction(shop.copy(owned = shop.owned + RIPPLE)))
    }

    @Test fun equipSavesDirectlyAndFailureReturnsToTheSameSelection() {
        flow.enter(shop)
        flow.select(TEMPO)
        assertEquals(EQUIP, flow.galleryAction(shop))
        assertTrue(flow.submit(shop, TEMPO, EQUIP))
        flow.select(BUD)
        assertFalse(flow.back())
        assertEquals(ShopState.Saving(EQUIP), flow.state)
        flow.finish(false)
        flow.review(shop, TEMPO)
        assertEquals(ShopState.Failed(EQUIP), flow.state)
        assertFalse(flow.back())
        assertEquals(TEMPO, flow.item)
        assertTrue(flow.back())
        flow.enter(shop)
        assertEquals(BUD, flow.item)
    }
}
