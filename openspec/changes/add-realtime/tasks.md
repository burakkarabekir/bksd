# Tasks

## 1. Modules and contract

- [ ] 1.1 Read the `bksd-module-structure`, `bksd-public-api`, `bksd-error-handling` and `bksd-testing` skills; add `kotlinx-io-bytestring` 0.9.1 to the catalog; create `:realtime` and `:realtime:testing` with the dependencies in design decision 9, add them to `settings.gradle.kts` and the BOM; verify both modules configure and `./gradlew checkBomCoverage` passes
- [ ] 1.2 Add `ConnectionState`, `RealtimeFault`, `RealtimeFrame`, `BackoffPolicy`, `RealtimeConnection` and the `send(text)` extension with the KDoc in design.md; verify both platforms compile
- [ ] 1.3 Add `exponentialBackoff` over an internal function that takes a `Random`; verify commonTest covers the un-jittered sequence 2, 4, 8, 16, 30, 30 s, the jitter bounds at the cap (24 to 30 s), jitter zero, and each `IllegalArgumentException`
- [ ] 1.4 Add the internal `RealtimeFault.isRetried`; verify commonTest covers every fault and each of the six close codes against a retried one
- [ ] 1.5 Run `updateLegacyAbi` for `:realtime`; verify the dump contains exactly the declarations of 1.2 and 1.3 and `checkLegacyAbi` passes

## 2. State machine

- [ ] 2.1 Add the internal `RealtimeTransport` and `RealtimeSession` seam and the pure `step(machine, event)`; verify commonTest covers each state against each event, including a gate change during a wait and `retryNow()` in every state
- [ ] 2.2 Add `DefaultRealtimeConnection` (one owner coroutine, event channel, effects) and the internal factory that takes a transport; verify commonTest, with virtual time, `TestDispatcherProvider` and a scripted transport, covers: gate open, close and reopen; immediate connect on reopen; waits following the policy; attempt reset after a successful open; each non-retried fault ending in `Failed` and each retried one in `Waiting` with its cause; a clean server close leaving `Connected`; headers requested once per attempt with the second attempt carrying the new value; no attempt after the scope is cancelled
- [ ] 2.3 Add `send` and the incoming `MutableSharedFlow`; verify commonTest covers `send` in every state (`NotConnected`, success, `SendFailed`), cancellation of a send, text and binary delivery in order, delivery across a reconnect, and overflow with `SUSPEND` (150 frames all arrive), `DROP_OLDEST` and `DROP_LATEST`, and `IllegalArgumentException` for a capacity below 1
- [ ] 2.4 Verify commonTest covers the gate's edges and programmer errors: nothing before the first value, a completed gate keeping its last value, and an exception from the gate and from `headers` failing the scope
- [ ] 2.5 Add logging; verify with `RecordingLogSink` that state changes are logged and that no entry contains a header value or a frame's text
- [ ] 2.6 Verify `checkLegacyAbi` still passes: nothing public was added in this group

## 3. Ktor adapter and classification

- [ ] 3.1 Add `Throwable.toRealtimeFault()` in common code and the `expect`/`actual` `platformFault()`; verify `androidHostTest` covers `ProtocolException`, `SocketTimeoutException`, `SSLException` and an unmapped `IOException`, `iosTest` covers each listed `NSError` code and an unlisted one, and commonTest covers Ktor's timeout exceptions and a cancellation with a cause
- [ ] 3.2 Add `KtorRealtimeTransport` (derived client, status read before the session, per-attempt headers, `noRetry`, frame mapping, close reason) and the public `realtimeConnection(...)`; verify on the Android host, with the real OkHttp engine against the JDK's `HttpServer`, that 401 is `Unauthorized`, 403 and 503 are `Rejected`, a closed port is `NoConnection`, a client with `HttpRequestRetry` makes one request per attempt, and the caller's client still answers a plain GET after the connection's scope ends
- [ ] 3.3 Check on the iOS simulator, through the sample or a scratch run, that a derived client keeps a caller's WebSockets ping interval and that an `NSError` reaches `platformFault()` through a cancellation; record what was seen in the CHANGELOG's verification list, and tell Burak if either differs from design decisions 3 and 4
- [ ] 3.4 Run `updateLegacyAbi` for `:realtime`; verify the only addition is `realtimeConnection` and `checkLegacyAbi` passes

## 4. Fake

- [ ] 4.1 Add `FakeRealtimeConnection`; verify its own commonTest covers `setState`, `receive`, `sent` order, `sendFault`, `NotConnected` outside `Connected`, and `retryNowCalls`, on host and iOS simulator
- [ ] 4.2 Run `updateLegacyAbi` for `:realtime:testing`; verify the dump contains exactly the fake's public API in design.md and `checkLegacyAbi` passes

## 5. Sample, docs and release

- [ ] 5.1 Add `RealtimeRoot` / `RealtimeScreen` (MVI on Transform, each composable in its own file with its preview, the Root without one), the Settings row and route, and `:realtime` to the sample's dependencies; verify `checkComposeStability` passes and, on the Android emulator and the iOS simulator, the echo round trip for text and for binary, `Idle` when the switch is off, `Waiting` with the network off and `Connected` again when it returns
- [ ] 5.2 Set `version=0.8.0`; update the README (module section, the two ping settings, building a client with OkHttp pings), the CHANGELOG (what was verified; known limitations: 403 and 404 handshakes are retried, no pings by default, differing cause for a missed ping, close codes and physical phones not verified) and `AGENTS.md` (state section, module list, dependency rule, tech-stack row, capability list); verify `checkBomCoverage` passes
- [ ] 5.3 Run all gates: `:sample:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:sample:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkLegacyAbi`, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck`, `detekt`; verify each exits 0
- [ ] 5.4 Run `openspec validate add-realtime --strict`; verify it passes

## Workflow follow-up

- Commit after each task group once the gates pass; never push.
- Archive the change and commit; tagging `v0.8.0` and pushing are Burak's call.
