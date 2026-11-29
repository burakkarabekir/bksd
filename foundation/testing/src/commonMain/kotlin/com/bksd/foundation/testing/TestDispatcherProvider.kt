package com.bksd.foundation.testing

import com.bksd.foundation.coroutines.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher

/**
 * A [DispatcherProvider] for tests: main, io and default all return
 * [dispatcher], typically a kotlinx-coroutines-test TestDispatcher.
 */
public class TestDispatcherProvider(
    public val dispatcher: CoroutineDispatcher,
) : DispatcherProvider {
    override val main: CoroutineDispatcher get() = dispatcher
    override val io: CoroutineDispatcher get() = dispatcher
    override val default: CoroutineDispatcher get() = dispatcher
}
