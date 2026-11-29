# Design

## Public API

All additive, in `com.bksd.network` (module :network), commonMain; the only expect/actual is the internal engine factory. Ktor types in signatures make ktor-client-core `api`.

```kotlin
/** Supplies and refreshes the bearer token. Implementations read store:secure. */
public interface AuthTokenProvider {

    /** The current access token, or null when logged out. Called per request. */
    public suspend fun accessToken(): String?

    /** Refreshes after a 401 and returns the new token, or null when refresh is impossible. Called at most once per request. */
    public suspend fun refreshToken(): String?
}

/** Network failures as values. Status faults carry the error body's machine-readable code when present. */
public sealed interface NetworkFault : Fault {
    public data object NoConnection : NetworkFault
    public data object Timeout : NetworkFault
    public data class Unauthorized(public val code: String?) : NetworkFault
    public data class Forbidden(public val code: String?) : NetworkFault
    public data class NotFound(public val code: String?) : NetworkFault
    public data class Client(public val status: Int, public val code: String?) : NetworkFault
    public data class Server(public val status: Int, public val code: String?) : NetworkFault
    public data object Serialization : NetworkFault
    public data class Unknown(public val message: String?) : NetworkFault
}

/**
 * Creates a configured [HttpClient]: JSON negotiation (ignoring unknown keys),
 * bearer auth with one refresh-and-replay when [tokenProvider] is set, retries
 * (max 2, exponential backoff, GET/HEAD, connection/timeout/502-504), connect
 * timeout 10s / request timeout 30s, and redacted wire logging at INFO when
 * [logger] is set. [configure] applies on top of the defaults.
 */
public fun httpClient(
    baseUrl: String,
    tokenProvider: AuthTokenProvider? = null,
    logger: Logger? = null,
    configure: HttpClientConfig<*>.() -> Unit = {},
): HttpClient

/**
 * Runs [request] and maps the outcome: 2xx parses [T] (parse failure →
 * [NetworkFault.Serialization]); non-2xx maps by status group with the error
 * body's code; transport failures map to NoConnection/Timeout; cancellation
 * rethrows; anything else → Unknown.
 */
public suspend inline fun <reified T> safeCall(
    crossinline request: suspend () -> HttpResponse,
): Outcome<T, NetworkFault>
```

## Context

See proposal.md — Why, and the delta spec for behavior. Constraints: the error-handling skill (no broad catches except at this mapping boundary, cancellation rethrown, status+code mapping), suspend/Flow-only module (no Compose compiler), Ktor 3.6.1 pinned.

## Goals / Non-Goals

**Goals:**
- One obvious client per backend; feature code never touches Ktor plugins or try/catch
- Faults consumers can match for re-auth and retry UX

**Non-Goals:**
- Websockets, uploads, caching, pinning, offline queues (decisions: Out of scope)

## Decisions

- **Engine via `internal expect fun httpClientEngineFactory(): HttpClientEngineFactory<*>`** — OkHttp actual in androidMain, Darwin in iosMain. No engine types in public API.
- **Auth via Ktor's `Auth`/bearer plugin**: `loadTokens` reads `accessToken()`, `refreshTokens` calls `refreshToken()` once (plugin semantics give the single replay); no token caching in :network — providers own token state.
- **Error-body code parsing**: an internal `@Serializable` `ErrorBody(code: String? = null)` read with a lenient, unknown-keys-ignoring Json; body text read defensively (a failure to read/parse the error body just yields code = null).
- **safeCall catches at the boundary**: specific Ktor/transport exceptions (`HttpRequestTimeoutException`, connect/socket timeout, IO/unresolved-host) map to Timeout/NoConnection; `CancellationException` is rethrown first; remaining Throwables map to Unknown(message) — this mapping boundary is the one sanctioned broad catch, per the skill's design-says-so clause.
- **Logging bridge**: a private Ktor `Logger` adapter forwarding to the bksd `Logger` at info; Ktor's `sanitizeHeader` redacts `Authorization`. LogLevel INFO (no bodies) to keep payloads out of logs.
- **Json instance**: `ignoreUnknownKeys = true`, `explicitNulls = false`; shared between negotiation and error parsing.
- **Retry**: `HttpRequestRetry` with `maxRetries = 2`, exponential delay, predicate = idempotent method && (recoverable exception || status in 502..504).

## Risks / Trade-offs

- [Grouped faults freeze nine cases] → chosen deliberately (D2); additions pre-0.1 stay allowed and marked.
- [OkHttp/Darwin behavior differences (e.g. timeout granularity)] → spec pins observable behavior; MockEngine tests are platform-shared, engine smoke happens through the sample in M3.
- [Auth plugin refresh semantics are Ktor-version-sensitive] → pinned 3.6.1; the refresh-replay scenario is tested with MockEngine.

## Migration Plan

Additive only: a new artifact, catalog entries, a plan-docs edit. No external consumers yet.
