# Decisions: add-network

Confirmed with Burak on 2026-11-29 ("always record decisions").

## Summary

`:network` ships a single Ktor client factory (`httpClient`) with JSON negotiation, bearer auth with one refresh-and-replay, bounded retries, timeouts and redacted optional logging; a status-grouped `NetworkFault` hierarchy; and a reified `safeCall` mapping every failure to `Outcome`. dummyjson.com becomes the sample's data source, settling plan open item 3.

## Decisions

### D1 - Factory shape
- **Question**: One parameter factory or a config class? (Delegated to SOLID judgment.)
- **Decision**: `httpClient(baseUrl, tokenProvider = null, logger = null, configure = {})` returning Ktor's `HttpClient` (used directly). The trailing `configure: HttpClientConfig<*>.() -> Unit` is the open-for-extension hatch, so the frozen signature never grows for one-off needs; providers are injected interfaces.
- **Alternatives**: A NetworkConfig holder class.
- **Depends on**: -

### D2 - Status-grouped faults
- **Question**: What is the NetworkFault hierarchy?
- **Decision**: `NoConnection`, `Timeout`, `Unauthorized(code)`, `Forbidden(code)`, `NotFound(code)`, `Client(status, code)` for other 4xx, `Server(status, code)` for 5xx, `Serialization`, `Unknown(message)`. The optional `code` is parsed from a machine-readable `code` field in the error body; never from message text.
- **Alternatives**: One generic `Http(status, code)` case.
- **Why**: The user chose grouped variants for direct consumer matching (re-auth on Unauthorized, retry UX on Server).
- **Depends on**: -

### D3 - Auth
- **Question**: What does AuthTokenProvider cover?
- **Decision**: `suspend fun accessToken(): String?` attaches a Bearer header; on 401 the client calls `suspend fun refreshToken(): String?` once and replays; a second 401 surfaces `Unauthorized`. Wired through Ktor's Auth plugin.
- **Alternatives**: Bearer-only.
- **Depends on**: D1

### D4 - Retry
- **Question**: What retry policy ships?
- **Decision**: Max 2 retries with exponential backoff, GET/HEAD only, on connection failures, timeouts and 502/503/504, via Ktor's HttpRequestRetry.
- **Alternatives**: Including PUT/DELETE; no retries.
- **Depends on**: D1

### D5 - Safe call
- **Question**: Shape of the error-mapping helper?
- **Decision**: `suspend inline fun <reified T> safeCall(crossinline request: suspend () -> HttpResponse): Outcome<T, NetworkFault>`: 2xx parses T (parse failure → Serialization), non-2xx maps per D2 with the error-body code, transport exceptions map to NoConnection/Timeout, CancellationException always rethrows, anything else → Unknown.
- **Alternatives**: Per-verb helpers (safeGet/safePost).
- **Depends on**: D2

### D6 - Logging
- **Question**: Does the client log through foundation's Logger?
- **Decision**: Optional `logger: Logger?` bridges Ktor's Logging plugin at INFO with the Authorization header redacted; null (default) disables wire logging.
- **Alternatives**: No logging; consumers use the configure hatch.
- **Depends on**: D1

### D7 - Sample data source
- **Question**: Which API feeds the sample's paged list (plan open item 3)?
- **Decision**: dummyjson.com (`/products` with limit/skip/total pagination). No keys, no setup; docs/plan.md open item is marked settled in this change.
- **Alternatives**: jsonplaceholder (no paging metadata); an own Supabase project.
- **Depends on**: -

### D8 - Dependencies, timeouts, testing
- **Question**: Scopes, defaults and the testing story?
- **Decision**: ktor-client-core is `api` (HttpClient, HttpResponse, HttpClientConfig in signatures); content-negotiation, serialization-json, auth and logging are `implementation`; OkHttp (androidMain) and Darwin (iosMain) engines via an internal expect/actual factory; `:foundation` api. Timeout defaults: connect 10s, request 30s. No `-testing` artifact: consumers test with Ktor MockEngine (added to this module's commonTest), and a fake AuthTokenProvider is a three-line inline class.
- **Alternatives**: api-scoped plugins; a published network-testing artifact.
- **Depends on**: D1

### D9 - Compatibility
- **Question**: Does any published signature change?
- **Decision**: No. `bksd-network` is a new artifact; additive only.
- **Depends on**: -

## Facts

- The error-handling skill mandates: errors as values via Outcome, status+body-code mapping (never message text), retries only for safe failures on idempotent requests, CancellationException rethrown - source: `.claude/skills/bksd-error-handling/SKILL.md`
- `network` exposes suspend functions and Flow and does not apply the Compose compiler - source: `AGENTS.md` dependency rules
- Ktor 3.6.1 is pinned with OkHttp/Darwin engines planned - source: `gradle/libs.versions.toml`, `docs/plan.md` section 6
- dummyjson.com/products supports limit/skip pagination and returns total - source: dummyjson public API docs
- M3 is done when a paged list loads from a network API with loading, empty and error states - source: `docs/plan.md` section 11

## Out of scope

- Websockets, multipart/uploads, response caching, certificate pinning
- `bksd-network-supabase` (optional later module per the plan)
- A queueing/offline request layer

## Deferred

- Whether paging (M3 next changes) needs a cursor-style error surface beyond NetworkFault - settle before: the add-paging design
