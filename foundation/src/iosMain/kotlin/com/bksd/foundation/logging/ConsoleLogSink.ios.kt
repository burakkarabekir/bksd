@file:OptIn(ExperimentalForeignApi::class)

package com.bksd.foundation.logging

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ptr
import platform.darwin.OS_LOG_TYPE_DEBUG
import platform.darwin.OS_LOG_TYPE_DEFAULT
import platform.darwin.OS_LOG_TYPE_ERROR
import platform.darwin.OS_LOG_TYPE_INFO
import platform.darwin.__dso_handle
import platform.darwin._os_log_internal
import platform.darwin.os_log_create
import platform.darwin.os_log_type_t

public actual fun consoleLogSink(minLevel: LogLevel): LogSink = OsLogSink(minLevel)

internal fun osLogType(level: LogLevel): os_log_type_t =
    when (level) {
        LogLevel.DEBUG -> OS_LOG_TYPE_DEBUG
        LogLevel.INFO -> OS_LOG_TYPE_INFO
        LogLevel.WARN -> OS_LOG_TYPE_DEFAULT
        LogLevel.ERROR -> OS_LOG_TYPE_ERROR
    }

private const val SUBSYSTEM = "com.bksd"

private class OsLogSink(
    private val minLevel: LogLevel,
) : LogSink {
    override fun isLoggable(level: LogLevel): Boolean = level >= minLevel

    override fun log(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        if (level < minLevel) return
        val text =
            if (throwable == null) {
                message
            } else {
                "$message\n${throwable.stackTraceToString()}"
            }
        val log = os_log_create(SUBSYSTEM, tag)
        _os_log_internal(__dso_handle.ptr, log, osLogType(level), "%{public}s", text)
    }
}
