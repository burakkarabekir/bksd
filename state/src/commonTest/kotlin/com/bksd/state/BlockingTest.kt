package com.bksd.state

import kotlinx.coroutines.CoroutineScope

internal expect fun blockingTest(block: suspend CoroutineScope.() -> Unit)
