@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package com.bksd.store.secure

import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome
import com.bksd.foundation.coroutines.DispatcherProvider
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlinx.coroutines.withContext
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFMutableDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSString
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecInteractionNotAllowed
import platform.Security.errSecItemNotFound
import platform.Security.errSecNotAvailable
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecUseDataProtectionKeychain
import platform.Security.kSecValueData
import platform.posix.memcpy

internal class KeychainSecureStorage(
    private val service: String,
    private val dispatcherProvider: DispatcherProvider,
) : SecureStorage {
    override suspend fun get(key: String): Outcome<String?, SecureStoreFault> =
        withContext(dispatcherProvider.io) {
            memScoped {
                val query = baseQuery(key)
                CFDictionaryAddValue(query, kSecReturnData, kCFBooleanTrue)
                CFDictionaryAddValue(query, kSecMatchLimit, kSecMatchLimitOne)
                val result = alloc<CFTypeRefVar>()
                val status = SecItemCopyMatching(query, result.ptr)
                CFRelease(query)
                when (status) {
                    errSecSuccess -> {
                        val data = CFBridgingRelease(result.value) as? NSData
                        val text = data?.toByteArray()?.decodeToString()
                        if (text == null) corruptedEntry(key) else Outcome.Success(text)
                    }

                    errSecItemNotFound -> {
                        Outcome.Success(null)
                    }

                    errSecInteractionNotAllowed, errSecNotAvailable -> {
                        Outcome.Failure(SecureStoreFault.Unavailable)
                    }

                    else -> {
                        Outcome.Failure(SecureStoreFault.Unknown(code = status))
                    }
                }
            }
        }

    override suspend fun put(
        key: String,
        value: String,
    ): EmptyOutcome<SecureStoreFault> =
        withContext(dispatcherProvider.io) {
            deleteItem(key)
            val query = baseQuery(key)
            val data = CFBridgingRetain(value.toNSData())
            CFDictionaryAddValue(query, kSecValueData, data)
            CFDictionaryAddValue(query, kSecAttrAccessible, kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly)
            val status = SecItemAdd(query, null)
            CFRelease(query)
            CFRelease(data)
            when (status) {
                errSecSuccess -> Outcome.Success(Unit)
                errSecInteractionNotAllowed, errSecNotAvailable -> Outcome.Failure(SecureStoreFault.Unavailable)
                else -> Outcome.Failure(SecureStoreFault.Unknown(code = status))
            }
        }

    override suspend fun remove(key: String): EmptyOutcome<SecureStoreFault> =
        withContext(dispatcherProvider.io) {
            when (val status = deleteItem(key)) {
                errSecSuccess, errSecItemNotFound -> Outcome.Success(Unit)
                errSecInteractionNotAllowed, errSecNotAvailable -> Outcome.Failure(SecureStoreFault.Unavailable)
                else -> Outcome.Failure(SecureStoreFault.Unknown(code = status))
            }
        }

    private fun corruptedEntry(key: String): Outcome<String?, SecureStoreFault> {
        deleteItem(key)
        return Outcome.Failure(SecureStoreFault.Corrupted)
    }

    private fun deleteItem(key: String): Int {
        val query = baseQuery(key)
        val status = SecItemDelete(query)
        CFRelease(query)
        return status
    }

    private fun baseQuery(key: String): CFMutableDictionaryRef? {
        val dict =
            CFDictionaryCreateMutable(
                null,
                0,
                kCFTypeDictionaryKeyCallBacks.ptr,
                kCFTypeDictionaryValueCallBacks.ptr,
            )
        CFDictionaryAddValue(dict, kSecClass, kSecClassGenericPassword)
        CFDictionaryAddValue(dict, kSecUseDataProtectionKeychain, kCFBooleanTrue)
        dict.addString(kSecAttrService, service)
        dict.addString(kSecAttrAccount, key)
        return dict
    }

    private fun CFMutableDictionaryRef?.addString(
        attribute: CFStringRef?,
        value: String,
    ) {
        @Suppress("CAST_NEVER_SUCCEEDS")
        val ref = CFBridgingRetain(value as NSString)
        CFDictionaryAddValue(this, attribute, ref)
        CFRelease(ref)
    }
}

private fun String.toNSData(): NSData {
    val bytes = encodeToByteArray()
    if (bytes.isEmpty()) return NSData.create(bytes = null, length = 0u)
    return bytes.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
    }
}

private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    if (size == 0) return ByteArray(0)
    val result = ByteArray(size)
    result.usePinned { pinned ->
        memcpy(pinned.addressOf(0), bytes, length)
    }
    return result
}
