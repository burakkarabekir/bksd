# Decisions: add-state

Confirmed with Burak on 2026-11-29.

## Summary

`:state` ships the five shared StateStore keys (all persisted), an `appStateStore` wiring factory over AppState 1.0.0-alpha03 used directly, and a `screenState` helper that injects `DispatcherProvider` into Transform. `:store:prefs` gains the deferred typed `dataStore(path, serializer)` factory. A new lean `compose.runtime` convention plugin carries the Compose compiler without UI dependencies. The plan is amended: monetization, permissions and notifications become core modules in a new M5; BOM/0.1 moves to M6.

## Decisions

### D1 - Scope and use case
- **Question**: What does this change cover and which sample flow needs it?
- **Decision**: Shared keys, persistence wiring and the screen-state helper. M1's acceptance criterion — theme mode persists across restarts on both platforms — is the driving use case. AppState is used directly; every signature was read from the alpha03 artifact or reference, never from memory.
- **Alternatives**: Wrapping AppState behind bksd types (rejected by the standing plan decision).
- **Depends on**: -

### D2 - New core modules and milestones
- **Question**: Where do the user's new core modules (monetization, permissions, notifications) land?
- **Decision**: A new M5 ships `:permissions`, `:notifications`, `:monetization` before 0.1, each as its own OpenSpec change with its own interview; BOM/docs/0.1 tag becomes M6. docs/plan.md and AGENTS.md are amended in this change.
- **Alternatives**: Post-0.1 (0.2); deciding per module later.
- **Depends on**: -

### D3 - Keys and persistence
- **Question**: Which keys exist, what are their types and defaults, and which persist?
- **Decision**: Five keys in `com.bksd.state`, all persisted through statestore-datastore: `Session` (sealed `LoggedOut` / `LoggedIn(userId: String)`, default LoggedOut; non-secret identity only — tokens stay in `:store:secure`), `ThemeMode` enum `Auto`/`Light`/`Dark` (default Auto), locale `String?` BCP-47 (null = system), onboarding completed `Boolean` (false), pending deep link `String?` (null).
- **Alternatives**: Session in-memory only; `System` naming for the theme default; nullable-userId session.
- **Why**: The user wants the session restored on relaunch when it exists; Auto matches their product wording.
- **Depends on**: D1

### D4 - Stored names
- **Question**: Under which names are values stored (a contract: renaming loses data)?
- **Decision**: `session`, `theme_mode`, `locale`, `onboarding_completed`, `pending_deep_link`.
- **Alternatives**: camelCase names.
- **Depends on**: D3

### D5 - Typed DataStore factory in store:prefs
- **Question**: How is the `DataStore<StateStorePreferences>` created, given `syncToDataStore` needs the typed store (the deferred question from add-store-prefs)?
- **Decision**: `:store:prefs` gains `dataStore(path, serializer: OkioSerializer<T>, dispatcherProvider)` with the same per-path instance cache; corruption resets to the serializer's default value. `:state` feeds it AppState's public `StateStoreSerializer`.
- **Alternatives**: AppState's `syncToDataStore(path, scope)` overload (library-owned DataStore, bypasses the cache and the "instances come from store:prefs" rule); `:state` calling DataStoreFactory itself.
- **Depends on**: D1

### D6 - Wiring surface
- **Question**: What does `:state` expose for wiring?
- **Decision**: Public key objects plus `appStateStore(dataStore, scope, dispatcherProvider)`: creates the `StateStore`, launches `syncToDataStore` on the provider's io dispatcher in the caller's scope, returns the raw `StateStore`. Platform conveniences compute the default path like `preferencesStore` (Android takes `Context`, iOS only a scope). Reads before restore completes observe defaults.
- **Alternatives**: Keys only; a wrapper class hiding StateStore.
- **Depends on**: D5

### D7 - Screen-state helper
- **Question**: Does `:state` ship a helper over Transform?
- **Decision**: Yes, a thin `screenState(initialValue, scope, dispatcherProvider, container, produce)` forwarding to `transform` with the provider's default dispatcher, because `transform` hardcodes `Dispatchers.Default`, which bksd code must not. Consumers may still call `transform` directly.
- **Alternatives**: No helper.
- **Depends on**: D1

### D8 - compose.runtime convention
- **Question**: `:state` needs the Compose compiler (Compose `State` in signatures, `@Composable` parameter) but no UI — which convention applies?
- **Decision**: A new convention plugin `com.bksd.convention.compose.runtime`: kmp.library plus the Compose compiler plugin and compose-runtime only.
- **Alternatives**: Applying `cmp.library` (drags foundation/ui/resources/tooling into every consumer).
- **Depends on**: D7

### D9 - Dependencies and testing
- **Question**: Which dependencies, at which scope, and what ships for testers?
- **Decision**: `api`: `androidx.appstate.statestore:statestore`, `statestore-datastore`, `androidx.appstate.transform:transform` (their types appear in signatures), and `:store:prefs`; `@Serializable` keys via the existing serialization convention; `transform-testing` in commonTest only. No `-testing` artifact: StateStore is in-memory and directly usable in tests.
- **Alternatives**: implementation scope (impossible — types are public); a state-testing artifact.
- **Depends on**: D6, D7

### D10 - Compatibility
- **Question**: Does any published signature change or disappear?
- **Decision**: No. `bksd-state` is new; `bksd-store-prefs` gains the typed factory additively.
- **Alternatives**: -
- **Depends on**: D5

## Facts

- `StateStore()` is a plain constructor; reads return Compose `State<T>` via `getState`, writes via `setState`/`updateState` - source: developer.android.com reference, StateStore class page (alpha03)
- `StateStoreKey<T>(defaultValue, autoClearKey = null, shouldClearState = ...)` is `@Serializable open class`; values must be `@Serializable` - source: StateStoreKey reference page (alpha03)
- `interface PersistToDataStore<T> { val name: String; val serializer: KSerializer<T> }` - source: javap of statestore-datastore-android-1.0.0-alpha03.aar (the docs don't show the generic shape)
- `suspend fun StateStore.syncToDataStore(dataStore: DataStore<StateStorePreferences>)` is common; the `(path, scope)` overload is non-web; `StateStoreSerializer` is a public `OkioSerializer<StateStorePreferences>` singleton - source: javap of the same artifact + reference pages
- `syncToDataStore` suspends indefinitely (restore + keep saving); all persisted keys of one store serialize into one file per update - source: AppState guide
- `transform(initialValue, scope, container, dispatcher = Dispatchers.Default, onUpdate: @Composable (R) -> R): State<R>`; `suspend fun listener(dispatcher, onUpdate)`; modules calling them need the Compose compiler - source: transform reference + guide (alpha03)
- `transformTest { ... }` with `TransformTestScope` (testDispatcher, backgroundScope, advance()) ships in `androidx.appstate.transform:transform-testing` - source: AppState guide
- statestore, statestore-datastore and transform publish iosArm64/iosSimulatorArm64 at 1.0.0-alpha03, and M0 verified they resolve and compile with Kotlin 2.4.20/CMP 1.12.1 - source: dl.google.com group indexes; M0 step 7
- AppState alpha03 released 2026-11-18 - source: androidx release notes

## Out of scope

- The monetization, permissions and notifications modules themselves (each gets its own change in M5)
- Any Transform `listener`-based side-effect helpers
- Migration of stored values (first release of the file)
- A state-testing artifact

## Deferred

- Exact API shape of :permissions, :notifications, :monetization - settle before: each module's own proposal (M5)
- Whether `screenState` also needs a `listener` counterpart - settle before: the M4 navigation design (first real side-effect consumer)
- Clearing a nullable persisted key: upstream syncToDataStore skips null values on save (found in its sources during apply), so setting pending_deep_link or locale back to null does not persist the clear - settle before: the M4 navigation design (deep-link replay must clear the stored link; options: sentinel value, non-null wrapper type, or an upstream fix by then)
