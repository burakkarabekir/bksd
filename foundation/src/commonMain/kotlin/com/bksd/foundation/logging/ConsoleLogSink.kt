package com.bksd.foundation.logging

/**
 * The platform console sink: Logcat on Android, the unified logging system on
 * iOS. Entries below [minLevel] are dropped by this sink only.
 */
public expect fun consoleLogSink(minLevel: LogLevel = LogLevel.DEBUG): LogSink
