package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.shop.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test

class ShopSessionTest {
    private val store = GameViewModelTest.Guest()
    private val queue = ArrayDeque<Runnable>()

    private fun load(): GameViewModel {
        val vm = GameViewModel(store, { 0L }, queuedIo(queue), CoroutineScope(Dispatchers.Unconfined))
        queue.removeFirst().run()
        return vm
    }

    @Test fun shopRequiresConfirmationLocksPendingWritesAndRetriesThroughReview() {
        store.shop = Shop(150)
        val vm = load()
        vm.navigate(Screen.SHOP)
        assertEquals(Sidekick.TEMPO, vm.shopFlow.item)
        vm.preview(Sidekick.NIMBUS)
        vm.reviewPurchase(Sidekick.NIMBUS)
        assertEquals(ShopState.Preview, vm.shopFlow.state)
        val item = Sidekick.RIPPLE
        vm.preview(item)
        vm.updateShop(item, ShopAction.EQUIP)
        vm.updateShop(item, ShopAction.BUY)
        assertTrue(queue.isEmpty())
        vm.reviewPurchase(item)
        vm.back()
        assertEquals(ShopState.Preview, vm.shopFlow.state)
        assertEquals(item, vm.shopFlow.item)
        vm.reviewPurchase(item)
        vm.preview(Sidekick.FIZZ)
        assertEquals(item, vm.shopFlow.item)
        store.unavailable = true
        repeat(2) { vm.updateShop(item, ShopAction.BUY) }
        vm.back()
        vm.hub()
        vm.start()
        assertEquals(Screen.SHOP, vm.screen)
        assertEquals(ShopState.Saving(ShopAction.BUY), vm.shopFlow.state)
        assertEquals(1, queue.size)
        queue.removeFirst().run()
        assertEquals(ShopState.Failed(ShopAction.BUY), vm.shopFlow.state)
        assertEquals(Shop(150), vm.session.shop)
        store.unavailable = false
        vm.reviewPurchase(item)
        assertEquals(ShopState.Review, vm.shopFlow.state)
        assertTrue(queue.isEmpty())
        vm.updateShop(item, ShopAction.BUY)
        queue.removeFirst().run()
        vm.updateShop(item, ShopAction.BUY)
        assertTrue(queue.isEmpty())
        assertEquals(Shop(10, setOf(Sidekick.TEMPO, item)), vm.session.shop)
        vm.updateShop(item, ShopAction.EQUIP)
        queue.removeFirst().run()
        assertEquals(3, store.shopWrites)
        assertEquals(item, vm.session.shop.equipped)
        vm.back()
        assertEquals(Screen.HUB, vm.screen)
        vm.navigate(Screen.SHOP)
        assertEquals(item, vm.shopFlow.item)
    }

    @Test fun delayedEquipFailureKeepsTheSessionAndRejectsDuplicateAndOffRouteRequests() {
        val item = Sidekick.RIPPLE
        store.shop = Shop(10, setOf(Sidekick.TEMPO, item))
        val vm = load()
        val before = vm.session
        vm.preview(item)
        vm.updateShop(item, ShopAction.EQUIP)
        assertTrue(queue.isEmpty())
        vm.navigate(Screen.SHOP)
        vm.preview(item)
        store.unavailable = true
        repeat(2) { vm.updateShop(item, ShopAction.EQUIP) }
        vm.back()
        vm.hub()
        assertEquals(Screen.SHOP, vm.screen)
        assertEquals(ShopState.Saving(ShopAction.EQUIP), vm.shopFlow.state)
        assertEquals(1, queue.size)
        queue.removeFirst().run()
        assertEquals(1, store.shopWrites)
        assertSame(before, vm.session)
        assertEquals(ShopState.Failed(ShopAction.EQUIP), vm.shopFlow.state)
        vm.back()
        assertEquals(ShopState.Preview, vm.shopFlow.state)
        assertEquals(item, vm.shopFlow.item)
        vm.back()
        vm.updateShop(item, ShopAction.EQUIP)
        assertTrue(queue.isEmpty())
    }
}
