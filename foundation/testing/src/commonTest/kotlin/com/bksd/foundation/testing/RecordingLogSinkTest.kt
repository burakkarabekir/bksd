package com.bksd.foundation.testing

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import com.bksd.foundation.logging.LogLevel
import com.bksd.foundation.logging.Logger
import kotlin.test.Test

class RecordingLogSinkTest {
    @Test
    fun `records entries with every field in logging order`() {
        val sink = RecordingLogSink()
        val logger = Logger(tag = "test", sinks = listOf(sink))
        val failure = IllegalStateException("boom")

        logger.info { "first" }
        logger.error(failure) { "second" }

        assertThat(sink.entries).hasSize(2)
        with(sink.entries[0]) {
            assertThat(level).isEqualTo(LogLevel.INFO)
            assertThat(tag).isEqualTo("test")
            assertThat(message).isEqualTo("first")
            assertThat(throwable).isNull()
        }
        with(sink.entries[1]) {
            assertThat(level).isEqualTo(LogLevel.ERROR)
            assertThat(message).isEqualTo("second")
            assertThat(throwable).isSameInstanceAs(failure)
        }
    }
}
