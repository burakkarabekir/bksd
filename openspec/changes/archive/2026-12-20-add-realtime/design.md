# Design

## Public API

Approved by Burak on 2026-12-19 (decisions D10, amended by D13). New in `:realtime` (`com.bksd.realtime`), all in `commonMain`:

```kotlin
/**
 * Where a [RealtimeConnection] is in its life. Exactly one state holds at a time and only the
 * connection changes it.
 */
public sealed interface ConnectionState {
    /** Not connected and not trying: the gate is closed, or the connection's scope has ended. */
    public data object Idle : ConnectionState

    /**
     * Opening the socket. [attempt] is 1 for the first try after the gate opened, after
     * [RealtimeConnection.retryNow] or after a connection that had opened; each failure in a
     * row adds one.
     */
    public data class Connecting(
        public val attempt: Int,
    ) : ConnectionState

    /** The socket is open: frames arrive and [RealtimeConnection.send] can succeed. */
    public data object Connected : ConnectionState

    /**
     * The last attempt or connection ended with [cause], a fault worth retrying. The next
     * attempt starts [retryIn] after this state was entered; the value does not count down.
     */
    public data class Waiting(
        public val retryIn: Duration,
        public val cause: RealtimeFault,
    ) : ConnectionState

    /**
     * Stopped on [fault], which retrying cannot fix. The connection stays here until
     * [RealtimeConnection.retryNow] is called or the gate closes and reopens.
     */
    public data class Failed(
        public val fault: RealtimeFault,
    ) : ConnectionState
}

/**
 * Why a connection is not open, or why a frame was not sent. Whether a fault is retried is
 * decided from the fault alone, the same way on Android and iOS.
 */
public sealed interface RealtimeFault : Fault {
    /** [RealtimeConnection.send] was called while the state was not [ConnectionState.Connected]. */
    public data object NotConnected : RealtimeFault

    /** The socket was open but the frame could not be written. */
    public data object SendFailed : RealtimeFault

    /** The server refused the handshake with 401. Not retried. */
    public data object Unauthorized : RealtimeFault

    /**
     * The server refused the handshake with any other status, which the platforms do not
     * report. Retried.
     */
    public data object Rejected : RealtimeFault

    /** The server could not be reached, or the connection dropped without a close frame. Retried. */
    public data object NoConnection : RealtimeFault

    /** The server did not answer in time. Retried. */
    public data object Timeout : RealtimeFault

    /**
     * The server ended the connection with close [code] and [reason]. Not retried for 1002, 1003,
     * 1007, 1008, 1009 and 1010, which say the client is at fault; retried for every other code,
     * including the application's own 4000 to 4999.
     */
    public data class Closed(
        public val code: Short,
        public val reason: String?,
    ) : RealtimeFault

    /** Anything unmapped, with the underlying [message] when there is one. Not retried. */
    public data class Unknown(
        public val message: String?,
    ) : RealtimeFault
}

/** One WebSocket message, as sent or received. */
public sealed interface RealtimeFrame {
    /** A text message. */
    public data class Text(
        public val text: String,
    ) : RealtimeFrame

    /** A binary message. */
    public data class Binary(
        public val bytes: ByteString,
    ) : RealtimeFrame
}

/** How long to wait before a reconnect attempt. */
public fun interface BackoffPolicy {
    /**
     * The wait before the attempt that follows [attempt] failures in a row; [attempt] starts
     * at 1. Called once per wait, on the connection's own coroutine; must not block.
     */
    public fun delayFor(attempt: Int): Duration
}

/**
 * A [BackoffPolicy] that waits [initial] after the first failure and multiplies by [factor] for
 * each further one, never more than [max]. [jitter], from 0.0 to 1.0, shortens each wait by a
 * random share of up to that fraction, so clients that failed together do not retry together.
 * The defaults give about 2, 4, 8, 16, 30, 30 seconds, each shortened by up to 20%.
 *
 * Throws [IllegalArgumentException] when [initial] is not positive, [factor] is below 1.0,
 * [max] is below [initial] or [jitter] is outside 0.0 to 1.0.
 */
public fun exponentialBackoff(
    initial: Duration = 2.seconds,
    factor: Double = 2.0,
    max: Duration = 30.seconds,
    jitter: Double = 0.2,
): BackoffPolicy

/**
 * One WebSocket connection that opens while its gate is open and reconnects by itself.
 * Created by [realtimeConnection]. Safe to use from any thread.
 */
public interface RealtimeConnection {
    /** The current state. Starts as [ConnectionState.Idle]; never completes. */
    public val state: StateFlow<ConnectionState>

    /**
     * The frames the server sends, in arrival order, across reconnects. Hot: frames go to the
     * collectors present when they arrive and are not replayed. Never completes and never
     * throws; faults are reported through [state].
     */
    public val incoming: Flow<RealtimeFrame>

    /**
     * Sends [frame]. Returns [RealtimeFault.NotConnected] when the state is not
     * [ConnectionState.Connected] and [RealtimeFault.SendFailed] when the write fails; never
     * throws for either. A failed send does not change [state] by itself: a broken socket is
     * noticed by the connection and retried. Cancellation is rethrown, and a cancelled send may
     * or may not have reached the server.
     */
    public suspend fun send(frame: RealtimeFrame): EmptyOutcome<RealtimeFault>

    /**
     * Asks for an attempt now. In [ConnectionState.Waiting] the rest of the wait is skipped; in
     * [ConnectionState.Failed] a new attempt starts with the attempt count back at 1. Does
     * nothing in any other state, including while the gate is closed. Returns at once.
     */
    public fun retryNow()
}

/** Sends [text] as a [RealtimeFrame.Text]; see [RealtimeConnection.send]. */
public suspend fun RealtimeConnection.send(text: String): EmptyOutcome<RealtimeFault>

/**
 * Creates a connection to [url] (`ws://` or `wss://`) on [httpClient] that lives in [scope]:
 * cancelling the scope closes the socket, ends in [ConnectionState.Idle] and never reconnects.
 * [httpClient] is not closed by the connection and needs no WebSockets plugin installed; a
 * retry plugin on it does not apply to the handshake, which only [backoff] retries.
 *
 * The connection is wanted while the latest value of [gate] is `true`; before the first value
 * the gate counts as closed, and a gate that completes keeps its last value. When the gate
 * closes, the socket closes and the state is [ConnectionState.Idle]; when it reopens, an attempt
 * starts at once with the attempt count back at 1.
 *
 * [headers] is called before every attempt, so a refreshed token is used on the next connect.
 * An exception from [gate] or [headers] is not caught: it fails [scope]. An app without
 * credentials closes its gate instead.
 *
 * At most [incomingCapacity] frames, at least 1, wait for a slow collector of
 * [RealtimeConnection.incoming]; beyond that [onIncomingOverflow] applies. Throws
 * [IllegalArgumentException] when [incomingCapacity] is below 1.
 *
 * The connection sends no pings of its own. To have a silently dead socket noticed, turn on the
 * engine's pings on [httpClient]: OkHttp's `pingInterval` on Android, the WebSockets plugin's on
 * iOS.
 *
 * State changes and fault kinds go to [logger]; frame contents and header values are never logged.
 */
public fun realtimeConnection(
    httpClient: HttpClient,
    url: String,
    gate: Flow<Boolean>,
    scope: CoroutineScope,
    headers: suspend () -> Map<String, String> = { emptyMap() },
    backoff: BackoffPolicy = exponentialBackoff(),
    incomingCapacity: Int = 100,
    onIncomingOverflow: BufferOverflow = BufferOverflow.SUSPEND,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
    logger: Logger? = null,
): RealtimeConnection
```

New in `:realtime:testing` (`com.bksd.realtime.testing`):

```kotlin
/**
 * A [RealtimeConnection] for tests that connects to nothing. The test sets the state, pushes
 * incoming frames and reads what was sent. Not thread-safe; intended for single-threaded tests.
 */
public class FakeRealtimeConnection(
    initialState: ConnectionState = ConnectionState.Idle,
) : RealtimeConnection {
    override val state: StateFlow<ConnectionState>
    override val incoming: Flow<RealtimeFrame>

    /** Every frame accepted by [send], in order. */
    public val sent: List<RealtimeFrame>

    /** How many times [retryNow] was called. */
    public val retryNowCalls: Int

    /** When set, [send] in [ConnectionState.Connected] returns this fault and records nothing. */
    public var sendFault: RealtimeFault?

    /** Moves the connection to [state]. */
    public fun setState(state: ConnectionState)

    /** Delivers [frame] to the collectors of [incoming]; suspends until they have it. */
    public suspend fun receive(frame: RealtimeFrame)

    /**
     * As the real connection: [RealtimeFault.NotConnected] unless the state is
     * [ConnectionState.Connected]; otherwise [sendFault] if set, or success after recording [frame].
     */
    override suspend fun send(frame: RealtimeFrame): EmptyOutcome<RealtimeFault>

    override fun retryNow()
}
```

No public `expect`/`actual`. One internal pair:

```kotlin
internal expect fun Throwable.platformFault(): RealtimeFault?
```

- Android (`actual`): `java.net.ProtocolException` is `Rejected`; `java.net.SocketTimeoutException` is `Timeout`; `javax.net.ssl.SSLException` is `Unknown`; anything else is `null`, left to common code.
- iOS (`actual`): reads the `NSError` inside Ktor's `DarwinHttpRequestException`. `NSURLErrorBadServerResponse` is `Rejected`; `NSURLErrorTimedOut` is `Timeout`; `NSURLErrorNotConnectedToInternet`, `NSURLErrorNetworkConnectionLost`, `NSURLErrorCannotFindHost`, `NSURLErrorCannotConnectToHost` and `NSURLErrorDNSLookupFailed` are `NoConnection`; any other `NSError` is `Unknown`; anything else is `null`.

Third-party types in public signatures: `io.ktor.client.HttpClient`, `kotlinx.io.bytestring.ByteString`, `kotlinx.coroutines.channels.BufferOverflow`.

## Context

- See proposal.md for why, and decisions.md for D1 to D13.
- Model for the module: `:haptics` and `:notifications` (no Compose, `kmp.library` convention, common contract, internal adapters) and `:haptics:testing` for the fake.
- The engines hide most of a refused handshake (decisions.md, Facts): only 401 is a readable status on both; everything else is an exception type or an `NSError` code. A test process on the iOS simulator cannot reach a public TLS host, so the iOS-simulator gate can only run code that sits behind the transport seam.
- `:network`'s client installs `HttpRequestRetry` for GET, which a WebSocket handshake is.

## Goals / Non-Goals

**Goals:**
- The state machine is common code with one owner, and every transition is tested on the host and the iOS simulator with virtual time.
- Classification happens once: exception or close reason in, `RealtimeFault` out, and retrying is a pure function of the fault.
- The Ktor adapter is thin and contains no decisions.

**Non-Goals:**
- Anything in decisions.md, Out of scope.
- Changing `:network` (see Risks, pings on Android).

## Decisions

### 1. One owner for the state machine

`DefaultRealtimeConnection` launches one coroutine in `scope` on `dispatcherProvider.default`. It is the only writer of the state and of the current session. Everything that can happen arrives as an event on one channel: the gate changed, `retryNow()` was called, an attempt opened or failed, the session ended, a wait elapsed.

The rules live in a pure function, `step(machine, event, backoff): Step`, where `Step` is the next machine value plus the effects to run (open, close session, start wait, cancel wait, watch a session). The machine value holds the public `ConnectionState`, whether the gate is open, two counters, a generation number and the current session. The counters are separate because they answer different questions: `failures` counts failures in a row and feeds the back-off policy, `attempts` numbers `Connecting(attempt)`. After a drop from `Connected` the wait is `delayFor(1)` and the next attempt is number 1. The generation number grows on every gate close, so an event from an attempt, a wait or a session that was already abandoned is recognised and dropped. The coroutine only feeds events to `step` and runs the effects. This is the reducer shape the coding standard asks for, and it makes the rules testable without coroutines.

`send` reads the machine's current value once (a `StateFlow` read), returns `NotConnected` unless it is connected, and writes to that session. If the session has died in between, the write fails and the result is `SendFailed`. `retryNow()` and gate changes only post events.

Alternative considered: a mutex around mutable fields. Rejected: it keeps several writers and makes ordering between the gate, the retry timer and the read loop a matter of lock order, which is weakness 3 again.

### 2. Transport seam

```kotlin
internal fun interface RealtimeTransport {
    suspend fun open(url: String, headers: Map<String, String>): Outcome<RealtimeSession, RealtimeFault>
}

internal interface RealtimeSession {
    val frames: ReceiveChannel<RealtimeFrame>
    suspend fun send(frame: RealtimeFrame): Boolean
    suspend fun awaitEnd(): RealtimeFault
    suspend fun close()
}
```

`realtimeConnection(...)` is a public function over an internal one that takes a `RealtimeTransport`; tests pass a scripted transport. `awaitEnd` returns once, with the fault that ended the session (`Closed(code, reason)` when the server sent a close frame, otherwise the classified exception or `NoConnection`).

### 3. Ktor adapter

`KtorRealtimeTransport(httpClient)`, common code:

- Works on `httpClient.config { install(WebSockets) }`. A derived client shares the caller's engine through a reference count (read in Ktor 3.6.1 and 3.6.3: `config {}` passes the parent's `manageEngine` on and the engine closes when its last client does), and `install` on an already installed plugin keeps the caller's settings (their iOS ping interval). The module therefore closes its derived client when the connection's scope ends, which releases its reference; the caller's client and the engine stay usable, and the Android integration test asserts that.
- Opens with `prepareRequest` and reads the response status before asking for the session: 101 continues, 401 is `Unauthorized`, any other status is `Rejected`. This is why no message text is ever read: Ktor's own `webSocketSession` reports the status only inside an exception message.
- Sets the headers of this attempt and `retry { noRetry() }` on the request.
- Maps `Frame.Text` and `Frame.Binary` to `RealtimeFrame`, and back for sending. Other frame types are the engine's business.

### 4. Classification

`Throwable.toRealtimeFault()` in common code, in this order: `platformFault()` if it answers; Ktor's `HttpRequestTimeoutException`, `ConnectTimeoutException` and `SocketTimeoutException` are `Timeout`; `kotlinx.io.IOException` is `NoConnection`; everything else is `Unknown(message)`. A `CancellationException` is rethrown when the connection's own coroutine is no longer active; otherwise its cause is classified, because the Darwin engine reports a lost network as a cancellation with the real error as cause.

`RealtimeFault.isRetried` is an internal property and the only place that rule lives:

| Fault | Retried |
|---|---|
| `NoConnection`, `Timeout`, `Rejected` | yes |
| `Closed` with 1002, 1003, 1007, 1008, 1009, 1010 | no |
| `Closed` with any other code | yes |
| `Unauthorized`, `Unknown` | no |
| `NotConnected`, `SendFailed` | not applicable; `send` only |

TLS failures are `Unknown` on both platforms, as in Chirp, where they were not retried.

### 5. Back-off

`exponentialBackoff` computes `min(initial × factor^(attempt − 1), max)` and multiplies by `1 − random × jitter`. The public function calls an internal one that takes a `kotlin.random.Random`, so tests are deterministic. The attempt count is the machine's count of failures in a row; it is set to zero when a session opens, when the gate reopens and on `retryNow()` from `Failed`.

### 6. Incoming frames

A `MutableSharedFlow<RealtimeFrame>(replay = 0, extraBufferCapacity = incomingCapacity, onBufferOverflow = onIncomingOverflow)`. The owner's read loop moves frames from the current session into it, so with `SUSPEND` a slow collector holds the read loop back and nothing is dropped; with no collector a frame is dropped, as the KDoc says. The engine's own queue stays as the caller's client configures it.

### 7. Lifetime and errors

- The owner coroutine is a child of `scope`. Its `finally` closes the session without waiting on the network longer than the close itself and sets `Idle`.
- The gate is collected inside the owner's coroutine tree with `distinctUntilChanged`; its completion ends only that collection. An exception from the gate or from `headers` is not caught and so fails `scope` (D11).
- `require(incomingCapacity >= 1)` and the back-off argument checks throw `IllegalArgumentException` at creation.

### 8. Logging

With a logger: one line per state change (state name, attempt, wait, fault kind and close code), at `info`, except that a change to `Failed` is one `warn` line instead. Never a frame, a header, a close reason text or the URL's query.

### 9. Module wiring

- `realtime/build.gradle.kts`: `kmp.library`, `publish`, `ktlint`, `detekt`, `kover`. `commonMain`: `api(projects.foundation)`, `api(libs.ktor.client.core)`, `api(libs.kotlinx.io.bytestring)`. `commonTest`: `projects.foundation.testing`. `androidHostTest`: `libs.ktor.client.okhttp`. `iosMain`: `implementation(libs.ktor.client.darwin)`, approved by Burak on 2026-12-20, because the `NSError` behind an iOS failure is only reachable through that engine's `DarwinHttpRequestException`. Common and Android main code name no engine.
- New catalog entry: `kotlinx-io-bytestring` (owner: `:realtime`), 0.9.1 when planned and 0.9.3 after the catalog bump of 2026-12-20.
- `realtime/testing`: `api(projects.realtime)`.
- `settings.gradle.kts`, BOM, ABI dumps for both, `AGENTS.md` (state section, module list, dependency rule "`realtime` depends on `foundation`", tech-stack row for kotlinx-io ByteString, capability list), README section with the two ping settings, CHANGELOG 0.8.0, `version=0.8.0`.

### 10. Sample

`RealtimeRoot` / `RealtimeScreen`, reached from a new Settings row, as MVI on Transform like the newer screens: a URL field (default `wss://echo.websocket.org`), a Connect switch that is the gate, the current state in words, a text field with Send, a "Send 3 bytes" button for the binary half, and a list of the last frames received. The connection is created for the screen from the sample's existing `SampleDependencies.httpClient`, which is `:network`'s client, so the sample also shows that the handshake is not retried twice. Changing the URL closes the gate and creates a new connection. No cleartext exception is added, so a `ws://` URL works only where the platform already allows it.

### 11. Tests

- Unit, host and iOS simulator, virtual time with `TestDispatcherProvider` and a scripted transport: every scenario of the spec that does not need a real server. That is the back-off sequence and jitter bounds, attempt reset after a successful open, gate close and reopen, immediate connect on reopen, each non-retried fault ending in `Failed`, each retried fault ending in `Waiting`, `retryNow()` in every state, `send` outcomes in every state, no reconnect after the scope ends, headers requested per attempt, gate before its first value and after completion, an exception from the gate and from `headers` failing the scope, buffer overflow in each mode, and nothing personal in a `RecordingLogSink`.
- Unit: `step` on its own for each state and event pair; `exponentialBackoff` argument checks; `isRetried` for every fault.
- Platform: `platformFault()` with constructed exceptions in `androidHostTest`, and with constructed `NSError`s in `iosTest`.
- Integration, Android host only: real OkHttp engine through the public `realtimeConnection` against a small server on a loopback `ServerSocket` in the test sources (`com.sun.net.httpserver` is not on the Android host-test classpath). It answers the upgrade with 401, 403 and 503, and there is a closed port: asserts `Unauthorized`, `Rejected`, `Rejected`, `NoConnection`, and that a client with `HttpRequestRetry` makes one request per attempt. Because the server also speaks enough of the WebSocket protocol, the test covers more than planned: a text and a binary echo round trip, the attempt's headers arriving, server closes with 1008 (`Failed`), 4001 and 1000 (`Waiting`) with their reason, a socket dropped without a close frame (`NoConnection`), a normal close (1000) reaching the server when the gate closes, and the caller's client still answering after the connection's scope ends. This guards the facts the classification rests on when Ktor is upgraded.
- `FakeRealtimeConnection` gets its own test on both platforms.
- By hand, on the Android emulator and the iOS simulator: the sample's echo round trip, text and binary, the states while toggling the gate and while the network is off, and reconnecting when it returns.

## Risks / Trade-offs

- [A 403 or 404 handshake is retried for ever, every 24 to 30 s] → D12, Burak's choice. The app sees `Waiting(cause = Rejected)` and can close its gate. Listed in the CHANGELOG as a known limitation.
- [No pings unless the app turns them on, and `:network`'s `httpClient` has no hook for OkHttp's `pingInterval`] → the README shows building the realtime client with the OkHttp engine configured in the app's Android code. The sample runs without pings on Android. A hook in `:network` would be its own change; not proposed here.
- [A missed ping is `Timeout` on Android and `Closed(1011)` or `NoConnection` on iOS] → D4. Both are retried; documented.
- [An unmapped platform error is `Unknown` and stops reconnection] → the mapping lists cover what Chirp handled plus host lookup and refusal on iOS; `retryNow()` and the gate recover. Each unmapped error seen later is one line in `platformFault()`.
- [A server that accepts and drops at once is retried about every 2 s] → accepted in D10; jitter still spreads clients.
- [`SUSPEND` does not bound memory, because the engine queue is unlimited] → D9; documented in the README.
- [Engine behaviour was read on Ktor 3.6.1 and 3.6.3 and probed on Android only] → the Android integration test fails if it changes; iOS has no such guard and is checked by hand through the sample.
- [Not verified against a real server: close codes, `Rejected` on iOS beyond the one probe, anything on a physical phone] → CHANGELOG, known limitations.

## Open Questions

None that change the specs or the tasks.
