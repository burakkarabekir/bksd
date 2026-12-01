package com.bksd.foundation.logging

import android.util.Log

public actual fun consoleLogSink(minLevel: LogLevel): LogSink = LogcatSink(minLevel)

internal fun logcatPriority(level: LogLevel): Int =
    when (level) {
        LogLevel.DEBUG -> Log.DEBUG
        LogLevel.INFO -> Log.INFO
        LogLevel.WARN -> Log.WARN
        LogLevel.ERROR -> Log.ERROR
    }

private class LogcatSink(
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
                "$message\n${Log.getStackTraceString(throwable)}"
            }
        Log.println(logcatPriority(level), tag, text)
    }
}
