# Proposal

## Why

M3's last module. Every bksd app that keeps structured local data repeats the same Room 3 wiring (driver, dispatcher, platform file paths, migration safety), and paged lists that must work offline need network-to-database mediation that Paging only offers as an experimental abstract class. The sample's dummyjson list becomes the consumer: it caches products in Room, so store:db ships with a real use (settles plan open item 4).

## What Changes

- New module `:store:db`, published as `com.bksd:bksd-store-db`:
  - `roomDatabaseBuilder<T>(path, factory?, dispatcherProvider)` in common code returning Room's `RoomDatabase.Builder<T>` preconfigured with the bundled SQLite driver and the provider's io context (D2, D3)
  - Android (`Context` + name) and iOS (name) conveniences plus public `defaultDatabaseDirectory` (D2)
  - No destructive fallback by default; schema export on via the convention plugin (D4)
- New convention plugin `com.bksd.convention.room`: KSP + Room 3 Gradle plugin, room3-compiler for Android and both iOS targets, schema directory (D8)
- `:paging` gains `cachedOffsetPager(pageSize, fetch, cachedCount, writePage, cachedPagingSource)` over an internal RemoteMediator that refreshes on every open (D5, D6)
- `:paging-ui` `PagedColumn` gains optional `onRefreshError: (Fault?) -> Unit`, fired when a refresh fails while items are on screen (D7). **BREAKING** (binary only): the function's JVM/klib signature changes; source-compatible; nothing is published yet (D8)
- Compose stability rule (D9): `SnackbarHostState` becomes `@Stable`; `:paging-ui` wraps `LazyPagingItems` in its own `@Stable PagedItems<T>` (`collectAsPagedItems()`), which `PagedColumn` and the list helpers now take — **BREAKING** (source and binary) for paging-ui callers, nothing published yet; paging-compose becomes an implementation dependency; the Compose conventions write compiler reports and a new `checkComposeStability` gate fails on any restartable composable parameter not inferred stable
- Catalog: room3 3.0.3, sqlite-bundled 2.7.1, KSP 2.3.14 (D8)
- Sample: the product list pages from a Room cache filled from dummyjson, works offline, and shows a snackbar when a refresh fails over cached rows (D1)

## Capabilities

### New Capabilities
- `build-logic`: shared build rules — the composable-stability gate and Room code generation (the M0 build setup predates OpenSpec and gains its first requirements here).

### Modified Capabilities
- `store`: adds database builder creation, driver and dispatch defaults, platform paths, and migration safety.
- `paging`: adds the cached offset pager.
- `paging-ui`: adds refresh-failure reporting with items present. All deltas are ADDED.

## Impact

- Code: new `store/db/` module, `build-logic` (room plugin, stability config and check), `components/` (SnackbarHostState), `paging/`, `paging-ui/`, `settings.gradle.kts`, `:bom`, catalog, sample (Android + iOS glue), AGENTS.md, docs/plan.md (open item 4)
- Published artifacts: `bksd-store-db` (new), `bksd-paging` (additive), `bksd-paging-ui` (binary-changed `PagedColumn`), `bksd-components` (annotation only), `bksd-bom`
- Gates: `checkComposeStability` joins the AGENTS.md gate list
- Dependencies: androidx.room3 runtime 3.0.3 (api), androidx.sqlite bundled 2.7.1 (api), `:foundation` (api); KSP + room3-compiler at build time for Room consumers
- Consumers: the sample's cached product list
