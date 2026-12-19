# realtime Specification

## Purpose

Gives apps one WebSocket connection that is open only while the app wants it, reconnects by itself with jittered back-off, reports its state and its failures as typed values, and carries text and binary frames. Transport only: it knows no application protocol.

## Requirements

### Requirement: Gate-driven connection
The realtime module SHALL keep its connection open only while the app's gate is open. The gate is a stream of booleans supplied by the app; the connection is wanted while the latest value is true. When the gate closes, the socket SHALL close and the state SHALL be idle.

#### Scenario: Gate opens
- **WHEN** the gate emits true
- **THEN** the connection starts connecting and, once the server accepts, reports connected

#### Scenario: Gate closes while connected
- **WHEN** the gate emits false while the connection is connected
- **THEN** the socket closes and the state is idle

#### Scenario: Gate closes while waiting to retry
- **WHEN** the gate emits false while the connection is waiting for its next attempt
- **THEN** the wait is abandoned, no attempt is made and the state is idle

### Requirement: Gate before its first value and after completion
Until the gate has emitted a value it SHALL count as closed. A gate that completes SHALL keep its last value.

#### Scenario: Gate has not emitted
- **WHEN** a connection is created with a gate that has emitted nothing
- **THEN** the state is idle and no attempt is made

#### Scenario: Gate completes after true
- **WHEN** the gate emits true and then completes
- **THEN** the connection stays open and keeps reconnecting after failures

### Requirement: State reporting
The module SHALL report exactly one state at a time: idle, connecting with the attempt number, connected, waiting with the length of the wait and the fault that caused it, or failed with the fault that stopped it. The state SHALL be readable at any moment and observable as it changes.

#### Scenario: First attempt
- **WHEN** the gate opens for the first time
- **THEN** the state is connecting with attempt 1

#### Scenario: Waiting names its cause
- **WHEN** an attempt fails because the server cannot be reached
- **THEN** the state is waiting, carrying the length of the wait and the no-connection fault

### Requirement: Reconnect with exponential back-off
After a failure worth retrying, the module SHALL wait and try again, for as long as the gate is open. With the default policy the waits before jitter are 2 s, 4 s, 8 s, 16 s and then 30 s for every further failure. An app SHALL be able to supply its own policy.

#### Scenario: Failures in a row
- **WHEN** six attempts in a row fail with a fault worth retrying, with jitter set to zero
- **THEN** the waits are 2 s, 4 s, 8 s, 16 s, 30 s and 30 s

#### Scenario: Own policy
- **WHEN** an app supplies a policy that always answers 1 s
- **THEN** every wait is 1 s

### Requirement: Jittered waits
The default policy SHALL shorten each wait by a random share of up to the jitter fraction, 20% by default, and SHALL never lengthen it, so the longest wait is never exceeded.

#### Scenario: Wait at the cap
- **WHEN** the default policy is asked for the wait after ten failures in a row
- **THEN** the wait is between 24 s and 30 s

#### Scenario: Jitter off
- **WHEN** jitter is zero
- **THEN** every wait is exactly the un-jittered value

### Requirement: Attempt count resets after a successful open
The count of failures in a row SHALL return to zero when a connection opens, so the first wait after a long healthy session is the shortest one.

#### Scenario: Drop after a healthy session
- **WHEN** several attempts fail, then one opens, and later that connection drops
- **THEN** the next state is waiting with the first wait of the policy, and the attempt that follows is numbered 1

### Requirement: Immediate connect when the gate reopens
When the gate reopens, the module SHALL start an attempt at once, with the count of failures back at zero, whatever wait was pending when the gate closed.

#### Scenario: Reopen during a long wait
- **WHEN** the gate closes during a 30 s wait and reopens one second later
- **THEN** an attempt numbered 1 starts immediately

### Requirement: Headers requested for every attempt
The module SHALL ask the app for the request headers before each attempt and send exactly what that call returned.

#### Scenario: Token refreshed between attempts
- **WHEN** the first attempt fails and the app's headers callback returns a new token on its second call
- **THEN** the second attempt carries the new token

### Requirement: Faults decide whether to retry
Every failure SHALL be classified as one typed fault, and retrying SHALL be decided from the fault alone. Retried: no connection, timeout, a refused handshake other than 401, and a server close with any code not listed below. Not retried, ending in the failed state: a handshake refused with 401, a server close with code 1002, 1003, 1007, 1008, 1009 or 1010, and anything unclassified.

#### Scenario: Handshake refused with 401
- **WHEN** the server answers the handshake with 401
- **THEN** the state is failed with the unauthorized fault and no further attempt is made

#### Scenario: Handshake refused with 503
- **WHEN** the server answers the handshake with 503
- **THEN** the state is waiting with the rejected fault and another attempt follows

#### Scenario: Policy close code
- **WHEN** the server closes the connection with code 1008
- **THEN** the state is failed with the closed fault carrying code 1008

#### Scenario: Application close code
- **WHEN** the server closes the connection with code 4001
- **THEN** the state is waiting with the closed fault carrying code 4001 and another attempt follows

### Requirement: A server close is never left looking connected
When the server closes the connection, cleanly or not, the module SHALL leave the connected state and report the close as a fault.

#### Scenario: Clean close
- **WHEN** the server closes the connection with code 1000 while the gate is open
- **THEN** the state is waiting with the closed fault carrying code 1000 and another attempt follows

### Requirement: Same classification on Android and iOS
The same server behaviour SHALL produce the same fault on Android and on iOS, and no fault SHALL be decided from the text of an error message.

#### Scenario: Refused handshake on either platform
- **WHEN** the server answers the handshake with 403 on Android and on iOS
- **THEN** both report the rejected fault

### Requirement: Asking for an attempt now
An app SHALL be able to ask for an attempt at once. While waiting, the rest of the wait is skipped. In the failed state, a new attempt starts with the count of failures back at zero. In every other state, including while the gate is closed, the request SHALL do nothing.

#### Scenario: Skipping a wait
- **WHEN** the app asks for an attempt during a wait
- **THEN** an attempt starts immediately

#### Scenario: Leaving the failed state
- **WHEN** the app asks for an attempt in the failed state
- **THEN** an attempt numbered 1 starts

#### Scenario: Gate closed
- **WHEN** the app asks for an attempt while the gate is closed
- **THEN** nothing happens and the state stays idle

### Requirement: Sending frames
The module SHALL send a text or binary frame on request and answer with success or a typed fault, never an exception: not-connected when the state is not connected, send-failed when the socket was open but the write failed. Cancelling the caller SHALL cancel the send.

#### Scenario: Send while connected
- **WHEN** the app sends a text frame while connected
- **THEN** the server receives it and the result is success

#### Scenario: Send while not connected
- **WHEN** the app sends a frame in the idle, connecting, waiting or failed state
- **THEN** the result is the not-connected fault and nothing is sent

#### Scenario: Write fails
- **WHEN** the socket breaks while a frame is being written
- **THEN** the result is the send-failed fault

### Requirement: Receiving frames
The module SHALL deliver the text and binary frames the server sends, in arrival order, to everyone observing at the time, and SHALL keep delivering on the same stream across reconnects. The stream SHALL never complete or fail; frames are not replayed to later observers.

#### Scenario: Echo round trip
- **WHEN** the app sends a text frame to an echo server while observing incoming frames
- **THEN** it receives a text frame with the same text

#### Scenario: Across a reconnect
- **WHEN** the connection drops and reopens while the app keeps observing
- **THEN** frames from the new connection arrive on the same stream

#### Scenario: Binary frame
- **WHEN** the server sends a binary frame
- **THEN** the app receives a binary frame with the same bytes

### Requirement: Explicit incoming buffer
The number of frames that may wait for a slow observer and what happens beyond it SHALL be set when the connection is created. By default 100 frames may wait and further frames are held back rather than dropped. An app SHALL be able to choose dropping the oldest or the newest waiting frame instead.

#### Scenario: Default keeps every frame
- **WHEN** the server sends 150 frames faster than the app reads them, with the defaults
- **THEN** the app eventually receives all 150 in order

#### Scenario: Drop oldest
- **WHEN** the buffer holds 2 frames and drops the oldest, and the server sends 5 frames before the app reads any
- **THEN** the app receives the newest frames and the older ones are lost

### Requirement: Lifetime bound to the caller's scope
The connection SHALL live in a scope supplied by the app. When that scope ends, the socket SHALL close, the state SHALL be idle, and no reconnect SHALL ever follow.

#### Scenario: Scope cancelled while connected
- **WHEN** the app cancels the scope while connected
- **THEN** the socket closes and no further attempt is made, whatever the gate does

### Requirement: The caller's client
The connection SHALL run on an HTTP client supplied by the app, SHALL NOT close it, and SHALL NOT require the app to prepare it for WebSockets. A handshake SHALL be retried only by the connection's own back-off, even when the client retries requests by itself.

#### Scenario: Client with its own retries
- **WHEN** the supplied client retries failed GET requests and the handshake fails
- **THEN** exactly one handshake request is made per attempt

#### Scenario: Client outlives the connection
- **WHEN** the connection's scope ends
- **THEN** the supplied client is still usable for other requests

### Requirement: Programmer errors are not swallowed
An exception thrown by the app's gate or by its headers callback SHALL NOT be turned into a fault or ignored: it SHALL fail the scope the connection lives in.

#### Scenario: Headers callback throws
- **WHEN** the headers callback throws
- **THEN** the exception reaches the scope's exception handling and the connection stops

### Requirement: Nothing personal is logged
When given a logger, the module SHALL log state changes and the kinds of faults, and SHALL NOT log frame contents or header values.

#### Scenario: Token and message stay out of the log
- **WHEN** a connection with a logger sends a header value and exchanges frames
- **THEN** no log entry contains the header value or the text of any frame

### Requirement: Scripted fake
The testing artifact SHALL provide a fake connection that connects to nothing: a test sets its state, pushes incoming frames, reads the frames that were sent in order, can make sends fail with a chosen fault, and can count requests for an attempt. Its send SHALL answer not-connected unless the state is connected, as the real connection does.

#### Scenario: Recorded send
- **WHEN** a test sets the fake to connected and code under test sends two frames
- **THEN** the fake lists both frames in order

#### Scenario: Pushed frame
- **WHEN** a test pushes a frame into the fake while code under test observes incoming frames
- **THEN** the code under test receives that frame

#### Scenario: Send while idle
- **WHEN** code under test sends a frame while the fake is idle
- **THEN** the result is the not-connected fault and nothing is recorded
