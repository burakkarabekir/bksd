package com.bksd.foundation.logging

import android.util.Log
import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class LogcatPriorityTest {
    @Test
    fun `levels map to the matching logcat priorities`() {
        assertThat(logcatPriority(LogLevel.DEBUG)).isEqualTo(Log.DEBUG)
        assertThat(logcatPriority(LogLevel.INFO)).isEqualTo(Log.INFO)
        assertThat(logcatPriority(LogLevel.WARN)).isEqualTo(Log.WARN)
        assertThat(logcatPriority(LogLevel.ERROR)).isEqualTo(Log.ERROR)
    }
}
