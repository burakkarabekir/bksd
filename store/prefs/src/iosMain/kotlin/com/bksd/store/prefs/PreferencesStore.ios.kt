@file:OptIn(ExperimentalForeignApi::class)

package com.bksd.store.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.bksd.foundation.coroutines.DispatcherProvider
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/**
 * Creates or returns the preferences store named [name] at the iOS default
 * location `Library/Application Support/datastore/<name>.preferences_pb`,
 * creating the directory when missing. See the common [preferencesStore] for
 * caching, dispatching and corruption behavior.
 */
public fun preferencesStore(
    name: String,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<Preferences> = preferencesStore(defaultDataStoreDirectory() / "$name.preferences_pb", dispatcherProvider)

/** The default bksd store directory: `Library/Application Support/datastore`, created when missing. */
public fun defaultDataStoreDirectory(): Path {
    val fileManager = NSFileManager.defaultManager
    val supportUrl =
        requireNotNull(
            fileManager.URLForDirectory(
                directory = NSApplicationSupportDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = true,
                error = null,
            ),
        ) { "Application Support directory is unavailable" }
    val directory = requireNotNull(supportUrl.path) { "Application Support URL has no path" }.toPath() / "datastore"
    fileManager.createDirectoryAtPath(
        directory.toString(),
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    return directory
}
