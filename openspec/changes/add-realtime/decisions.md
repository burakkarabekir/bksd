# Decisions: add-realtime

Confirmed with Burak on 2026-12-19.

## Summary

A new SDK module, `:realtime`, generalises Chirp's WebSocket connection layer into a transport-only connection: it opens while an app-supplied gate is open, reconnects with jittered exponential back-off, reports its state, classifies failures as typed faults and carries text and binary frames. It runs on an `HttpClient` the caller passes, has no platform code of its own in the public surface and no Compose, and ships a scripted fake in `:realtime:testing`. The sample gains a Realtime screen that talks to a public echo server. Target: 0.8.0 by 2026-12-24.

D1 to D5 are the open decisions of the design brief (`BKSD_REALTIME_BRIEF.md`); D6 to D13 are follow-ups they opened. D11 to D13 were answered later the same day, after handshakes were run on both engines; D12 and D13 amend D7 and one fault of D10. Burak gave no reasons beyond choosing among the options as described, so each **Why** quotes the consequence the chosen option stated.

## Decisions

### D1 - Where the gate comes from
- **Question**: Where does the gate (the signal that says the socket should be open) come from?
- **Decision**: The app supplies it: the factory takes `gate: Flow<Boolean>`. The module has no connectivity or foreground observers, no permission and no manifest entry.
- **Alternatives**: The module also ships connectivity and foreground observers for Android and iOS.
- **Why**: As offered: the module stays free of platform code; each app combines its own signed-in, online and foreground signals; observers can be their own later change (AGENTS.md places connectivity in `:foundation`).
- **Depends on**: -

### D2 - Relationship with `:network`
- **Question**: How does the module get its Ktor client, and how does it relate to `:network`?
- **Decision**: The caller passes an `HttpClient`. `:realtime` does not depend on `:network`; `ktor-client-core` is an `api` dependency.
- **Alternatives**: The module builds its own client; the module depends on `:network` and reuses `AuthTokenProvider`.
- **Why**: As offered: one engine and connection pool per app, and it works with `:network`'s client or any other. Accepted costs: Ktor's `HttpClient` in the signature, no control over the caller's engine (which limits D4 on Android), and the module must opt its handshake out of the client's own retry plugin.
- **Depends on**: -

### D3 - Frames
- **Question**: Which frames does the public API carry, and who decodes them into typed messages?
- **Decision**: Text and binary, through a `RealtimeFrame` type (`Text`, `Binary`) in `incoming` and `send` from the first release. Decoding is left to the app; the module has no serialization dependency.
- **Alternatives**: Text only (`Flow<String>`, `send(String)`; recommended); typed, serializer-based send and receive in the module.
- **Why**: As offered: binary never breaks the API later. Accepted cost: nothing in the sample or in Chirp sends binary, so that half is covered by unit tests only.
- **Depends on**: -

### D4 - Heartbeat
- **Question**: Who owns the heartbeat, given that the caller passes the client (D2)?
- **Decision**: The engine's pings, turned on by the app. No heartbeat parameter. The README and the factory's KDoc show the two settings: OkHttp's `pingInterval` on Android and the WebSockets plugin's ping interval on iOS.
- **Alternatives**: The module owns it with a `heartbeat` parameter, which would have reopened D2 to "the module builds its own client"; a module-owned idle timeout in common code.
- **Why**: As offered: it is what a caller-supplied client allows. Accepted costs: the reported cause of a missed answer can differ (Timeout on Android, NoConnection or Closed(1011) on iOS), and without the settings a silently dead socket stays `Connected` until a send fails.
- **Depends on**: D2

### D5 - What the sample connects to
- **Question**: What does the sample's Realtime screen connect to?
- **Decision**: A public echo server, `wss://echo.websocket.org`, as the default of an editable URL field, so the screen can be pointed at any server. The SDK contains no URL; every app passes its own.
- **Alternatives**: The public echo server with no URL field; a local echo server module in the repo.
- **Why**: As offered: no new module. Burak's note "each app creates https://websocket.org/ websocket" was confirmed to mean this: the sample's default is their echo, and apps pass their own URL.
- **Depends on**: -

### D6 - Binary payload type
- **Question**: How does `RealtimeFrame.Binary` carry its bytes?
- **Decision**: `kotlinx.io.bytestring.ByteString`. `kotlinx-io-bytestring` becomes an `api` dependency of `:realtime` and a new catalog entry.
- **Alternatives**: `ByteArray` (recommended; no new dependency).
- **Why**: As offered: immutable, with value equality, so frames compare cleanly in tests.
- **Depends on**: D3

### D7 - A handshake refused with a status other than 401 or 403
- **Question**: What is a handshake answered with, say, 503 or 404?
- **Decision**: A new fault `RealtimeFault.Rejected(status: Int?)`. A 5xx is retried; any other status is not and ends in `Failed`. `status` is null where the platform does not report it, and a null status is retried.
- **Alternatives**: Keep the brief's set (such a handshake is `Unknown`, not retried); no new type (5xx becomes `NoConnection`, other 4xx `Unknown`).
- **Why**: As offered: a 503 while the server restarts must be retried, which is the situation jitter exists for.
- **Depends on**: -
- **Amended by**: D12 and D13. The fault stays, without a status, and is always retried.

### D8 - Close codes that are not retried
- **Question**: Which server close codes end in `Failed` instead of a retry?
- **Decision**: 1002, 1003, 1007, 1008, 1009 and 1010. Every other code is retried, including the application's own 4000 to 4999; an app that knows its own code closes its gate when it sees `Waiting(cause = Closed(code))`.
- **Alternatives**: Only 1008; the six plus a factory parameter for the app's own codes.
- **Why**: As offered: these six say the server will refuse the same client again.
- **Depends on**: -

### D9 - Incoming buffer defaults
- **Question**: What are the defaults when a collector of `incoming` is slower than the server?
- **Decision**: `incomingCapacity = 100` and `onIncomingOverflow = BufferOverflow.SUSPEND` (kotlinx.coroutines' enum), both parameters of the factory.
- **Alternatives**: 100 frames dropping the oldest; no defaults (both required).
- **Why**: As offered: nothing is dropped by default. Accepted cost: memory is not strictly bounded, because Ktor's engine queue behind the module's buffer is unlimited by default.
- **Depends on**: -

### D10 - The public API
- **Question**: Is the sketched public API (now the Public API section of `design.md`) approved, including the points added beyond the brief?
- **Decision**: Approved as sketched. Beyond the brief: `Waiting(retryIn, cause)`; `retryNow()` leaves `Failed` and skips the wait in `Waiting`, and does nothing elsewhere; a `scope: CoroutineScope` parameter instead of a `close()`; jitter only shortens a wait, so `max` is a true cap; `Unknown` is not retried; `incoming` is hot, without replay; attempts count from 1; a `send(text: String)` extension.
- **Alternatives**: Approve with changes; not yet.
- **Why**: Not stated.
- **Depends on**: D1, D2, D3, D4, D6, D7, D8, D9
- **Amended by**: D13 (`Rejected` is a `data object`; `Unauthorized` means 401).

### D11 - A gate that completes, and callbacks that throw
- **Question**: What happens when the gate flow completes, and when the gate flow or the `headers` callback throws?
- **Decision**: A gate that completes keeps its last value, so the connection carries on as it was. An exception from the gate or from `headers` is a programmer error and is not caught: it fails the scope the connection lives in.
- **Alternatives**: Catch and log the exception and end in `Failed(Unknown)`; treat completion as a closed gate.
- **Why**: As offered: bksd's rule that an SDK never catches broadly and continues.
- **Depends on**: D1

### D12 - Refused handshakes other than 401
- **Question**: Run on both engines, a 403, 404 and 503 handshake give one identical error on iOS and carry their status only in OkHttp's message text on Android. How are they classified?
- **Decision**: The same on both platforms: only 401 is `Unauthorized`. Every other refused handshake is `Rejected` and is retried. No exception message is parsed.
- **Alternatives**: Read the status from OkHttp's message on Android and report it there (recommended); as that, but not retrying an unknown status on iOS.
- **Why**: As offered: no message parsing and no platform difference. Accepted cost: a 403 or 404 handshake is retried at the back-off cap on both platforms until the app closes its gate, which departs from the brief's "401/403 must not be retried".
- **Depends on**: D7

### D13 - The shape of `Rejected`
- **Question**: With D12 the status is never known. What shape does `RealtimeFault.Rejected` have?
- **Decision**: `data object Rejected`. `Unauthorized` means a handshake refused with 401.
- **Alternatives**: Keep `Rejected(status: Int?)`, always null in this release.
- **Why**: As offered: no field that is always null. Adding a status later is a marked breaking change.
- **Depends on**: D12

## Facts

- Chirp's layer and its weaknesses - source: `cmp-chirp/feature/chat/data/src/commonMain/kotlin/com/bksd/chat/data/socket/KtorWebSocketConnector.kt`, `.../handler/retry/ConnectionRetryHandler.kt`, `.../handler/error/ConnectionErrorHandler{,.android,.ios}.kt` (read 2026-12-19; Chirp is on Ktor 3.3.3)
- bksd is on Ktor 3.6.1 and version 0.7.0 - source: `gradle/libs.versions.toml`, `gradle.properties`
- The client WebSockets plugin is part of `ktor-client-core`; no extra artifact - source: `ktor-client-core-3.6.1-sources.jar`, `io/ktor/client/plugins/websocket/`
- Pings are off by default; on Android only the OkHttp engine's own `pingInterval` turns them on (the engine never applies the plugin's interval) and an outgoing `Frame.Ping` is refused; on iOS Ktor's pinger runs from the plugin's interval with a timeout of twice the interval - source: `OkHttpWebsocketSession.kt`, `OkHttpEngine.kt`, `WebSockets.kt`, `PingPong.kt` (3.6.1 sources)
- A 401 handshake reaches the plugin as a status on both engines and is thrown as `WebSocketException`; a bearer `Auth` plugin on the client refreshes and replays first; other statuses arrive as engine exceptions - source: `OkHttpWebsocketSession.onFailure`, `DarwinWebsocketSession.didComplete`, `WebSockets.kt` (3.6.1 sources)
- `HttpTimeout`'s request timeout skips WebSocket requests; `HttpRequestRetry` does not, but a request can opt out with `retry { noRetry() }` - source: `HttpTimeout.kt`, `HttpRequestRetry.kt` (3.6.1 sources)
- `:network`'s `httpClient(...)` installs `HttpRequestRetry` for GET and no WebSockets plugin - source: `network/src/commonMain/kotlin/com/bksd/network/HttpClientFactory.kt`
- Both engines' frame queues are unlimited by default, and OkHttp's engine rejects a bounded incoming queue that suspends - source: `WebSocketChannelsConfig.kt`, `OkHttpWebsocketSession.kt` (3.6.1 sources)
- Ktor 3.6.1 already brings `kotlinx-io-bytestring` 0.9.1 - source: `ktor-io-3.6.1.module`, `kotlinx-io-core-0.9.1.module` in the Gradle cache
- `wss://echo.websocket.org` and `wss://ws.postman-echo.com/raw` both answered a WebSocket handshake with 101 - source: `curl`, 2026-12-19
- A scope parameter is the repository's lifecycle convention - source: `state/api/state.klib.api` (`appStateStore(dataStore, scope, dispatcherProvider)`)
- Run on 2026-12-19 through Ktor 3.6.1 against a local server answering the upgrade with a fixed status: on the Android host (OkHttp) 401 gives `WebSocketException("Handshake exception, expected status code 101 but was 401")` and 403, 404, 503 give `java.net.ProtocolException("Expected HTTP 101 response but was '403 Forbidden'")` and the like; on the iOS simulator (Darwin) 401 gives the same `WebSocketException` and 403, 404, 503 all give `DarwinHttpRequestException` wrapping `NSURLErrorDomain` code -1011 with no status - source: a temporary test in `:network`, since deleted
- A test process on the iOS simulator cannot make TLS connections to public hosts (`NSURLErrorDomain` -1202 for three different hosts), so nothing in the iOS-simulator gate can reach a real `wss://` server - source: the same temporary test
- The remaining Ktor behaviour above (pings, retry plugin, queues) is read from source and was not run - source: this document

## Out of scope

- Outbox or offline queue, acknowledgements, ordering guarantees, presence, any application protocol, Server-Sent Events (the brief).
- Connectivity and foreground observers (D1).
- A heartbeat or idle-timeout parameter (D4).
- Typed decoding and any serialization dependency (D3).
- A parameter for the app's own non-retryable close codes (D8).
- A `close()` on the interface, a separate fault type for `send`, a minimum uptime before the attempt count resets (D10).
- A local echo server in the repo (D5).

## Deferred

- Whether implementation starts once the plan is complete - settle before: implementation (Burak says when)
