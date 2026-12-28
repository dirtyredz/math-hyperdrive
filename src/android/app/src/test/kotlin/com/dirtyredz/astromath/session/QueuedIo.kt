package com.dirtyredz.astromath.session

internal fun queuedIo(queue: ArrayDeque<Runnable>) = object : kotlinx.coroutines.CoroutineDispatcher() {
    override fun dispatch(context: kotlin.coroutines.CoroutineContext, block: Runnable) {
        queue.addLast(block)
    }
}
