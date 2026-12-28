package com.dirtyredz.astromath.session

import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.bonus.RushController
import com.dirtyredz.astromath.bonus.Wave
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dirtyredz.astromath.audio.GameAudio
import com.dirtyredz.astromath.cockpit.PatrolController
import com.dirtyredz.astromath.catching.CatchController
import com.dirtyredz.astromath.moon.MoonController
import com.dirtyredz.astromath.reactor.ReactorController
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.storage.PlayerStore
import com.dirtyredz.astromath.shop.*
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.withLock

enum class Screen { LOADING, LOAD_FAILED, HUB, SHOP, LOCKER, SETTINGS, PILOTS, ADD, EDIT, CUSTOMIZE, BESTS, FLIGHT, PAUSE, SAVING, FAILED, RESULTS }

enum class ShopStep { PREVIEW, CONFIRM, SAVING, FAILED }

class GameViewModel(
    private val store: PlayerStore,
    private val now: () -> Long = SystemClock::elapsedRealtime,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) : ViewModel(scope) {
    private val audio = GameAudio()
    var foreground by mutableStateOf(false)
        private set
    var settings by mutableStateOf(store.settings())
        private set
    var screen by mutableStateOf(Screen.LOADING)
        private set
    private var current by mutableStateOf<PlayerSession?>(null)
    val session get() = checkNotNull(current)
    val player get() = session.active
    val best get() = session.best(player)
    private lateinit var retryLoad: () -> Unit
    lateinit var pending: RunCommit
        private set
    lateinit var result: CommittedRun
        private set
    var loadingPlayer by mutableStateOf<Player?>(null)
        private set
    internal lateinit var game: ActiveGame
        private set

    init {
        load(null, Screen.HUB, store::load)
    }

    // Navigation stays locked until the selected ID and its grade records arrive together.
    private fun load(target: Player?, destination: Screen, operation: () -> PlayerSession?) {
        loadingPlayer = target
        retryLoad = { load(target, destination, operation) }
        screen = Screen.LOADING
        viewModelScope.launch {
            val loaded = stored(operation)
            if (loaded == null) {
                screen = Screen.LOAD_FAILED
            } else {
                current = loaded
                if (destination == Screen.FLIGHT) begin(Station.PATROL) else screen = destination
            }
        }
    }

    fun retry() {
        when (screen) {
            Screen.LOAD_FAILED -> retryLoad()
            Screen.FAILED -> save()
            else -> Unit
        }
    }

    fun configure(value: DeviceSettings) {
        settings = value
        store.configure(value)
        audio.enabled = foreground && !value.muted
    }

    fun visibility(active: Boolean) {
        if (!active && screen == Screen.FLIGHT) game.pause()
        foreground = active
        audio.enabled = active && !settings.muted
        if (active && screen == Screen.FLIGHT) game.resume()
    }

    var preview by mutableStateOf(Sidekick.TEMPO)
        private set
    var shopStep by mutableStateOf(ShopStep.PREVIEW)
        private set

    fun preview(item: Sidekick) {
        if (screen == Screen.SHOP && shopStep == ShopStep.PREVIEW) preview = item
    }

    fun reviewPurchase(item: Sidekick) {
        if (screen != Screen.SHOP || preview != item || !session.shop.canBuy(item)) return
        if (shopStep == ShopStep.PREVIEW || shopStep == ShopStep.FAILED) shopStep = ShopStep.CONFIRM
    }

    fun updateShop(item: Sidekick, action: ShopAction) {
        if (screen != Screen.SHOP || preview != item) return
        val shop = session.shop
        when (action) {
            ShopAction.BUY -> if (shopStep != ShopStep.CONFIRM || !shop.canBuy(item)) return
            ShopAction.EQUIP -> if (shopStep != ShopStep.PREVIEW || item !in shop.owned || item == shop.equipped) return
        }
        val id = player.id
        shopStep = ShopStep.SAVING
        viewModelScope.launch {
            val saved = stored { store.updateShop(id, item, action) }
            if (saved == null) {
                shopStep = ShopStep.FAILED
            } else {
                current = saved
                shopStep = ShopStep.PREVIEW
            }
        }
    }

    fun navigate(destination: Screen) {
        val allowed = when (screen) {
            Screen.HUB -> setOf(Screen.PILOTS, Screen.LOCKER, Screen.BESTS, Screen.SHOP)
            Screen.SHOP -> if (shopStep == ShopStep.PREVIEW) setOf(Screen.HUB) else emptySet()
            Screen.LOCKER -> setOf(Screen.SETTINGS, Screen.EDIT, Screen.CUSTOMIZE, Screen.PILOTS, Screen.HUB)
            Screen.PILOTS -> setOf(Screen.ADD, Screen.HUB)
            Screen.ADD -> setOf(Screen.PILOTS)
            Screen.SETTINGS, Screen.CUSTOMIZE, Screen.EDIT -> setOf(Screen.LOCKER)
            Screen.RESULTS -> setOf(Screen.BESTS, Screen.HUB)
            Screen.BESTS, Screen.PAUSE -> setOf(Screen.HUB)
            else -> emptySet()
        }
        if (destination !in allowed) return
        if (destination == Screen.SHOP) preview = session.shop.equipped
        screen = destination
    }

    fun hub() = navigate(Screen.HUB)

    fun back() {
        when (screen) {
            Screen.SHOP -> when (shopStep) {
                ShopStep.PREVIEW -> hub()
                ShopStep.SAVING -> Unit
                else -> shopStep = ShopStep.PREVIEW
            }
            Screen.FLIGHT -> {
                val previewing = (game as? RushController)?.engine?.phase == Wave.INTRO
                pause()
                if (previewing) hub()
            }
            Screen.PAUSE -> resume()
            Screen.ADD -> navigate(Screen.PILOTS)
            Screen.SETTINGS, Screen.EDIT, Screen.CUSTOMIZE -> navigate(Screen.LOCKER)
            else -> hub()
        }
    }

    fun select(target: Player, fly: Boolean) {
        if (screen != Screen.PILOTS || target !in session.pilots) return
        load(target, if (fly) Screen.FLIGHT else Screen.HUB) { store.select(target.id) }
    }

    fun savePilot(target: Player) {
        if (target.nickname.isBlank()) return
        when (screen) {
            Screen.ADD -> if (session.pilots.any { it.id == target.id }) return
            Screen.EDIT, Screen.CUSTOMIZE -> if (target.id != player.id) return
            else -> return
        }
        load(target, if (screen == Screen.ADD) Screen.HUB else Screen.LOCKER) { store.save(target) }
    }

    fun start() {
        when (screen) {
            Screen.HUB -> begin(Station.PATROL)
            Screen.RESULTS -> begin(if (game is RushController) Station.RUSH else result.receipt.launch.station)
            else -> Unit
        }
    }

    fun startCatch() {
        if (screen == Screen.HUB) begin(Station.CATCH)
    }

    fun startMoon() {
        if (screen == Screen.HUB) begin(Station.MOON)
    }

    fun startRepair() {
        if (screen == Screen.HUB) begin(Station.REPAIR)
    }

    fun startRush() {
        if (screen == Screen.HUB) begin(Station.RUSH)
    }

    private fun begin(station: Station) {
        val complete: (RunCommit) -> Unit = { receipt ->
            pending = receipt
            save()
        }
        game = when (station) {
            Station.PATROL -> PatrolController(player, foreground, now, { settings.reduced }, audio::play, complete)
            Station.CATCH -> CatchController(player, foreground, now, { settings.reduced }, audio::play, complete)
            Station.MOON -> MoonController(player, foreground, now, { settings.reduced }, audio::play, complete)
            Station.REPAIR -> ReactorController(player, foreground, now, { settings.reduced }, audio::play, complete)
            Station.RUSH -> RushController(player, foreground, now, { settings.reduced }, audio::play, ::save)
        }
        screen = Screen.FLIGHT
    }

    fun pause() {
        if (screen != Screen.FLIGHT) return
        game.pause()
        // The last tick can finish the patrol and start saving synchronously.
        if (screen == Screen.FLIGHT) screen = Screen.PAUSE
    }

    fun resume() {
        if (screen != Screen.PAUSE) return
        screen = Screen.FLIGHT
        if (foreground) game.resume()
    }

    // Store calls run one at a time in request order, across every ViewModel sharing the store,
    // so a reopened pilot loads only after an earlier screen's writes have landed.
    private suspend fun <T> stored(call: () -> T): T = store.queue.withLock { withContext(io) { call() } }

    // A finished round is written even if the activity closes while the write is still queued.
    private suspend fun <T> finished(write: () -> T): T {
        val saved = withContext(NonCancellable) { stored(write) }
        currentCoroutineContext().ensureActive()
        return saved
    }

    private fun save() {
        screen = Screen.SAVING
        val rush = game as? RushController
        if (rush != null) {
            viewModelScope.launch {
                val total = finished { store.saveBonus(rush.receipt) }
                if (total == null) {
                    screen = Screen.FAILED
                } else {
                    current = session.copy(bonusStars = total)
                    screen = Screen.RESULTS
                    rush.saveSucceeded()
                }
            }
            return
        }
        val receipt = pending
        viewModelScope.launch {
            val saved = finished { store.complete(receipt) }
            if (saved == null) {
                screen = Screen.FAILED
                return@launch
            }
            result = saved
            current = saved.session
            screen = Screen.RESULTS
            game.saveSucceeded()
        }
    }

    override fun onCleared() {
        audio.release()
    }
}
