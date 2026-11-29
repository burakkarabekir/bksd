# Design

## Public API

All declarations are additive. No public expect/actual; platform factories are ordinary androidMain/iosMain functions. AppState types (`StateStore`, `StateStoreKey`, `PersistToDataStore`, `StateStorePreferences`, `SavedStateContainer`, Compose `State`) appear in signatures by decision D1 (used directly), making their artifacts `api`.

### com.bksd.store.prefs — commonMain additions (module :store:prefs)

```kotlin
/**
 * Creates or returns the typed store for [path], reading and writing values
 * with [serializer]. One instance exists per resolved path (shared with the
 * preference-store cache; a path belongs to exactly one store type — first
 * creation wins). Work runs on [dispatcherProvider]'s io dispatcher. A file
 * the serializer cannot read is replaced with the serializer's default value.
 */
public fun <T> dataStore(
    path: Path,
    serializer: OkioSerializer<T>,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<T>
```

### com.bksd.store.prefs — platform additions

```kotlin
// androidMain
/** The default bksd store directory: `filesDir/datastore`. */
public fun defaultDataStoreDirectory(context: Context): Path

// iosMain
/** The default bksd store directory: `Library/Application Support/datastore`, created when missing. */
public fun defaultDataStoreDirectory(): Path
```

The existing `preferencesStore` platform conveniences are refactored onto these (behavior unchanged).

### com.bksd.state — commonMain (new module :state)

```kotlin
/** A consumer's authentication state. Carries non-secret identity only; tokens live in store:secure. */
@Serializable
public sealed interface Session {
    @Serializable
    public data object LoggedOut : Session

    @Serializable
    public data class LoggedIn(public val userId: String) : Session
}

/** The app theme choice. Auto follows the platform setting. */
@Serializable
public enum class ThemeMode { Auto, Light, Dark }

/** Session key, persisted under the contract name "session". Default [Session.LoggedOut]. */
@Serializable
public data object SessionKey : StateStoreKey<Session>(defaultValue = Session.LoggedOut), PersistToDataStore<Session>

/** Theme key, persisted under "theme_mode". Default [ThemeMode.Auto]. */
@Serializable
public data object ThemeModeKey : StateStoreKey<ThemeMode>(defaultValue = ThemeMode.Auto), PersistToDataStore<ThemeMode>

/** BCP-47 locale override, persisted under "locale". Default null (system locale). */
@Serializable
public data object LocaleKey : StateStoreKey<String?>(defaultValue = null), PersistToDataStore<String?>

/** Whether onboarding finished, persisted under "onboarding_completed". Default false. */
@Serializable
public data object OnboardingCompletedKey : StateStoreKey<Boolean>(defaultValue = false), PersistToDataStore<Boolean>

/** A deep link awaiting replay after login, persisted under "pending_deep_link". Default null. */
@Serializable
public data object PendingDeepLinkKey : StateStoreKey<String?>(defaultValue = null), PersistToDataStore<String?>

/**
 * Creates the app's StateStore and starts persisting its PersistToDataStore
 * keys to [dataStore] on [dispatcherProvider]'s io dispatcher within [scope].
 * Persistence stops when [scope] is cancelled. Reads before restoration
 * completes observe the keys' defaults.
 */
public fun appStateStore(
    dataStore: DataStore<StateStorePreferences>,
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): StateStore

/**
 * Produces screen state from [produce] on [dispatcherProvider]'s default
 * dispatcher — never a hardcoded global one. Thin forwarding to AppState's
 * transform; consumers may call transform directly instead.
 */
public fun <R> screenState(
    initialValue: R,
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
    container: SavedStateContainer = SavedStateContainer(),
    produce: @Composable (R) -> R,
): State<R>
```

Each persisted key overrides `name` and `serializer` from `PersistToDataStore` (e.g. `Session.serializer()`, `String.serializer().nullable`); shown once here for brevity.

### com.bksd.state — platform conveniences

```kotlin
// androidMain
/** [appStateStore] on the default file `defaultDataStoreDirectory(context)/statestore.preferences_pb`. */
public fun appStateStore(
    context: Context,
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): StateStore

// iosMain
/** [appStateStore] on the default file `defaultDataStoreDirectory()/statestore.preferences_pb`. */
public fun appStateStore(
    scope: CoroutineScope,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): StateStore
```

## Context

See proposal.md — Why. Built on: `:store:prefs` (typed factory lands here), `:foundation` (DispatcherProvider), and AppState 1.0.0-alpha03, whose verified shapes are recorded in decisions.md — Facts (notably `PersistToDataStore<T> { name, serializer }` and the public `StateStoreSerializer: OkioSerializer<StateStorePreferences>`, both read from the artifact). Constraints: explicit API, committed ABI dumps, no hardcoded dispatchers, serialization via the existing convention.

## Goals / Non-Goals

**Goals:**
- One place defining the shared keys, their defaults and their stored names
- Persistence wired through the store:prefs cache, not a second DataStore path
- Transform usable without violating the dispatcher-injection rule

**Non-Goals:**
- Wrapping or hiding AppState types; listener-based side-effect helpers; value migrations; the M5 modules (decisions: Out of scope)

## Decisions

- **Typed factory reuses the existing per-path cache**, generalized to `DataStore<*>` with an unchecked cast on hit. A path belongs to one store type — the KDoc states first-creation-wins, same rule the cache already has for dispatchers. Alternatives: a second cache per type (duplication) or no cache (reintroduces the multi-instance crash).
- **Typed factory builds on `DataStoreFactory.create` + `OkioStorage`** with an internal `expect val systemFileSystem: FileSystem` (okio exposes `FileSystem.SYSTEM` per platform, not in common). `OkioSerializer` in the signature makes `datastore-core-okio` an `api` dependency of :store:prefs (it was already transitive).
- **`defaultDataStoreDirectory` becomes public** in :store:prefs so :state's conveniences don't duplicate path logic; `preferencesStore` conveniences refactor onto it unchanged.
- **Keys are `data object`s** implementing both `StateStoreKey<T>` and `PersistToDataStore<T>` — the exact pattern the AppState guide shows; sealed `Session` serializes polymorphically through `Session.serializer()`.
- **`appStateStore` launches `syncToDataStore` itself** (`scope.launch(dispatcherProvider.io)`) because the upstream function suspends forever by design; returning the raw `StateStore` honors the used-directly decision.
- **`screenState` forwards to `transform` with `dispatcherProvider.default`** (Transform work is CPU-bound recomposition, matching upstream's `Dispatchers.Default` default). The exact package of `SavedStateContainer` is taken from the artifact at implementation time; it ships with the transform dependency either way.
- **New `compose.runtime` convention** applies kmp.library + the Compose compiler plugin and adds compose-runtime as `commonMainApi` (every module applying it exposes Compose `State`). cmp.library stays the UI-stack convention.

## Risks / Trade-offs

- [Upstream sync hardcodes its dispatchers] → `syncToDataStore` is `listener { ... }` on `Dispatchers.Default` with saves on an internal io dispatcher (read from its sources). The injected provider governs only the hosting coroutine, so persistence tests poll with real time instead of a virtual scheduler; the spec's wiring requirement states the hosting-only guarantee.
- [Upstream sync skips null values on save] → clearing a nullable persisted key (pending deep link, locale) does not persist; recorded as a deferred decision before the M4 navigation design.
- [AppState is alpha; signatures may shift at the next bump] → version pinned; every signature recorded with its source; bumping is its own change (standing rule).
- [All persisted keys serialize into one file on each update] → upstream behavior; keys are small scalars, and the guide's "keep persisted keys lightweight" guidance is met.
- [Unchecked cast on typed-cache hit] → documented one-type-per-path contract; a wrong-type hit fails fast at first read in tests.
- [Session persisted in plain DataStore] → by decision it carries only non-secret identity; tokens stay in store:secure.
- [`screenState` cannot be verified against process death on host tests] → SavedStateContainer round trip is exercised in the sample app at M4; recorded as covered-by-later-milestone.

## Migration Plan

Additive only: one new artifact, additive API on `bksd-store-prefs` (ABI dumps regenerate), a new convention plugin. First release of the persisted file — no value migrations.
