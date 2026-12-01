package com.bksd.foundation.logging

/**
 * Receives log entries. Sinks are the extension point for external backends;
 * an app can register a remote sink such as one backed by Sentry. Called on
 * the logging thread; exceptions a sink throws propagate to the log call.
 */
public interface LogSink {
    /** Whether an entry at [level] would be recorded. Defaults to true. */
    public fun isLoggable(level: LogLevel): Boolean = true

    public fun log(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable?,
    )
}
