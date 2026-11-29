# Proposal

## Why

M3's acceptance — a paged list loading from a real API with loading, empty and error states — needs a configured HTTP client, typed network errors and an error-mapping helper before `:paging` can exist. Nothing in the repo can make a network request today, and the sample's data source (plan open item 3) was still undecided.

## What Changes

- New module `:network`, published as `com.bksd:bksd-network` (suspend/Flow only, no Compose):
  - `httpClient(baseUrl, tokenProvider?, logger?, configure)` wiring JSON negotiation, bearer auth with one refresh-and-replay on 401, retries (max 2, backoff, GET/HEAD, connection/timeout/502-504), timeouts (10s/30s) and optional redacted wire logging over the platform engine (D1, D3, D4, D6, D8)
  - the status-grouped `NetworkFault` hierarchy with error-body `code` parsing (D2)
  - `safeCall<T>` mapping every transport, status and parse failure to `Outcome<T, NetworkFault>`, rethrowing cancellation (D5)
- Catalog gains the Ktor library entries (core api; negotiation/json/auth/logging implementation; OkHttp and Darwin engines)
- docs/plan.md: open item 3 settled — dummyjson.com is the sample's data source (D7)
- No `-testing` artifact; MockEngine in this module's commonTest is the testing story (D8)

No **BREAKING** changes: `bksd-network` is a new artifact (D9).

## Capabilities

### New Capabilities
- `network`: how bksd apps make HTTP calls — client configuration, authentication, retries, and how every failure becomes a typed value.

### Modified Capabilities

None.

## Impact

- Code: new `network/` module, `settings.gradle.kts`, `:bom`, catalog, `docs/plan.md` (open item 3), AGENTS.md current state
- Published artifacts: `bksd-network` (new), `bksd-bom`
- Dependencies: Ktor 3.6.1 (client-core api; content-negotiation, serialization-kotlinx-json, auth, logging implementation; okhttp/darwin engines per platform), `:foundation` (api)
- Consumers: `:paging` (M3 next) and the sample's Home list build on this
