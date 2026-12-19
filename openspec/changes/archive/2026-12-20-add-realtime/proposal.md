# Proposal

## Why

Chirp has a working WebSocket connection layer written for one app. Burak has decided to generalise it into bksd so other apps can share it, which is the repository's rule for when code may enter an SDK. Generalising is also the moment to fix six weaknesses of the original (below), each of which would otherwise be copied into every app that reuses it.

The module is transport only: connect, stay connected, report state, send and receive frames. It knows nothing of chat, queues or any application protocol, and nothing in it refers to an application or a backend.

Use case: the sample gains a Realtime screen that shows the connection's state changes and an echo round trip against `wss://echo.websocket.org`, the default of an editable URL field (D5).

## What Changes

- New module `:realtime` (`bksd-realtime`, package `com.bksd.realtime`, no Compose): `RealtimeConnection`, `ConnectionState`, `RealtimeFault`, `RealtimeFrame`, `BackoffPolicy`, `exponentialBackoff(...)`, the factory `realtimeConnection(httpClient, url, gate, scope, …)` and a `send(text)` extension. The approved signatures are in `design.md`, Public API (D10, D13).
- New module `:realtime:testing` (`bksd-realtime-testing`): `FakeRealtimeConnection` with scripted state changes, recorded sends and pushed incoming frames.
- The caller passes the `HttpClient` (D2); the app supplies the gate as a `Flow<Boolean>` (D1); frames are text and binary, decoded by the app (D3, D6); the module sends no pings of its own and documents how to turn on the engine's (D4).
- Both modules join the BOM; version 0.8.0; README, CHANGELOG and the `AGENTS.md` state section, module list, dependency rules, tech-stack table and capability list are updated; ABI dumps are added.

Nothing existing changes, so nothing is breaking.

### Behaviour kept from Chirp

- A gate drives the connection: it is open only while the app says it should be. When the gate closes, the socket closes and the state is `Idle`.
- Reconnect with exponential back-off, 2 s doubling to a 30 s cap.
- Only transport failures are retried.
- When the gate reopens, connect at once instead of waiting out the back-off.
- `send` while not connected returns a fault instead of throwing.

### Weaknesses fixed while generalising

1. **No jitter.** Every client retries on the same schedule, so a server restart brings all of them back in the same instant. Each wait is shortened by a random share of up to 20%, so the 30 s cap stays a cap.
2. **The attempt count never resets.** Chirp's `retryWhen` counter grows for the lifetime of the flow, so after a long healthy session one drop starts at the 30 s cap. The count resets after a successful open.
3. **Unowned mutable state.** `currentSession` and `shouldSkipBackoff` are plain variables touched from several coroutines; the skip flag, once set by a return to the foreground, also stays set until some later, unrelated failure consumes it. One owner runs the state machine and is the only writer of the state and the session.
4. **Stale credentials on reconnect.** Chirp captures the token when the flow is built. Headers are requested again for every attempt, so a refreshed token is used on the next connect.
5. **Failures classified by exception type, per platform.** Chirp decides retry and state from JVM exception classes on Android and from `NSError` codes and message text on iOS. Failures are mapped to `RealtimeFault` once, in common code where the types allow it, and retrying is decided from the fault. Not retried, ending in `Failed`: a handshake refused with 401 (`Unauthorized`), the close codes 1002, 1003, 1007, 1008, 1009 and 1010 (D8), and anything unmapped (`Unknown`). A handshake refused with any other status is `Rejected` and is retried, because neither engine reports that status as anything but message text (D12): this departs from the brief, which wanted 403 not retried.
6. **Fixed buffer.** Chirp buffers 100 incoming frames with no stated overflow rule. Capacity and overflow behaviour are parameters, defaulting to 100 frames and suspending, so nothing is dropped unless the app asks for it (D9).

Found while reading the same files, and fixed by the same design:

- A clean close from the server ends Chirp's read loop without an exception, so the flow parks with the state still `CONNECTED` and never reconnects (read from the code on the OkHttp path, not reproduced). Here a server close is a fault like any other and is retried or not by its code.
- Chirp logs every received frame's text. bksd never logs personal data: the module logs state changes and fault kinds, never frame contents or header values.
- After a failure that is not retried, Chirp stays in an error state until the gate changes. `retryNow()` gives the app a way out, for example after signing in again.

## Capabilities

### New Capabilities

- `realtime`: a gate-driven WebSocket connection that reconnects with jittered back-off, reports its state, classifies failures as typed faults, and sends and receives text and binary frames; with a scripted fake for consumers' tests.

### Modified Capabilities

None.

## Impact

- New directories `realtime/` and `realtime/testing/`; `settings.gradle.kts`, `bom/build.gradle.kts`, `gradle.properties` (0.8.0).
- Dependencies of `:realtime`: `:foundation` and `ktor-client-core` as `api` (WebSockets ship inside it in Ktor 3.6.1; no engine dependency, since the client is the caller's), and `kotlinx-io-bytestring` 0.9.1 as `api`, a new catalog entry at the version Ktor already brings (D6). No dependency on `:network`.
- `AGENTS.md`: state section, module list, dependency rule for `realtime`, tech-stack table (kotlinx-io ByteString), capability list.
- Sample: a Realtime screen and its wiring in `SampleDependencies`.
- Known limits carried into the design: a handshake refused with 403 or 404 is retried like a 503, since the status cannot be read without parsing message text (D12); a missed ping is reported differently per platform (D4).
- Out of scope for 0.8.0: outbox or offline queue, acknowledgements, ordering guarantees, presence, any application protocol, Server-Sent Events, connectivity and foreground observers, a heartbeat parameter, typed decoding.
