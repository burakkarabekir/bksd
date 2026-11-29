package com.bksd.store.prefs

import kotlin.random.Random
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSTemporaryDirectory

internal actual val testFileSystem: FileSystem = FileSystem.SYSTEM

internal actual fun testTempDirectory(): Path {
    val dir = NSTemporaryDirectory().toPath() / "bksd-prefs-${Random.nextLong()}"
    testFileSystem.createDirectories(dir)
    return dir
}
