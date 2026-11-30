package com.bksd.state

import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import kotlin.random.Random

internal actual val testFileSystem: FileSystem = FileSystem.SYSTEM

internal actual fun testTempDirectory(): Path {
    val dir = System.getProperty("java.io.tmpdir")!!.toPath() / "bksd-state-${Random.nextLong()}"
    testFileSystem.createDirectories(dir)
    return dir
}
