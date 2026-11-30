# Design

## Public API (`com.bksd.state`)

```kotlin
public class PersistedState internal constructor(internal val values: Map<String, String>) // equals/hashCode by values
public object PersistedStateSerializer : OkioSerializer<PersistedState>        // JSON object name → JSON value; empty file → empty
public interface PersistedKey<T> { public val name: String; public val serializer: KSerializer<T> }

public fun appStateStore(dataStore: DataStore<PersistedState>, scope: CoroutineScope, dispatcherProvider: DispatcherProvider = DispatcherProvider()): StateStore
public fun appStateDataStore(context: Context, …): DataStore<PersistedState>   // androidMain
public fun appStateDataStore(…): DataStore<PersistedState>                     // iosMain
public suspend fun StateStore.awaitRestored()   // see apply-time findings
```

`SessionKey`, `ThemeModeKey`, `LocaleKey`, `OnboardingCompletedKey`, `PendingDeepLinkKey` implement `StateStoreKey<T>` + `PersistedKey<T>` (names and serializers unchanged).

## Sync (internal `StateSync`)

Launched by `appStateStore` on `dispatcherProvider.io` in `scope`:

1. `val persisted = dataStore.data.first()`.
2. For each shared key: `val state = store.getState(key)`; if `persisted` has the key's name **and** the state still holds the key's default, decode and `setState`. Corrupt values are skipped (the key keeps its default) rather than failing the whole restore.
3. For each shared key, `launch { snapshotFlow { state.value }.drop(1-if-equal…) }`: concretely, collect `snapshotFlow { state.value }`, skip values equal to what the file holds (tracked per key as `lastWritten`, seeded from `persisted`), and on each new value `dataStore.updateData { it.with(name, json) }`, then update `lastWritten`. Because the flow's first emission happens after step 2, a value captured before restore is never written unless it differs from the file — which is exactly the early-write case D1 keeps.
4. Writes run in `scope`; cancelling `scope` stops sync.

## File compatibility

`PersistedStateSerializer.readFrom` parses `Json.decodeFromString<Map<String, String>>`; `writeTo` writes `Json.encodeToString(map)` — byte-compatible with files AppState wrote, so existing installs (and the sample on the emulator) keep their state. Parse failure → `CorruptionException` → store:prefs' corruption handler resets to empty state (existing behaviour).

## Testing

- Existing `AppStateStoreTest` and `StateKeysTest` move to the new types.
- New: wiring on a file with non-default values leaves the file byte-identical after restoration; an early `setState` before restoration wins in memory and on disk; corrupt single value is skipped.
- Emulator: repeat the process-death cycle (≥10 runs) and confirm `theme_mode` and `onboarding_completed` never reset.

## Apply-time findings

- **Duplicate `State` objects**: AppState's `getState` creates a key's state lazily with `getOrPut` on a snapshot map, so two threads touching a key first (the sync on io, `awaitRestored` on the caller) could each create their own `MutableState`; the waiter then observed an object nobody wrote. `appStateStore` now creates every shared key's state eagerly on the caller's thread before any concurrent access. This race (reliable on iOS, rare on the JVM) is the likely cause of the earlier cross-test "restore never lands" hangs as well.
- **Restoration signal**: `awaitRestored` no longer observes snapshots. `appStateStore` stores a `CompletableDeferred` under an internal `RestorationKey`; the sync completes it after restoring (in `finally`, so a failed read still releases waiters with defaults). The function became `StateStore.awaitRestored()` — the DataStore parameter is gone (it was only added in add-navigation-ui, not yet archived or published). A store not created by `appStateStore` returns at once.
- **Apply notifications**: the sync's write-on-change collector observes state with `snapshotFlow`, which needs `Snapshot.sendApplyNotifications()`; AppState's listener used to start a global loop for that. `:state` now starts its own idempotent loop (`ApplyNotifications`) so off-UI writes persist without a Compose UI running.
- **Isolation**: each key's writer runs under `supervisorScope`, and decoding treats any failure as "skip this key", so one bad key never stops the others.
- Results: `:state` host suite 6/6 and iOS suite 3/3 consecutive clean runs; emulator: the AppState-written file was read after upgrade with no state lost, and 12 process-death cycles kept `theme_mode` and `onboarding_completed` intact (previously 2 resets in a handful of cycles).
