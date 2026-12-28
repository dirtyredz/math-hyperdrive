package com.dirtyredz.astromath.settings

import android.graphics.Paint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.dirtyredz.astromath.BuildConfig
import com.dirtyredz.astromath.cockpit.*
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.GameViewModel
import com.dirtyredz.astromath.session.Screen
import java.io.File
import kotlinx.coroutines.CancellationException

private enum class Update(val button: String?) {
    IDLE("Check for update"), CHECKING(null), CURRENT("Check again"), AVAILABLE("Install"),
    DOWNLOADING(null), READY(null), PERMISSION("Open Android settings"),
    UNAVAILABLE("Check again"), CHECK_FAILED("Retry"), DOWNLOAD_FAILED("Retry"), INSTALL_FAILED("Retry");

    fun message(version: String) = when (this) {
        IDLE -> "Check for a newer version."
        CHECKING -> "Checking for updates…"
        CURRENT -> "You’re up to date."
        AVAILABLE -> "Version $version is available"
        DOWNLOADING -> "Downloading $version…"
        READY -> "Opening installer…"
        PERMISSION -> "Allow installs from this app in\nAndroid settings, then return here."
        UNAVAILABLE -> "Updates are unavailable."
        CHECK_FAILED -> "Check failed\nCheck your connection and try again."
        DOWNLOAD_FAILED -> "Download failed\nCheck your connection and try again."
        INSTALL_FAILED -> "Couldn’t open installer\nTry again or check Android settings."
    }
}

@Composable
fun SettingsScreen(vm: GameViewModel, board: Boolean) {
    PilotSheet("Settings", "Settings for everyone on this device") { y ->
        Illustration(place(0f, y + 76, 412f, 192f), 192f) {
            panel(0f, 190f)
            label("For everyone on this device", 206f, 30f, 17f, SOFT, 316f)
            path("M48 115H364", STEEL, 1f)
        }
        val density = LocalDensity.current
        val controlScale = (maxWidth.value / 412f).coerceAtLeast(1f)
        val controls = remember(density, controlScale) {
            Density(density.density * controlScale, density.fontScale)
        }
        Column(place(42f, y + 129, 328f, 124f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceAround) {
            CompositionLocalProvider(LocalDensity provides controls) {
                CadetSwitches(vm.settings, vm::configure)
            }
        }
        val installed = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
        if (board) {
            Illustration(place(0f, y + 288, 412f, 64f).semantics { contentDescription = installed }, 64f) {
                label(installed, 206f, 32f, 18f, MINT, 330f)
            }
        } else {
            PhoneUpdates(vm, y + 288, installed)
        }
        PilotButton(y + 542, "Back to locker", action = vm::back)
    }
}

@Composable
private fun BoxWithConstraintsScope.PhoneUpdates(vm: GameViewModel, y: Float, installed: String) {
    val context = LocalContext.current.applicationContext
    val updater = remember(context) { ReleaseUpdater(context) }
    val installer = remember(context) { UpdateInstaller(context) }
    var state by remember { mutableStateOf(Update.IDLE) }
    var tag by remember { mutableStateOf("") }
    var verified by remember { mutableStateOf<File?>(null) }
    val foreground = vm.foreground

    LaunchedEffect(state) {
        val operation = state
        try {
            when (operation) {
                Update.CHECKING -> {
                    val latest = updater.check()
                    state = when {
                        latest == null -> Update.UNAVAILABLE
                        newerRelease(latest, BuildConfig.VERSION_NAME) -> {
                            tag = latest
                            Update.AVAILABLE
                        }
                        else -> Update.CURRENT
                    }
                }
                Update.DOWNLOADING -> {
                    verified = updater.download(tag)
                    state = Update.READY
                }
                else -> Unit
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            state = if (operation == Update.CHECKING) Update.CHECK_FAILED else Update.DOWNLOAD_FAILED
        }
    }

    LaunchedEffect(state, foreground) {
        if (!vm.foreground || vm.screen != Screen.SETTINGS) return@LaunchedEffect
        if (state != Update.READY && state != Update.PERMISSION) return@LaunchedEffect
        try {
            if (installer.permitted()) {
                installer.install(checkNotNull(verified))
                state = Update.AVAILABLE
            } else {
                state = Update.PERMISSION
            }
        } catch (_: Exception) {
            state = Update.INSTALL_FAILED
        }
    }

    UpdatePanel(y, installed, state, tag.removePrefix("v")) {
        if (!vm.foreground || vm.screen != Screen.SETTINGS) return@UpdatePanel
        when (state) {
            Update.IDLE, Update.CURRENT, Update.UNAVAILABLE, Update.CHECK_FAILED -> state = Update.CHECKING
            Update.AVAILABLE, Update.DOWNLOAD_FAILED, Update.INSTALL_FAILED -> state = Update.DOWNLOADING
            Update.PERMISSION -> try {
                installer.openPermissionSettings()
            } catch (_: Exception) {
                state = Update.INSTALL_FAILED
            }
            else -> Unit
        }
    }
}

@Composable
private fun BoxWithConstraintsScope.UpdatePanel(
    y: Float, installed: String, state: Update, version: String, action: () -> Unit
) {
    val message = state.message(version)
    val failed = state == Update.CHECK_FAILED || state == Update.DOWNLOAD_FAILED || state == Update.INSTALL_FAILED
    val accent = when {
        failed -> HOT
        state == Update.AVAILABLE || state == Update.CURRENT -> MINT
        state == Update.IDLE -> SOFT
        else -> ICE
    }
    Illustration(place(0f, y, 412f, 222f).semantics {
        contentDescription = "Game updates. $installed. $message"
        liveRegion = LiveRegionMode.Polite
    }, 222f) {
        panel(0f, 220f, if (failed || state == Update.AVAILABLE) accent else STEEL)
        label("Game updates", 42f, 34f, 20f, ICE, 158f, Paint.Align.LEFT)
        label(installed, 370f, 34f, 16f, MINT, 162f, Paint.Align.RIGHT)
        path("M42 61H370", STEEL, 1.5f)
        val lines = message.lines()
        label(lines.first(), 206f, if (lines.size == 1) 100f else 87f, 18f, accent, 330f)
        if (lines.size > 1) label(lines.last(), 206f, 113f, 16f, if (failed) SOFT else ICE, 330f)
    }
    val button = state.button
    if (button != null) {
        PilotButton(y + 142, button, 40f, 332f, primary = true, action = action)
    } else if (state == Update.CHECKING) {
        CircularProgressIndicator(modifier = place(188f, y + 149, 36f, 36f), color = Color(MINT))
    } else {
        LinearProgressIndicator(modifier = place(42f, y + 153, 328f, 18f),
            color = Color(MINT), trackColor = Color(INK))
    }
}
