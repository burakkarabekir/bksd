package com.bksd.foundation.logging

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test

class ConsoleLogSinkTest {

    @Test
    fun `sink writes every level without crashing`() {
        val sink = consoleLogSink()
        sink.log(LogLevel.DEBUG, "test", "debug entry", null)
        sink.log(LogLevel.INFO, "test", "info entry", null)
        sink.log(LogLevel.WARN, "test", "warn entry", null)
        sink.log(LogLevel.ERROR, "test", "error entry", IllegalStateException("boom"))
    }

    @Test
    fun `entries below the minimum level are not loggable`() {
        val sink = consoleLogSink(minLevel = LogLevel.WARN)
        assertThat(sink.isLoggable(LogLevel.INFO)).isFalse()
        assertThat(sink.isLoggable(LogLevel.WARN)).isTrue()
    }
}
