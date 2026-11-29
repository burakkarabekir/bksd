package com.bksd.state

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking

internal actual fun blockingTest(block: suspend CoroutineScope.() -> Unit) {
    runBlocking { block() }
}
