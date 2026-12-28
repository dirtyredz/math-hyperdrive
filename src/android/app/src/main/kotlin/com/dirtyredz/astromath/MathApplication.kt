package com.dirtyredz.astromath

import android.app.Application
import com.dirtyredz.astromath.storage.GameDatabase
import com.dirtyredz.astromath.storage.PlayerStore

/** Owns the one store. It is never closed, so a write that outlives its screen can still commit. */
class MathApplication : Application() {
    val store: PlayerStore by lazy { GameDatabase(this) }
}
