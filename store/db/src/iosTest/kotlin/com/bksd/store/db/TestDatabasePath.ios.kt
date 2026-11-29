package com.bksd.store.db

import platform.Foundation.NSTemporaryDirectory
import kotlin.random.Random

internal actual fun testDatabasePath(): String = "${NSTemporaryDirectory()}bksd-db-${Random.nextLong()}.db"
