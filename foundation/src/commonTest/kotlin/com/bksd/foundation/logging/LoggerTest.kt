package com.bksd.foundation.logging

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import kotlin.test.Test

private class TestSink(
    private val minLevel: LogLevel = LogLevel.DEBUG,
) : LogSink {
    data class Entry(
        val level: LogLevel,
        val tag: String,
        val message: String,
        val throwable: Throwable?,
    )

    val entries = mutableListOf<Entry>()

    override fun isLoggable(level: LogLevel): Boolean = level >= minLevel

    override fun log(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        entries += Entry(level, tag, message, throwable)
    }
}

class LoggerTest {
    @Test
    fun `entry reaches the sink with tag level and message`() {
        val sink = TestSink()
        val logger = Logger(tag = "sync", sinks = listOf(sink))

        logger.info { "started" }

        assertThat(sink.entries).hasSize(1)
        val entry = sink.entries.single()
        assertThat(entry.level).isEqualTo(LogLevel.INFO)
        assertThat(entry.tag).isEqualTo("sync")
        assertThat(entry.message).isEqualTo("started")
        assertThat(entry.throwable).isNull()
    }

    @Test
    fun `message lambda is not evaluated when no sink is loggable`() {
        val sink = TestSink(minLevel = LogLevel.ERROR)
        val logger = Logger(tag = "sync", sinks = listOf(sink))
        var evaluated = false

        logger.debug {
            evaluated = true
            "expensive"
        }

        assertThat(evaluated).isFalse()
        assertThat(sink.entries).isEmpty()
    }

    @Test
    fun `message lambda is evaluated once for several sinks`() {
        val first = TestSink()
        val second = TestSink()
        val logger = Logger(tag = "sync", sinks = listOf(first, second))
        var evaluations = 0

        logger.info {
            evaluations++
            "once"
        }

        assertThat(evaluations).isEqualTo(1)
    }

    @Test
    fun `sinks receive the entry in registration order`() {
        val order = mutableListOf<String>()
        val first =
            object : LogSink {
                override fun log(
                    level: LogLevel,
                    tag: String,
                    message: String,
                    throwable: Throwable?,
                ) {
                    order += "first"
                }
            }
        val second =
            object : LogSink {
                override fun log(
                    level: LogLevel,
                    tag: String,
                    message: String,
                    throwable: Throwable?,
                ) {
                    order += "second"
                }
            }

        Logger(tag = "sync", sinks = listOf(first, second)).warn { "w" }

        assertThat(order).isEqualTo(listOf("first", "second"))
    }

    @Test
    fun `throwable is passed through to every sink`() {
        val first = TestSink()
        val second = TestSink()
        val failure = IllegalStateException("boom")

        Logger(tag = "sync", sinks = listOf(first, second)).error(failure) { "failed" }

        assertThat(first.entries.single().throwable).isSameInstanceAs(failure)
        assertThat(second.entries.single().throwable).isSameInstanceAs(failure)
    }

    @Test
    fun `a filtering sink drops the entry while others still receive it`() {
        val filtering = TestSink(minLevel = LogLevel.WARN)
        val open = TestSink()
        val logger = Logger(tag = "sync", sinks = listOf(filtering, open))

        logger.info { "info" }

        assertThat(filtering.entries).isEmpty()
        assertThat(open.entries).hasSize(1)
    }
}
