package com.bksd.foundation.logging

/**
 * A logger scoped to one tag. Message lambdas are evaluated at most once, and
 * only when at least one sink reports the level loggable. Calls run on the
 * caller's thread; exceptions from sinks or message lambdas propagate.
 */
public interface Logger {
    public fun debug(message: () -> String)

    public fun info(message: () -> String)

    public fun warn(
        throwable: Throwable? = null,
        message: () -> String,
    )

    public fun error(
        throwable: Throwable? = null,
        message: () -> String,
    )
}

/** Creates a [Logger] for [tag] that fans entries out to [sinks] in order. */
public fun Logger(
    tag: String,
    sinks: List<LogSink>,
): Logger = SinkLogger(tag, sinks.toList())

private class SinkLogger(
    private val tag: String,
    private val sinks: List<LogSink>,
) : Logger {
    override fun debug(message: () -> String) = log(LogLevel.DEBUG, null, message)

    override fun info(message: () -> String) = log(LogLevel.INFO, null, message)

    override fun warn(
        throwable: Throwable?,
        message: () -> String,
    ) = log(LogLevel.WARN, throwable, message)

    override fun error(
        throwable: Throwable?,
        message: () -> String,
    ) = log(LogLevel.ERROR, throwable, message)

    private fun log(
        level: LogLevel,
        throwable: Throwable?,
        message: () -> String,
    ) {
        val loggable = sinks.filter { it.isLoggable(level) }
        if (loggable.isEmpty()) return
        val text = message()
        loggable.forEach { it.log(level, tag, text, throwable) }
    }
}
