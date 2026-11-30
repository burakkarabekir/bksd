# Design

## Catalog

```toml
room3 = "3.0.3"
androidx-sqlite = "2.7.1"
ksp = "2.3.14"

room3-runtime = { module = "androidx.room3:room3-runtime", version.ref = "room3" }
room3-compiler = { module = "androidx.room3:room3-compiler", version.ref = "room3" }
room3-paging = { module = "androidx.room3:room3-paging", version.ref = "room3" }
androidx-sqlite-bundled = { module = "androidx.sqlite:sqlite-bundled", version.ref = "androidx-sqlite" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
room3 = { id = "androidx.room3", version.ref = "room3" }
convention-room = { id = "com.bksd.convention.room" }
```

Both plugins load once in the root `build.gradle.kts` (`apply false`), like the others.

## Convention plugin `com.bksd.convention.room`

`RoomConventionPlugin` applies `com.google.devtools.ksp` and `androidx.room3`, sets the Room extension's schema directory to `$projectDir/schemas`, adds `commonMainImplementation(room3-runtime)` and `commonMainImplementation(sqlite-bundled)`, and adds `room3-compiler` to `kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`. A `bksdRoom { processTests = true }`-style switch is not added; modules needing a test database add the test KSP configurations themselves (store:db only). The exact Room extension name and the KSP configuration names under AGP's KMP library plugin are confirmed in task 1.1 before anything else is built on them.

## `:store:db`

Path `store/db/`, package `com.bksd.store.db`, artifact `bksd-store-db`. Conventions: kmp.library, room, publish, ktlint, detekt, kover. `api(projects.foundation)`, `api(room3-runtime)`, `api(sqlite-bundled)` (overriding the plugin's implementation scope: Room types are in the public signatures).

```kotlin
public inline fun <reified T : RoomDatabase> roomDatabaseBuilder(
    path: String,
    noinline factory: (() -> T)? = null,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): RoomDatabase.Builder<T> =
    Room.databaseBuilder<T>(name = path, factory = factory)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(dispatcherProvider.io)

// androidMain
public inline fun <reified T : RoomDatabase> roomDatabaseBuilder(
    context: Context,
    name: String,
    noinline factory: (() -> T)? = null,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): RoomDatabase.Builder<T>   // path = context.applicationContext.getDatabasePath(name).absolutePath

// iosMain
public inline fun <reified T : RoomDatabase> roomDatabaseBuilder(
    name: String,
    noinline factory: (() -> T)? = null,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): RoomDatabase.Builder<T>   // path = "$defaultDatabaseDirectory/$name"

// iosMain
public val defaultDatabaseDirectory: String   // NSApplicationSupportDirectory, created if missing
```

`defaultDatabaseDirectory` is iOS-only public API; Android paths come from `Context`, so there is no `expect`. If `Room.databaseBuilder`'s common signature differs from the javap'd Android form (`name`, nullable `factory`), the wrapper adapts in task 1.2; the public signature above stays. Inline+reified is required because Room's own builder is reified; the ABI dump records it.

No destructive fallback call anywhere (D4). KDoc on the builder says: build once, hold the instance (DI or a singleton), add migrations before `build()`.

## Compose stability (D9)

- `build-logic/convention/compose-stability.conf`: shared Compose stability configuration, initially empty. Only for external classes not compiled by the Compose compiler (those with runtime-inferred stability ignore it — see D9 evidence).
- `configureComposeStability()` (used by `cmp.library`, hence `cmp.application`, and by `compose.runtime`) sets `stabilityConfigurationFiles` and writes `reportsDestination`/`metricsDestination` to `build/compose_reports`.
- `checkComposeStability` (`group = "verification"`) depends on `compileAndroidMain` and reads `*-composables.txt`. It checks **restartable** composables only (value-returning composables such as `collectAsPagedItems` are never skipped, so their parameter stability is moot) and fails listing `Composable(param: Type)` for every parameter whose first token is not `stable` (`unused` lines skipped). When the task is requested, `compileAndroidMain` runs non-incrementally into a cleared reports directory: incremental compiles leave stale or partial reports, which would make the gate lie. Running `./gradlew checkComposeStability` covers every Compose module.
- `SnackbarHostState` gains `@Stable`.
- `:paging-ui` gains `@Stable class PagedItems<T : Any>` (internal constructor over `LazyPagingItems`; `itemCount`, `loadState`, `get`, `peek`, `refresh`, `retry`) and `Flow<PagingData<T>>.collectAsPagedItems(context)`. `PagedColumn`, `pagedItems`, `appendStateItem` take `PagedItems`; paging-compose moves from `api` to `implementation`.
- AGENTS.md: the gate list gains `checkComposeStability`; the Compose rules gain "every restartable composable's parameters are inferred stable; fix own types at the source; Compose-compiled external types get a bksd `@Stable` wrapper; other external types go in `compose-stability.conf` after checking the contract". The `bksd-components` skill's stable-parameters line points at the gate.

## `cachedOffsetPager` in `:paging`

```kotlin
public fun <T : Any> cachedOffsetPager(
    pageSize: Int,
    fetch: suspend (offset: Int, limit: Int) -> Outcome<OffsetPage<T>, Fault>,
    cachedCount: suspend () -> Int,
    writePage: suspend (items: List<T>, replaceAll: Boolean) -> Unit,
    cachedPagingSource: () -> PagingSource<Int, T>,
): Flow<PagingData<T>>
```

`@OptIn(ExperimentalPagingApi::class)` internally: `Pager(pagingConfig(pageSize), remoteMediator = OffsetRemoteMediator(...), pagingSourceFactory = cachedPagingSource).flow`.

`internal class OffsetRemoteMediator<T : Any>(fetch, cachedCount, writePage) : RemoteMediator<Int, T>`:

| LoadType | Behaviour |
|---|---|
| `initialize()` | `LAUNCH_INITIAL_REFRESH` (D6) |
| REFRESH | `fetch(0, state.config.initialLoadSize)`; success → `writePage(items, replaceAll = true)` |
| PREPEND | `MediatorResult.Success(endOfPaginationReached = true)` |
| APPEND | `offset = cachedCount()`; `fetch(offset, state.config.pageSize)`; success → `writePage(items, false)` |
| failure | `MediatorResult.Error(FaultException(fault))`; no write (cache kept) |

End of pagination reuses the offset rule (extracted to an internal `isLastPage(offset, items, limit, total)` shared with `OffsetPagingSource`). KDoc states the caller contract: `T` is the cached row type (map DTOs and assign order positions inside `fetch`), `writePage(replaceAll = true)` must clear and insert in one transaction, and `cachedPagingSource` must invalidate on writes (a Room `PagingSource` from `room3-paging` does).

## `PagedColumn.onRefreshError`

New trailing-before-content parameter `onRefreshError: ((Fault?) -> Unit)? = null`. In `PagedContent`'s caller: `val refresh = items.loadState.refresh`; `LaunchedEffect(refresh) { if (refresh is LoadState.Error && items.itemCount > 0) onRefreshError?.invoke(refresh.faultOrNull()) }` — keyed on the LoadState instance so one failure fires once. ABI dump regenerated; the binary break is declared in the proposal.

## Sample

- composeApp applies `convention.room`, adds `projects.storeDb`, `room3-paging`.
- `ProductEntity(@PrimaryKey id, title, description, position)`; `ProductsDao`: `pagingSource()` ordered by position, `count()`, `@Transaction replaceAll(items)` (delete + insert), `insertAll(items)`; `ProductsDatabase` with `@ConstructedBy` (expect object per Room KMP) and exported schema `sample/composeApp/schemas/`.
- `ProductsSource.kt` switches to `cachedOffsetPager`, mapping DTOs to entities with `position = offset + index`.
- Platform glue: composeApp `androidMain` holds `initSampleDatabase(context)` (called from `MainActivity.onCreate`) and `iosMain` builds from `roomDatabaseBuilder(name)`; common code reads one `sampleDatabase()` accessor. The HttpClient and database stay app-lifetime singletons in that glue, not per-screen.
- `ProductsRoot` owns a `SnackbarHostState` and passes `onRefreshError` showing "Showing saved products — refresh failed"; `ProductsScreen` gains the snackbar host parameter.

## Testing

Android host tests run on the desktop JVM, where the Android build of sqlite-bundled has no native library for the host OS, so Room integration tests cannot run there. Room-backed tests are named `*DeviceTest`; the kmp.library host filter excludes them alongside `*UiTest`, and they run on the iOS-simulator gate. The Android database path is verified on the emulator through the sample (as M3 did).

- `:store:db` `*DeviceTest` (commonTest, test `@Database` with KSP on `kspIosSimulatorArm64Test`/`kspIosArm64Test`, and `kspAndroidHostTest` so the host compile still succeeds): round trip across rebuild on a temp path; missing migration fails and keeps rows; queries run on an injected dispatcher (a recording dispatcher wrapping a real one).
- `:paging` commonTest drives `OffsetRemoteMediator.load` directly with a fake in-memory cache and `PagingState`: refresh replaces, append uses cached count, end rule, failure keeps cache and carries the fault, prepend ends, initialize launches refresh. Host + iOS.
- Stability gate: run once with a deliberately unstable throwaway composable to see it fail with the composable and parameter named, then remove it; afterwards `checkComposeStability` passes on every cmp module.
- `:paging-ui` `PagedColumnUiTest`: onRefreshError fires once with the fault while items stay; not fired when the list is empty (the full-screen error shows instead).

## Risks

- **KSP 2.3.14 with Kotlin 2.4.20** is unproven: task 1.1 compiles a minimal Room database first. Fallback: the newest KSP that works, recorded in the catalog with the reason.
- **KSP on KMP test source sets** under AGP's KMP library plugin: if `kspIosSimulatorArm64Test` cannot be wired, store:db's device tests move into the sample-adjacent path (a test-only database compiled in `sample/composeApp`'s test set) and the design is amended.

## Apply-time refinements (store:db API)

- `Room.databaseBuilder(name, factory)` is not in Room's common metadata (Android and native declare it separately), so `roomDatabaseBuilder(path, factory, dispatcherProvider)` is an `expect inline` with Android and iOS `actual`s; both apply the shared `@PublishedApi internal withStoreDefaults` (bundled driver + io context).
- `factory` is required (`() -> T`, the generated `…Constructor::initialize`): Room's common builder demands it, and it keeps Android reflection-free too.
- The iOS name overload would clash with the common path function (same signature), so iOS offers `databasePath(name): String` (Application Support, created if missing) instead of a builder overload and instead of a public `defaultDatabaseDirectory`. Android keeps `roomDatabaseBuilder(context, name, factory, dispatcherProvider)`.

## Apply-time findings (sample and paging-ui)

- Room 3 DAOs need `@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)` (from `room3-paging`) to return `PagingSource`; without it KSP rejects the non-suspend DAO function on iOS.
- The sample separates `ProductDto` (network), `ProductEntity` (Room) and `Product` (UI), mapping at the pager boundary. App-lifetime objects live in a `@Stable SampleDependencies` created once per platform entry point (`SampleApplication` on Android, a lazy top-level value on iOS) and passed explicitly into `App(dependencies)`; no service locator. Metro stays deferred to the first change that assembles a real graph (navigation + state wiring in M4).
- On-device verification found a paging-ui bug: with no items loaded, an in-flight mediator append rendered a LazyColumn holding only the append footer, so key-based scroll tracking anchored on it and scrolled to index ~51 when 60 items arrived. Fixed by showing the full-screen loading view for any non-error, not-ended empty state and by emitting no append footer while no items are loaded; covered by a regression UI test that fails without the fix.
