package com.bksd.store.db

import java.io.File
import kotlin.random.Random

internal actual fun testDatabasePath(): String =
    File(System.getProperty("java.io.tmpdir"), "bksd-db-${Random.nextLong()}.db").absolutePath
