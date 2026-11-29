package com.bksd.state

import kotlin.random.Random
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

internal actual val testFileSystem: FileSystem = FileSystem.SYSTEM

internal actual fun testTempDirectory(): Path {
    val dir = System.getProperty("java.io.tmpdir")!!.toPath() / "bksd-state-${Random.nextLong()}"
    testFileSystem.createDirectories(dir)
    return dir
}
