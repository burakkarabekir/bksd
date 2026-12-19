package com.bksd.realtime

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class RealtimeConnectionGateTest {
    private class Failures {
        val seen = mutableListOf<Throwable>()
        val scope = CoroutineScope(Job() + CoroutineExceptionHandler { _, throwable -> seen += throwable })
    }

    @Test
    fun `a gate that has emitted nothing counts as closed`() =
        runTest {
            val transport = ScriptedTransport()
            val connection = testConnection(transport, MutableSharedFlow())

            advance(60.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(transport.calls).hasSize(0)
        }

    @Test
    fun `a gate that completes after true keeps the connection open and reconnecting`() =
        runTest {
            val transport = ScriptedTransport().apply { thenFail(RealtimeFault.NoConnection) }
            transport.thenOpen()
            val connection = testConnection(transport, flowOf(true))
            runCurrent()

            advance(2.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Connected)
            assertThat(transport.calls).hasSize(2)
        }

    @Test
    fun `a gate that completes after false stays idle`() =
        runTest {
            val transport = ScriptedTransport()
            val connection = testConnection(transport, flowOf(true, false))

            advance(60.seconds)

            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
        }

    @Test
    fun `an exception from the gate fails the scope and stops the connection`() =
        runTest {
            val failures = Failures()
            val boom = IllegalStateException("gate broke")
            val transport = ScriptedTransport()
            val session = transport.thenOpen()
            val gate =
                flow {
                    emit(true)
                    delay(1.seconds)
                    throw boom
                }
            val connection = testConnection(transport, gate, scope = failures.scope)
            runCurrent()
            assertThat(connection.state.value).isEqualTo(ConnectionState.Connected)

            advance(60.seconds)

            assertThat(failures.seen.single()).isSameInstanceAs(boom)
            assertThat(failures.scope.isActive).isFalse()
            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(session.closed).isTrue()
            assertThat(transport.calls).hasSize(1)
        }

    @Test
    fun `an exception from the headers callback fails the scope and stops the connection`() =
        runTest {
            val failures = Failures()
            val boom = IllegalStateException("no token")
            val transport = ScriptedTransport()
            val connection = testConnection(transport, flowOf(true), scope = failures.scope, headers = { throw boom })

            advance(60.seconds)

            assertThat(failures.seen.single()).isSameInstanceAs(boom)
            assertThat(failures.scope.isActive).isFalse()
            assertThat(connection.state.value).isEqualTo(ConnectionState.Idle)
            assertThat(transport.calls).hasSize(0)
        }
}
