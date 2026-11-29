# Tasks

## 1. Module scaffold

- [x] 1.1 Add catalog entries: ktor-client-core, ktor-client-content-negotiation, ktor-serialization-kotlinx-json, ktor-client-auth, ktor-client-logging, ktor-client-okhttp, ktor-client-darwin, ktor-client-mock (version ref ktor)
- [x] 1.2 Create `network/build.gradle.kts` (kmp.library, serialization, publish, ktlint, detekt, kover; api foundation + ktor-client-core; implementation plugins; androidMain okhttp, iosMain darwin; commonTest ktor-client-mock), register `:network` in `settings.gradle.kts` and `:bom`; verify `./gradlew :network:publishToMavenLocal` produces `com.bksd:bksd-network`

## 2. Faults and safe call

- [x] 2.1 Implement `NetworkFault` and `safeCall` with the boundary mapping per the design (status groups, error-body code parsing, transport exceptions, cancellation rethrow)
- [x] 2.2 Write commonTests with MockEngine: 2xx parse success, malformed 2xx body → Serialization, 401/403/404/422/500 mapping with and without a body code, cancellation propagation; verify `testAndroidHostTest` and `iosSimulatorArm64Test` pass
- [x] 2.3 Run `updateLegacyAbi` and commit the dumps with the code

## 3. Client factory

- [x] 3.1 Implement `AuthTokenProvider`, the internal engine expect/actuals (OkHttp/Darwin) and `httpClient(...)` wiring negotiation, auth, retry, timeouts and the redacted logging bridge per the design
- [x] 3.2 Write commonTests with MockEngine: base-url resolution, configure-hatch override, bearer attach, 401 refresh-and-replay then Unauthorized, GET retries twice on 503 then succeeds, POST does not retry, Authorization never appears in a captured log sink; verify both test gates pass
- [x] 3.3 Run `updateLegacyAbi` and commit the dumps with the code

## 4. Documentation and integration

- [ ] 4.1 Mark plan open item 3 settled (dummyjson.com) in docs/plan.md and update AGENTS.md "Current state" for `:network`
- [ ] 4.2 Run every gate from AGENTS.md plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-network`); archiving is part of done.
