package com.bksd.store.secure

import com.bksd.foundation.coroutines.DispatcherProvider

/**
 * Creates the secure store named [name], backed by Keychain generic-password
 * items under service `com.bksd.<name>` with accessibility
 * AfterFirstUnlockThisDeviceOnly. Work runs on [dispatcherProvider]'s io
 * dispatcher.
 */
public fun secureStorage(
    name: String,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): SecureStorage = KeychainSecureStorage(service = secureStoreService(name), dispatcherProvider = dispatcherProvider)

internal fun secureStoreService(name: String): String = "com.bksd.$name"
