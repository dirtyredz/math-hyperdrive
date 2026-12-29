package com.dirtyredz.astromath

import com.dirtyredz.astromath.drawing.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dirtyredz.astromath.board.BoardChrome
import com.dirtyredz.astromath.bonus.*
import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.freight.*
import com.dirtyredz.astromath.hub.ShipHub
import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.moon.*
import com.dirtyredz.astromath.reactor.*
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.results.Results
import com.dirtyredz.astromath.session.*
import com.dirtyredz.astromath.shop.*
import com.dirtyredz.astromath.settings.SettingsScreen

@Composable
fun MathApp(exitBoard: (() -> Unit)?, onTextInput: () -> Unit) {
    val app = LocalContext.current.applicationContext as MathApplication
    val vm = viewModel<GameViewModel> { GameViewModel(app.store) }
    LifecycleResumeEffect(vm) {
        vm.visibility(true)
        onPauseOrDispose { vm.visibility(false) }
    }
    BackHandler(exitBoard != null || vm.screen != Screen.HUB, onBack = exitBoard ?: vm::back)
    val root = Modifier.fillMaxSize().background(Color(INK)).safeDrawingPadding()
    if (exitBoard == null) {
        Routes(root, vm, false, onTextInput)
    } else {
        BoardChrome(root, exitBoard) {
            Routes(Modifier.fillMaxSize(), vm, true, onTextInput)
        }
    }
}

@Composable
private fun Routes(modifier: Modifier, vm: GameViewModel, board: Boolean, onTextInput: () -> Unit) {
    BoxWithConstraints(modifier,
        contentAlignment = Alignment.Center) {
        val editing = vm.screen == Screen.ADD || vm.screen == Screen.EDIT
        val width = minOf(maxWidth, maxHeight * if (editing) 1f else .5625f)
        val height = minOf(maxHeight, width * 2.25f)
        Box(Modifier.size(width, height)) {
            when (vm.screen) {
                Screen.HUB -> ShipHub(vm)
                Screen.SHOP -> ShopScreen(vm.session.shop, vm.shopFlow, vm::preview, vm::reviewPurchase,
                    vm::updateShop, vm::hub, vm::back)
                Screen.LOCKER -> Locker(vm)
                Screen.SETTINGS -> SettingsScreen(vm, board)
                Screen.FLIGHT -> when (val game = vm.game) {
                    is PatrolController -> CockpitScreen(game, vm.foreground, vm.session.shop.equipped, vm::pause)
                    is FreightController -> FreightScreen(game, vm, board)
                    is MoonController -> MoonScreen(game, vm)
                    is RushController -> RushScreen(game, vm)
                    is ReactorController -> ReactorScreen(game, vm)
                    else -> error("Unknown game")
                }
                Screen.RESULTS -> if (vm.game is RushController) RushResults(vm) else Results(vm)
                Screen.PILOTS, Screen.BESTS -> PlayerPicker(vm, vm.screen == Screen.BESTS)
                Screen.ADD, Screen.EDIT -> PlayerEditor(vm, board, onTextInput)
                Screen.CUSTOMIZE -> Customize(vm)
                Screen.PAUSE -> {
                    when (val game = vm.game) {
                        is FreightController -> {
                            FreightScreen(game, vm, board, paused = true)
                            StationPause(Station.FREIGHT.title, vm)
                        }
                        is MoonController -> {
                            MoonScreen(game, vm, paused = true)
                            StationPause("Moon Hop", vm)
                        }
                        is RushController -> {
                            RushScreen(game, vm, paused = true)
                            StationPause("Comet Rush · ${game.engine.matches} of 8", vm)
                        }
                        is ReactorController -> {
                            ReactorScreen(game, vm, paused = true)
                            StationPause("Reactor Repair", vm)
                        }
                        else -> Pause(vm)
                    }
                }
                else -> Pending(vm)
            }
        }
    }
}

@Composable
fun BoxWithConstraintsScope.Control(x: Int, y: Int, w: Int, h: Int, name: String,
                                   action: () -> Unit) {
    val width = maxWidth * (w / 412f)
    val height = maxHeight * (h / 915f)
    val touch = maxOf(48.dp, height)
    Box(Modifier.offset(maxWidth * (x / 412f), maxHeight * (y / 915f) - (touch - height) / 2)
        .size(maxOf(width, 48.dp), touch)
        .semantics { contentDescription = name }
        .clickable(role = Role.Button, onClick = action))
}

@Composable
private fun Pause(vm: GameViewModel) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Illustration(Modifier.fillMaxSize()) {
            sky()
            box(20f, 200f, 372f, 530f, 24f, GLASS, STEEL, 3f, INK)
            label("Flight paused", 206f, 272f, 33f, GOLD)
            button(530f, "Resume", true)
            button(625f, "Leave patrol")
        }
        Column(Modifier.align(Alignment.TopCenter).offset(y = maxHeight * (302f / 915f))
            .size(maxWidth * (320f / 412f), maxHeight * (208f / 915f))
            .verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.SpaceEvenly) {
            CadetSwitches(vm.settings, vm::configure)
        }
        Control(46, 530, 320, 58, "Resume", vm::resume)
        Control(46, 625, 320, 58, "Leave patrol", vm::hub)
    }
}

@Composable
private fun Pending(vm: GameViewModel) {
    val saving = vm.screen == Screen.SAVING || vm.screen == Screen.FAILED
    val failed = vm.screen == Screen.LOAD_FAILED || vm.screen == Screen.FAILED
    val rush = saving && vm.game is RushController
    val pilot = if (rush) vm.player else if (saving) vm.pending.launch.player else vm.loadingPlayer
    val title = when (vm.screen) {
        Screen.SAVING -> if (rush) "Saving flight…" else "Saving score…"
        Screen.FAILED -> "Couldn’t save"
        Screen.LOAD_FAILED -> "Couldn’t load pilot"
        else -> "Loading pilot"
    }
    val detail = if (rush) "Comet Rush · Flight complete" else if (saving) "${vm.pending.launch.station.title}  ·  ${vm.pending.score} points"
        else if (failed) "Try loading your pilot again." else "Getting your ship ready…"
    PilotSheet(title, "$title. ${pilot?.identity.orEmpty()}. $detail") { y ->
        Illustration(place(0f, y, 412f, 620f), 620f) {
            panel(124f, 302f, if (failed) HOT else MINT)
            if (pilot != null) {
                badge(pilot.picture, 206f, 216f, 1.85f)
                label(pilot.identity, 206f, 320f, 25f, max = 334f)
            } else {
                group(206f, 240f, 1.8f) { sidekick(Sidekick.TEMPO) }
            }
            label(detail, 206f, 371f, 19f, if (saving) GOLD else MINT, 338f)
            if (failed && saving) {
                box(42f, 451f, 328f, 44f, 18f, INK)
                label(if (rush) "Try saving this flight again." else "Try saving this score again.", 206f, 473f, 18f)
            } else if (!failed && pilot != null) {
                dot(206f, 529f, 77f, INK)
                dot(206f, 529f, 77f, STEEL, 2f)
                group(206f, 529f, 1.6f) { sidekick(Sidekick.TEMPO) }
            }
        }
        if (failed) PilotButton(y + 524, if (saving) "Retry save" else "Retry", primary = true, action = vm::retry)
    }
}
