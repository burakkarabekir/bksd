@file:OptIn(ExperimentalAtomicApi::class)

package com.bksd.state

import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi

internal object ApplyNotifications {
    private val started = AtomicBoolean(false)

    fun ensureStarted(dispatcher: CoroutineDispatcher) {
        if (!started.compareAndSet(expectedValue = false, newValue = true)) return
        val pending = Channel<Unit>(Channel.CONFLATED)
        CoroutineScope(dispatcher + SupervisorJob()).launch {
            for (signal in pending) Snapshot.sendApplyNotifications()
        }
        Snapshot.registerGlobalWriteObserver { pending.trySend(Unit) }
    }
}
