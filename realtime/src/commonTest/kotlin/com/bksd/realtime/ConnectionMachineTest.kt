package com.bksd.realtime

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

class ConnectionMachineTest {
    private val backoff = BackoffPolicy { failures -> failures.seconds }
    private val session = FakeSession()

    private fun Machine.on(event: Event): Step = step(this, event, backoff)

    private fun idle(): Machine = Machine()

    private fun connecting(): Machine = idle().on(Event.GateChanged(true)).machine

    private fun connected(): Machine = connecting().let { it.on(Event.Opened(it.generation, session)).machine }

    private fun waiting(): Machine =
        connecting().let { it.on(Event.OpenFailed(it.generation, RealtimeFault.NoConnection)).machine }

    private fun failed(): Machine =
        connecting().let { it.on(Event.OpenFailed(it.generation, RealtimeFault.Unauthorized)).machine }

    @Test
    fun `idle - the gate opening starts attempt 1`() {
        val step = idle().on(Event.GateChanged(true))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Connecting(1))
        assertThat(step.machine.gateOpen).isTrue()
        assertThat(step.effects).containsExactly(Effect.Open(step.machine.generation))
    }

    @Test
    fun `idle - a closed gate closing again changes nothing`() {
        val step = idle().on(Event.GateChanged(false))

        assertThat(step).isEqualTo(Step(idle()))
    }

    @Test
    fun `idle - retry now does nothing`() {
        val step = idle().on(Event.RetryNow)

        assertThat(step).isEqualTo(Step(idle()))
    }

    @Test
    fun `idle - a socket that opens late is closed again`() {
        val step = idle().on(Event.Opened(generation = 0, session = session))

        assertThat(step).isEqualTo(Step(idle(), listOf(Effect.Close(session))))
    }

    @Test
    fun `idle - late failures and ends and timers are ignored`() {
        val late =
            listOf(
                Event.OpenFailed(0, RealtimeFault.NoConnection),
                Event.SessionEnded(0, RealtimeFault.NoConnection),
                Event.WaitElapsed(0),
            )

        late.forEach { assertThat(idle().on(it), name = "$it").isEqualTo(Step(idle())) }
    }

    @Test
    fun `connecting - the gate reporting open again changes nothing`() {
        val machine = connecting()

        assertThat(machine.on(Event.GateChanged(true))).isEqualTo(Step(machine))
    }

    @Test
    fun `connecting - the gate closing abandons the attempt`() {
        val machine = connecting()

        val step = machine.on(Event.GateChanged(false))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Idle)
        assertThat(step.machine.gateOpen).isFalse()
        assertThat(step.machine.generation).isEqualTo(machine.generation + 1)
        assertThat(step.effects).containsExactly(Effect.CancelPending)
    }

    @Test
    fun `connecting - retry now does nothing`() {
        val machine = connecting()

        assertThat(machine.on(Event.RetryNow)).isEqualTo(Step(machine))
    }

    @Test
    fun `connecting - the socket opening connects and watches it`() {
        val machine = connecting()

        val step = machine.on(Event.Opened(machine.generation, session))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Connected)
        assertThat(step.machine.session).isSameInstanceAs(session)
        assertThat(step.machine.attempts).isEqualTo(0)
        assertThat(step.machine.failures).isEqualTo(0)
        assertThat(step.effects).containsExactly(Effect.Watch(machine.generation, session))
    }

    @Test
    fun `connecting - a socket from an abandoned attempt is closed again`() {
        val machine = connecting()

        val step = machine.on(Event.Opened(machine.generation - 1, session))

        assertThat(step).isEqualTo(Step(machine, listOf(Effect.Close(session))))
    }

    @Test
    fun `connecting - a retried fault waits for the policy's first delay`() {
        val machine = connecting()

        val step = machine.on(Event.OpenFailed(machine.generation, RealtimeFault.Timeout))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Waiting(1.seconds, RealtimeFault.Timeout))
        assertThat(step.machine.failures).isEqualTo(1)
        assertThat(step.effects).containsExactly(Effect.StartWait(step.machine.generation, 1.seconds))
    }

    @Test
    fun `connecting - a fault that is not retried stops in failed`() {
        val machine = connecting()

        val step = machine.on(Event.OpenFailed(machine.generation, RealtimeFault.Unauthorized))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Failed(RealtimeFault.Unauthorized))
        assertThat(step.effects).isEmpty()
    }

    @Test
    fun `connecting - a failure from an abandoned attempt is ignored`() {
        val machine = connecting()

        val step = machine.on(Event.OpenFailed(machine.generation - 1, RealtimeFault.NoConnection))

        assertThat(step).isEqualTo(Step(machine))
    }

    @Test
    fun `connecting - session ends and timers are ignored`() {
        val machine = connecting()

        assertThat(machine.on(Event.SessionEnded(machine.generation, RealtimeFault.NoConnection)))
            .isEqualTo(Step(machine))
        assertThat(machine.on(Event.WaitElapsed(machine.generation))).isEqualTo(Step(machine))
    }

    @Test
    fun `connected - the gate closing closes the socket`() {
        val step = connected().on(Event.GateChanged(false))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Idle)
        assertThat(step.machine.session).isNull()
        assertThat(step.effects).containsExactly(Effect.CancelPending, Effect.Close(session))
    }

    @Test
    fun `connected - retry now and a repeated open gate do nothing`() {
        val machine = connected()

        assertThat(machine.on(Event.RetryNow)).isEqualTo(Step(machine))
        assertThat(machine.on(Event.GateChanged(true))).isEqualTo(Step(machine))
    }

    @Test
    fun `connected - a retried end releases the socket and waits`() {
        val machine = connected()
        val fault = RealtimeFault.Closed(1000, null)

        val step = machine.on(Event.SessionEnded(machine.generation, fault))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Waiting(1.seconds, fault))
        assertThat(step.machine.session).isNull()
        assertThat(step.effects)
            .containsExactly(Effect.Close(session), Effect.StartWait(step.machine.generation, 1.seconds))
    }

    @Test
    fun `connected - an end that is not retried releases the socket and fails`() {
        val machine = connected()
        val fault = RealtimeFault.Closed(1008, "policy")

        val step = machine.on(Event.SessionEnded(machine.generation, fault))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Failed(fault))
        assertThat(step.machine.session).isNull()
        assertThat(step.effects).containsExactly(Effect.Close(session))
    }

    @Test
    fun `connected - an end from an earlier socket is ignored`() {
        val machine = connected()

        val step = machine.on(Event.SessionEnded(machine.generation - 1, RealtimeFault.NoConnection))

        assertThat(step).isEqualTo(Step(machine))
    }

    @Test
    fun `connected - a second socket is closed again`() {
        val machine = connected()
        val other = FakeSession()

        val step = machine.on(Event.Opened(machine.generation, other))

        assertThat(step).isEqualTo(Step(machine, listOf(Effect.Close(other))))
    }

    @Test
    fun `connected - failures and timers are ignored`() {
        val machine = connected()

        assertThat(machine.on(Event.OpenFailed(machine.generation, RealtimeFault.NoConnection)))
            .isEqualTo(Step(machine))
        assertThat(machine.on(Event.WaitElapsed(machine.generation))).isEqualTo(Step(machine))
    }

    @Test
    fun `waiting - the wait elapsing starts the next numbered attempt`() {
        val machine = waiting()

        val step = machine.on(Event.WaitElapsed(machine.generation))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Connecting(2))
        assertThat(step.effects).containsExactly(Effect.Open(step.machine.generation))
    }

    @Test
    fun `waiting - a timer from an earlier wait is ignored`() {
        val machine = waiting()

        assertThat(machine.on(Event.WaitElapsed(machine.generation - 1))).isEqualTo(Step(machine))
    }

    @Test
    fun `waiting - retry now skips the rest of the wait and keeps the count`() {
        val machine = waiting()

        val step = machine.on(Event.RetryNow)

        assertThat(step.machine.state).isEqualTo(ConnectionState.Connecting(2))
        assertThat(step.machine.failures).isEqualTo(1)
        assertThat(step.effects).containsExactly(Effect.CancelPending, Effect.Open(step.machine.generation))
    }

    @Test
    fun `waiting - the gate closing abandons the wait`() {
        val step = waiting().on(Event.GateChanged(false))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Idle)
        assertThat(step.effects).containsExactly(Effect.CancelPending)
    }

    @Test
    fun `waiting - the gate closing and reopening starts over at attempt 1`() {
        val closed = waiting().on(Event.GateChanged(false)).machine

        val step = closed.on(Event.GateChanged(true))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Connecting(1))
        assertThat(step.machine.failures).isEqualTo(0)
    }

    @Test
    fun `waiting - the abandoned wait's timer is ignored after the gate reopened`() {
        val waiting = waiting()
        val reopened =
            waiting
                .on(Event.GateChanged(false))
                .machine
                .on(Event.GateChanged(true))
                .machine

        val step = reopened.on(Event.WaitElapsed(waiting.generation))

        assertThat(step).isEqualTo(Step(reopened))
    }

    @Test
    fun `waiting - late results from the failed attempt are ignored`() {
        val machine = waiting()

        assertThat(machine.on(Event.OpenFailed(machine.generation - 1, RealtimeFault.Timeout)))
            .isEqualTo(Step(machine))
        assertThat(machine.on(Event.SessionEnded(machine.generation, RealtimeFault.Timeout)))
            .isEqualTo(Step(machine))
        assertThat(machine.on(Event.Opened(machine.generation - 1, session)))
            .isEqualTo(Step(machine, listOf(Effect.Close(session))))
    }

    @Test
    fun `failed - retry now starts over at attempt 1`() {
        val step = failed().on(Event.RetryNow)

        assertThat(step.machine.state).isEqualTo(ConnectionState.Connecting(1))
        assertThat(step.machine.failures).isEqualTo(0)
        assertThat(step.effects).containsExactly(Effect.Open(step.machine.generation))
    }

    @Test
    fun `failed - the gate closing goes idle and reopening starts over`() {
        val closed = failed().on(Event.GateChanged(false))

        val reopened = closed.machine.on(Event.GateChanged(true))

        assertThat(closed.machine.state).isEqualTo(ConnectionState.Idle)
        assertThat(reopened.machine.state).isEqualTo(ConnectionState.Connecting(1))
    }

    @Test
    fun `failed - timers and late results and a repeated open gate are ignored`() {
        val machine = failed()

        assertThat(machine.on(Event.WaitElapsed(machine.generation))).isEqualTo(Step(machine))
        assertThat(machine.on(Event.OpenFailed(machine.generation, RealtimeFault.NoConnection)))
            .isEqualTo(Step(machine))
        assertThat(machine.on(Event.SessionEnded(machine.generation, RealtimeFault.NoConnection)))
            .isEqualTo(Step(machine))
        assertThat(machine.on(Event.GateChanged(true))).isEqualTo(Step(machine))
    }

    @Test
    fun `each failure in a row lengthens the wait and raises the attempt number`() {
        var machine = connecting()
        val seen = mutableListOf<ConnectionState>()

        repeat(3) {
            machine = machine.on(Event.OpenFailed(machine.generation, RealtimeFault.NoConnection)).machine
            seen += machine.state
            machine = machine.on(Event.WaitElapsed(machine.generation)).machine
            seen += machine.state
        }

        assertThat(seen).containsExactly(
            ConnectionState.Waiting(1.seconds, RealtimeFault.NoConnection),
            ConnectionState.Connecting(2),
            ConnectionState.Waiting(2.seconds, RealtimeFault.NoConnection),
            ConnectionState.Connecting(3),
            ConnectionState.Waiting(3.seconds, RealtimeFault.NoConnection),
            ConnectionState.Connecting(4),
        )
    }

    @Test
    fun `a drop after a healthy session waits the first delay and then numbers the attempt 1`() {
        var machine = waiting()
        machine = machine.on(Event.WaitElapsed(machine.generation)).machine
        machine = machine.on(Event.Opened(machine.generation, session)).machine

        val dropped = machine.on(Event.SessionEnded(machine.generation, RealtimeFault.NoConnection)).machine
        val retried = dropped.on(Event.WaitElapsed(dropped.generation)).machine

        assertThat(dropped.state).isEqualTo(ConnectionState.Waiting(1.seconds, RealtimeFault.NoConnection))
        assertThat(retried.state).isEqualTo(ConnectionState.Connecting(1))
    }

    @Test
    fun `a failure right after a drop waits the second delay`() {
        var machine = connected()
        machine = machine.on(Event.SessionEnded(machine.generation, RealtimeFault.NoConnection)).machine
        machine = machine.on(Event.WaitElapsed(machine.generation)).machine

        val step = machine.on(Event.OpenFailed(machine.generation, RealtimeFault.NoConnection))

        assertThat(step.machine.state).isEqualTo(ConnectionState.Waiting(2.seconds, RealtimeFault.NoConnection))
    }
}
