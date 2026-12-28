package com.dirtyredz.astromath.shop

import androidx.compose.runtime.*

internal sealed interface ShopState {
    data object Preview : ShopState
    data object Review : ShopState
    data class Saving(val action: ShopAction) : ShopState
    data class Failed(val action: ShopAction) : ShopState
}

internal class ShopFlow {
    var item by mutableStateOf(Sidekick.TEMPO)
        private set
    var state by mutableStateOf<ShopState>(ShopState.Preview)
        private set

    fun enter(shop: Shop) {
        item = shop.equipped
        state = ShopState.Preview
    }

    fun select(choice: Sidekick) {
        if (state == ShopState.Preview) item = choice
    }

    fun galleryAction(shop: Shop): ShopAction? = when {
        item == shop.equipped -> null
        item in shop.owned -> ShopAction.EQUIP
        shop.canBuy(item) -> ShopAction.BUY
        else -> null
    }

    fun review(shop: Shop, choice: Sidekick) {
        if (choice != item || !shop.canBuy(item)) return
        if (state == ShopState.Preview || state == ShopState.Failed(ShopAction.BUY)) state = ShopState.Review
    }

    fun submit(shop: Shop, choice: Sidekick, action: ShopAction): Boolean {
        if (choice != item || action != galleryAction(shop)) return false
        val required = if (action == ShopAction.BUY) ShopState.Review else ShopState.Preview
        if (state != required) return false
        state = ShopState.Saving(action)
        return true
    }

    fun finish(success: Boolean) {
        val pending = state as? ShopState.Saving ?: return
        state = if (success) ShopState.Preview else ShopState.Failed(pending.action)
    }

    fun back(): Boolean {
        if (state == ShopState.Preview) return true
        if (state !is ShopState.Saving) state = ShopState.Preview
        return false
    }
}
