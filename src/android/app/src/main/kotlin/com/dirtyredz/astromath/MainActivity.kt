package com.dirtyredz.astromath

import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.dirtyredz.astromath.board.BoardSession
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val LAST_INPUT = "board.lastInput"

class MainActivity : ComponentActivity() {
    private var board: BoardSession? = null
    private val resumed = Channel<Unit>(Channel.CONFLATED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val session = BoardSession.open(
            intent.getBooleanExtra("${BuildConfig.APPLICATION_ID}.extra.BOARD_MODE", false),
            savedInstanceState?.getLong(LAST_INPUT, -1L),
            SystemClock::elapsedRealtime,
        )
        board = session
        if (session != null) {
            window.addFlags(FLAG_KEEP_SCREEN_ON)
            lifecycleScope.launch {
                while (!isFinishing) {
                    val remaining = session.remainingMillis()
                    if (remaining == 0L) {
                        finish()
                        break
                    }
                    // Android delays exclude deep sleep, but elapsedRealtime includes it.
                    withTimeoutOrNull(remaining) { resumed.receive() }
                }
            }
        }
        setContent {
            MathApp(if (session != null) ::finish else null) { session?.interaction() }
        }
    }

    override fun onResume() {
        super.onResume()
        if (board != null) resumed.trySend(Unit)
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        board?.interaction()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        board?.let { outState.putLong(LAST_INPUT, it.lastInput) }
    }
}
