package com.bksd.store.db

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
private val databaseDirectory: String by lazy {
    val directory =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
    requireNotNull(directory?.path) { "Application Support directory is unavailable" }
}

/** The absolute path for the database file [name] in the app's Application Support directory (created if missing). */
public fun databasePath(name: String): String = "$databaseDirectory/$name"
