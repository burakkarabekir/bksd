package com.bksd.foundation.coroutines

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * The dispatchers bksd modules dispatch on. Modules take this as a constructor
 * parameter and never refer to [kotlinx.coroutines.Dispatchers] directly, so
 * tests can substitute every dispatcher.
 */
public interface DispatcherProvider {
    public val main: CoroutineDispatcher
    public val io: CoroutineDispatcher
    public val default: CoroutineDispatcher
}

/**
 * The platform default provider: [Dispatchers.Main], [Dispatchers.IO] and
 * [Dispatchers.Default].
 */
public fun DispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider

private object DefaultDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher get() = Dispatchers.Main
    override val io: CoroutineDispatcher get() = Dispatchers.IO
    override val default: CoroutineDispatcher get() = Dispatchers.Default
}
