# Decisions: add-store-db

Confirmed with Burak on 2026-11-30 (standing rule: decisions recorded directly after the summary).

## Summary

`:store:db` ships in 0.1 as thin Room 3 setup: a preconfigured `RoomDatabase.Builder` (bundled SQLite, DispatcherProvider io context, platform paths) with no silent destructive migrations. It earns its place through an offline cache in the sample: `:paging` gains a Room-agnostic `cachedOffsetPager` (internal RemoteMediator, always refreshes on open), and `PagedColumn` gains `onRefreshError` so apps can report a failed refresh while cached rows stay on screen. Every composable parameter must be inferred stable, enforced by a new `checkComposeStability` gate; `SnackbarHostState` becomes `@Stable` and paging-ui wraps `LazyPagingItems` in its own `@Stable PagedItems<T>`.

## Decisions

### D1 - Scope in 0.1
- **Question**: Does store:db ship in 0.1, given rule 6 (no module without a consumer) and an M3 list that needs no database?
- **Decision**: Keep it. The sample caches dummyjson products in Room so the paged list works offline; this settles plan open item 4.
- **Alternatives**: A favorites table as the consumer; deferring store:db past 0.1.
- **Depends on**: -

### D2 - Setup surface
- **Question**: What wraps Room 3's builder?
- **Decision**: A preconfigured builder: `roomDatabaseBuilder<T>(path, factory?, dispatcherProvider)` in common code returns Room's own `RoomDatabase.Builder<T>` with bksd defaults; Android (`Context` + name) and iOS (name) conveniences resolve platform paths. Consumers add migrations and callbacks, then call `build()` and hold one instance. No caching inside the SDK.
- **Alternatives**: A one-call factory hiding the builder; both.
- **Depends on**: D1

### D3 - Driver
- **Question**: Which SQLite driver is the default?
- **Decision**: androidx `sqlite-bundled` (BundledSQLiteDriver) on both platforms: one SQLite version and feature set everywhere.
- **Alternatives**: Platform drivers; bundled with a driver parameter.
- **Depends on**: D2

### D4 - Migration policy
- **Question**: What do the defaults enforce?
- **Decision**: Schema export on through the `room` convention plugin; explicit and auto-migrations are the path. Destructive fallback is never set by bksd; an app opts in by calling Room's own `fallbackToDestructiveMigration(...)` on the returned builder, so no extra parameter is needed. A missing migration fails loudly.
- **Alternatives**: Destructive fallback on by default.
- **Depends on**: D2

### D5 - Cache mediation
- **Question**: Where does network-to-database mediation live?
- **Decision**: A Room-agnostic helper in `:paging`: `cachedOffsetPager(pageSize, fetch, cachedCount, writePage, cachedPagingSource)` returning `Flow<PagingData<T>>`. The RemoteMediator stays internal, so Paging's experimental mediator API never leaks. Offset APIs only: the cache is always a prefix of the remote list, so the next remote offset is the cached row count. `:paging` stays free of Room; `store:db` stays a setup module.
- **Alternatives**: Sample-only mediator; mediation inside store:db.
- **Depends on**: D1

### D6 - Freshness
- **Question**: Does an opened cached list refresh from the network?
- **Decision**: Always: cached rows show at once while a refresh runs on every open (mediator launches its initial refresh).
- **Alternatives**: Skipping the refresh inside a caller-given TTL.
- **Depends on**: D5

### D7 - Refresh failure with cached rows
- **Question**: How does a failed refresh surface while cached items are on screen?
- **Decision**: `PagedColumn` gains an optional `onRefreshError: (Fault?) -> Unit`, fired once per failed refresh while items are present, with the unwrapped fault. Presentation stays app-owned; the sample shows a snackbar.
- **Alternatives**: An SDK-drawn retry banner row; nothing.
- **Depends on**: D6

### D8 - Dependencies and compatibility
- **Question**: Which artifacts, and what does this change break?
- **Decision**: Room 3.0.3 (`androidx.room3`) and sqlite-bundled 2.7.1 as `api` of store:db (Room types appear in its signatures); KSP 2.3.14; a new `com.bksd.convention.room` plugin (KSP for Android and both iOS targets, schema directory, runtime deps) for in-repo modules — external apps configure the Room plugin themselves. `PagedColumn`'s new parameter is source-compatible but changes its binary signature; accepted pre-0.1 because nothing is published yet, and recorded as BREAKING (binary) in the proposal.
- **Alternatives**: Room 2.8.x; an overload to keep the old binary signature.
- **Depends on**: D2, D7

### D9 - Composable parameters are stable
- **Question**: The stability report shows `PagedColumn(items: LazyPagingItems<T>)` (and `PagedContent`, the sample's `ProductsScreen`) and `SnackbarHost(state: SnackbarHostState)` with parameters the Compose compiler cannot prove stable. What is the rule, and how is it fixed and kept?
- **Decision**: Project-wide rule: every parameter of every bksd composable is inferred stable in the Compose compiler report. Own types are made stable at the source (`@Stable`/`@Immutable`, immutable collections). External types not compiled by the Compose compiler may be declared in one shared stability configuration file after checking they meet the contract; external types that the Compose compiler did compile (they carry inferred runtime stability, which the config cannot override) are wrapped in a bksd `@Stable` type instead. Fixes now: `SnackbarHostState` gets `@Stable`; `:paging-ui` introduces `@Stable PagedItems<T>` over `LazyPagingItems` with `Flow<PagingData<T>>.collectAsPagedItems()`, and `PagedColumn`, `pagedItems` and `appendStateItem` take it, so paging-compose becomes an implementation detail of paging-ui. The `cmp.library` and `compose.runtime` conventions apply the (initially empty) config file and always write compiler reports; a new `checkComposeStability` task fails on any composable parameter not reported `stable`, and joins the gates.
- **Apply-time evidence**: with `androidx.paging.compose.LazyPagingItems`, `LazyPagingItems<*>` or `androidx.paging.compose.*` in the config file (passed to the compiler, confirmed in its arguments), the parameter stayed unclassified, while a probe `kotlinx.coroutines.Job` parameter turned `stable` from the same file; paging-compose is Compose-compiled, so its classes take the runtime-stability path. This replaced the original plan (config entry, no wrapper).
- **Alternatives**: A stability-config entry for `LazyPagingItems` (tried; the compiler ignores it for Compose-compiled classes); relying on strong skipping's identity comparison without a stability guarantee; a report reviewed by hand instead of a gate.
- **Depends on**: D7

## Facts

- The Compose compiler report (2026-11-30, all cmp modules) lists every parameter stable except `LazyPagingItems` in `PagedColumn`, `PagedContent`, `ProductsScreen` and `SnackbarHostState` in `SnackbarHost` - source: `composeCompiler` reports via a throwaway init script
- `LazyPagingItems` 3.5.3 backs `itemSnapshotList` and `loadState` with `mutableStateOf` and does not override `equals` - source: paging-compose 3.5.3 sources jar
- The Compose stability config file does not affect classes compiled by the Compose compiler (runtime-inferred stability); it does affect others - source: apply-time probe with `LazyPagingItems` vs `kotlinx.coroutines.Job`, 2026-11-30
- `SnackbarHostState`'s only composition-observed property is the `mutableStateOf`-backed `current` - source: `components/.../SnackbarHostState.kt`

- Room 3 latest stable is 3.0.3 with iosArm64 and iosSimulatorArm64 variants; it depends on androidx.sqlite 2.7.1 - source: dl.google.com androidx.room3 group index and room3-runtime 3.0.3 module metadata (2026-11-30)
- sqlite-bundled latest stable is 2.7.1 - source: dl.google.com androidx.sqlite group index
- Room 3's Builder exposes `setDriver`, `setQueryCoroutineContext`, `addMigrations`, `fallbackToDestructiveMigration(Boolean)`, `build()`; `Room.databaseBuilder(name, factory)` takes a plain path on Android too; `withWriteTransaction` exists - source: javap of room3-runtime-android 3.0.3
- `room3-paging` 3.0.3 exists (Room-backed PagingSource) - source: room3 group index
- KSP latest is 2.3.14; compatibility with Kotlin 2.4.20 is unproven until compiled - source: Maven Central metadata
- The plan names Room 3 and a `room` convention plugin; open item 4 asked whether store-db stays in 0.1 - source: `docs/plan.md`

## Out of scope

- A cursor-API cached pager (needs a remote-keys table)
- TTL-based cache freshness
- Encrypted databases (SQLCipher)
- Multi-process invalidation

## Deferred

- Cursor cached pager - settle before: a consumer with a cursor API needs offline caching
