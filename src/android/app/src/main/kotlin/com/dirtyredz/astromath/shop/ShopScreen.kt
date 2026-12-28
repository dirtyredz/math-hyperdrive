package com.dirtyredz.astromath.shop

import android.graphics.Paint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import com.dirtyredz.astromath.drawing.*
import com.dirtyredz.astromath.players.*

@Composable
internal fun ShopScreen(
    shop: Shop, flow: ShopFlow, select: (Sidekick) -> Unit, review: (Sidekick) -> Unit,
    submit: (Sidekick, ShopAction) -> Unit, hub: () -> Unit, back: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val height = 412f * maxHeight.value / maxWidth.value
        val item = flow.item
        val state = flow.state
        val saving = state is ShopState.Saving
        if (state == ShopState.Preview || state == ShopState.Saving(ShopAction.EQUIP)) {
            Gallery(height, shop, item, saving, flow.galleryAction(shop), select, review, submit, hub)
        } else {
            Purchase(height, shop, item, state, review, submit, back)
        }
    }
}

@Composable
private fun BoxWithConstraintsScope.Gallery(
    height: Float, shop: Shop, item: Sidekick, saving: Boolean, available: ShopAction?,
    select: (Sidekick) -> Unit, review: (Sidekick) -> Unit,
    submit: (Sidekick, ShopAction) -> Unit, hub: () -> Unit,
) {
    val compact = ((915f - height) / 183f).coerceIn(0f, 1f)
    val deck = height - 459 + 55 * compact
    val cardHeight = 130 - 19 * compact
    val name = item.title
    val balance = shop.balance
    val owned = item in shop.owned
    val equipped = item == shop.equipped
    val message = when {
        saving -> "Equipping $name…"
        equipped && item == Sidekick.TEMPO -> "Tempo is free and equipped."
        equipped -> "$name is equipped."
        owned -> "You own $name. ${shop.equipped.title} is equipped."
        shop.canBuy(item) -> "You’ll have ${balance - item.price} points left."
        else -> "You need ${item.price - balance} more points."
    }
    Illustration(Modifier.fillMaxSize().semantics {
        contentDescription = "Sidekick shop. $balance points. $name. $message"
        liveRegion = LiveRegionMode.Polite
    }, height) {
        sky()
        label("Shop", 193f, 45f, 30f, GOLD, outline = true)
        box(271f, 19f, 119f, 57f, 16f, INK, STEEL, 2f)
        label("✦  $balance pts", 330f, 47f, 17f, GOLD, 105f)
        label("SIDEKICKS", 206f, 106f, 17f, MINT, outline = true)
        val y = (deck + 60) / 2
        glow(206f, y, 190 - 60 * compact, 0xff00ebff.toInt())
        group(206f, y, 2.24f - .92f * compact) { sidekick(item) }
        label(name, 206f, deck - 44, 31f, outline = true)
        group(0f, deck) {
            path("M0 -22L80 0H332L412 -22V465H0Z", GLASS)
            box(0f, 10f, 412f, 455f, 0f, GLASS, bottom = INK)
            path("M0 -13L80 9H332L412 -13", STEEL, 6f)
            path("M128 9H284", MINT, 4f)
        }
        label(message, 206f, height - 106, 16f, if (owned || shop.canBuy(item)) MINT else GOLD,
            364f, outline = true)
    }
    PilotButton(19f, "‹ Hub", 22f, 87f, enabled = !saving, action = hub)
    Sidekick.entries.forEachIndexed { index, choice ->
        val x = if (index < 4) 22f + index * 94 else 69f + (index - 4) * 94
        val y = deck + 29 - 9 * compact + (index / 4) * (cardHeight + 10)
        val status = when (choice) {
            shop.equipped -> "Equipped"
            in shop.owned -> "Owned"
            else -> "${choice.price} pts"
        }
        val active = choice == item
        Illustration(place(x, y, 86f, cardHeight).semantics {
            contentDescription = "${choice.title}, $status"
            selected = active
        }.clickable(enabled = !saving, role = Role.Button) { select(choice) }, cardHeight, 86f) {
            box(1f, 1f, 84f, cardHeight - 2, 16f, if (active) 0xff144671.toInt() else INK,
                if (active) MINT else STEEL, if (active) 3f else 1.5f)
            group(43f, 41f - compact * 9, .68f - .12f * compact) { sidekick(choice) }
            label(choice.title, 43f, cardHeight - 36, 15f, max = 76f)
            label(status, 43f, cardHeight - 15, 13f, if (choice in shop.owned) MINT else GOLD, 78f)
        }
    }
    val action = when {
        saving -> "Equipping…"
        available == ShopAction.EQUIP -> "Equip $name"
        available == ShopAction.BUY -> "Buy $name · ${item.price} pts"
        else -> "Back to hub"
    }
    PilotButton(height - 76, action, primary = true, enabled = !saving) {
        when (available) {
            ShopAction.EQUIP -> submit(item, ShopAction.EQUIP)
            ShopAction.BUY -> review(item)
            null -> hub()
        }
    }
}

@Composable
private fun BoxWithConstraintsScope.Purchase(
    height: Float, shop: Shop, item: Sidekick, state: ShopState,
    review: (Sidekick) -> Unit, submit: (Sidekick, ShopAction) -> Unit, back: () -> Unit,
) {
    val failed = state is ShopState.Failed
    val saving = state is ShopState.Saving
    val equip = state == ShopState.Failed(ShopAction.EQUIP)
    val name = item.title
    val title = when {
        equip -> "Couldn’t equip $name"
        failed -> "Purchase failed"
        else -> "Buy $name?"
    }
    val balance = shop.balance
    val remaining = balance - item.price
    val outcome = if (equip) "$name wasn’t equipped." else "$name wasn’t unlocked."
    val kept = "${shop.equipped.title} is still equipped."
    val detail = if (failed) "$outcome No points spent. $kept"
        else "$name costs ${item.price} points. $remaining points left."
    val top = (height - 620f) / 2
    Illustration(Modifier.fillMaxSize().semantics {
        contentDescription = "$title. Balance $balance. $detail"
        liveRegion = LiveRegionMode.Polite
    }, height) {
        sky()
        group(0f, height - 915f) { city() }
        group(0f, top) {
            label("SIDEKICK SHOP", 206f, 0f, 17f, MINT, outline = true)
            label(title, 206f, 42f, 31f, GOLD, 360f, outline = true)
            glow(206f, 171f, 148f, 0xff00ebff.toInt())
            group(206f, 171f, 1.94f) { sidekick(item) }
            panel(298f, 219f, if (failed) HOT else MINT)
            if (failed) {
                label(outcome, 206f, 337f, 20f, max = 330f, outline = true)
                label("No points spent.", 206f, 378f, 18f, MINT, outline = true)
                label(kept, 206f, 409f, 17f, SOFT, 330f, outline = true)
                box(45f, 440f, 322f, 55f, 14f, INK)
                label("Balance", 66f, 468f, 17f, ICE, 110f, Paint.Align.LEFT)
                label("✦ $balance pts", 343f, 468f, 17f, GOLD, 150f, Paint.Align.RIGHT)
            } else {
                label("Your balance", 50f, 344f, 18f, ICE, 156f, Paint.Align.LEFT)
                label("$balance pts", 362f, 344f, 19f, GOLD, 148f, Paint.Align.RIGHT)
                label(name, 50f, 397f, 18f, ICE, 156f, Paint.Align.LEFT)
                label("−${item.price} pts", 362f, 397f, 19f, ICE, 148f, Paint.Align.RIGHT)
                path("M49 431H363", STEEL, 2f)
                label("Points left", 50f, 475f, 20f, MINT, 156f, Paint.Align.LEFT)
                label("$remaining pts", 362f, 475f, 20f, MINT, 148f, Paint.Align.RIGHT)
            }
        }
    }
    if (equip) {
        PilotButton(top + 560, "Back to shop", primary = true, action = back)
        return
    }
    PilotButton(top + 560, if (failed) "Shop" else "Cancel", 24f, 150f, enabled = !saving, action = back)
    val buy = when {
        saving -> "Saving…"
        failed -> "Try again"
        else -> "Buy · ${item.price} pts"
    }
    PilotButton(top + 560, buy, 186f, 202f, primary = true, enabled = !saving) {
        if (failed) review(item) else submit(item, ShopAction.BUY)
    }
}
