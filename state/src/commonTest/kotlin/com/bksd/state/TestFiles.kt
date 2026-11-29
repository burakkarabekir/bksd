package com.bksd.state

import okio.FileSystem
import okio.Path

internal expect val testFileSystem: FileSystem

internal expect fun testTempDirectory(): Path
