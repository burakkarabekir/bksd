package com.bksd.store.prefs

import okio.FileSystem
import okio.Path

internal expect val testFileSystem: FileSystem

internal expect fun testTempDirectory(): Path
