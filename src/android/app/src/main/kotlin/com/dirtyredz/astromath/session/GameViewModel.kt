package com.dirtyredz.astromath.session

import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dirtyredz.astromath.audio.*
import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.game.RunEngine
import com.dirtyredz.astromath.math.ProblemGenerator
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.storage.PlayerStore
import com.dirtyredz.astromath.shop.*
import kotlinx.coroutines.*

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
    private lateinit var patrol: PatrolLaunch
    lateinit var pending: RunCommit
        private set
    lateinit var result: CommittedRun
        private set
    var loadingPlayer by mutableStateOf<Player?>(null)
        private set
    var phase by mutableStateOf(Phase.AIM)
        private set
    var frame by mutableLongStateOf(0)
        private set
    lateinit var flight: CockpitEngine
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
            val loaded = withContext(io) { operation() }
            if (loaded == null) {
                screen = Screen.LOAD_FAILED
            } else {
                current = loaded
                if (destination == Screen.FLIGHT) beginPatrol() else screen = destination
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
        // Time up to this edge is spent.
        if (!active) update()
        foreground = active
        audio.enabled = active && !settings.muted
        if (screen == Screen.FLIGHT) {
            if (active) flight.resume(now()) else flight.pause()
        }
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
            val saved = withContext(io) { store.updateShop(id, item, action) }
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
            Screen.FLIGHT -> pause()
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
        if (screen != Screen.HUB && screen != Screen.RESULTS) return
        beginPatrol()
    }

    private fun beginPatrol() {
        patrol = PatrolLaunch(player)
        val questions = ProblemGenerator().rankedPatrol(patrol.player.savedPatrols)
        flight = CockpitEngine(RunEngine(questions), patrol.player.rank.level, settings.reduced)
        phase = flight.phase
        enterFlight()
        audio.play(Cue.START)
    }

    fun pause() {
        update()
        if (screen != Screen.FLIGHT) return
        flight.pause()
        screen = Screen.PAUSE
    }

    fun resume() {
        if (screen != Screen.PAUSE) return
        enterFlight()
    }

    private fun enterFlight() {
        screen = Screen.FLIGHT
        if (foreground) flight.resume(now())
    }

    internal fun missDrawn() = flight.missDrawn(now())
    internal fun viewPresented(token: Int, agoMs: Long) {
        val shownAt = now() - agoMs
        update { viewPresented(token, shownAt) }
    }

    fun update(action: CockpitEngine.() -> Unit = {}) {
        if (!foreground || screen != Screen.FLIGHT) return
        flight.tick(now(), settings.reduced)
        flight.action()
        frame++
        if (phase == flight.phase) return
        phase = flight.phase
        when (phase) {
            Phase.HIT, Phase.CORRECTED -> audio.play(Cue.BOLT)
            Phase.MISS -> audio.play(Cue.MISS)
            Phase.RETRY, Phase.REVEAL, Phase.GAME_OVER -> audio.play(Cue.KNOCK)
            Phase.DONE -> {
                pending = RunCommit(patrol, flight.run.score)
                save()
            }
            Phase.ARRIVAL, Phase.AIM, Phase.JUMP -> Unit
        }
    }

    private fun save() {
        screen = Screen.SAVING
        val receipt = pending
        viewModelScope.launch {
            val saved = withContext(io) { store.complete(receipt) }
            if (saved == null) {
                screen = Screen.FAILED
                return@launch
            }
            result = saved
            current = saved.session
            screen = Screen.RESULTS
            audio.play(Cue.COMPLETE)
        }
    }

    override fun onCleared() {
        audio.release()
        store.close()
    }
}
