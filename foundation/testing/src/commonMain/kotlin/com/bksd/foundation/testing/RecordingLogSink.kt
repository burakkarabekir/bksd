package com.bksd.foundation.testing

import com.bksd.foundation.logging.LogLevel
import com.bksd.foundation.logging.LogSink

/**
 * A [LogSink] that records every entry for assertions, in logging order.
 * Not thread-safe; intended for single-threaded test bodies.
 */
public class RecordingLogSink : LogSink {
    public class Entry(
        public val level: LogLevel,
        public val tag: String,
        public val message: String,
        public val throwable: Throwable?,
    )

    private val recorded = mutableListOf<Entry>()

    public val entries: List<Entry> get() = recorded

    override fun log(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        recorded += Entry(level, tag, message, throwable)
    }
}
