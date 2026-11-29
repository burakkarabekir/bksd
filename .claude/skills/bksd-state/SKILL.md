---
name: bksd-state
description: App state in bksd with AndroidX AppState - StateStore keys for shared state, DataStore persistence, and Transform for producing screen state without a UI. Use when adding or reading a StateStore key, persisting state, writing the logic that produces a screen's state, or testing it.
---

# bksd state (AndroidX AppState)

AppState is a group of Jetpack libraries that takes Compose `State` beyond the UI layer. bksd uses two of them:

- **StateStore** (`androidx.appstate.statestore`): a type-safe container for shared app state, addressed with `StateStoreKey`. `statestore-datastore` persists keys to DataStore.
- **Transform** (`androidx.appstate.transform`): runs a `@Composable` block without a UI to combine sources into `State`. Its entry points are `transform` (produces state) and `listener` (observes state). `transform-testing` provides `transformTest`.

## The library is alpha: look it up first

AppState is at 1.0.0-alpha and its API changes between releases. Before writing code against it:

1. Read the pinned version in `gradle/libs.versions.toml`.
2. Read the guide at https://developer.android.com/topic/libraries/architecture/appstate and the API reference for that version.
3. Use the signatures you read. Never write an AppState signature from memory, and never copy one from this skill.

Record the version you read in the change's `decisions.md` under Facts. Bump the AppState version only in a change made for that purpose.

## Where state lives

| Kind | Home | Example |
|---|---|---|
| Shared across screens or app components | A StateStore key in `:state` | session, theme mode, locale |
| Must survive process death and restarts | A StateStore key persisted through `statestore-datastore` | onboarding completed, pending deep link |
| One screen's state | A Transform block next to the screen | list items plus loading and error flags |
| One composable's UI detail | `remember` / `rememberSaveable` in the composable | scroll position, text field focus |
| Secrets | `:store:secure`, never StateStore | refresh token |

## StateStore keys

- A key is defined once, in `:state` or in the module that owns the concept. Never define the same key in two places.
- A persisted key's value type is `@Serializable`, and the key carries the name it is stored under. A stored name is a contract: renaming it loses the user's data. Changing a stored type needs a migration and a design.
- Give every key a default that is correct for a fresh install.
- The DataStore instance comes from `:store:prefs`. Don't create a second one for the same file.
- Write to a key from one place per concern. For example, only the auth flow writes the session.

## Screen state with Transform

- A screen has an immutable state class, and one Transform block that produces it from its inputs: StateStore keys, `Flow`s from `network`, `paging` or `store`, and user input.
- Keep the block free of side effects. Work that reacts to state goes through the listener API or a coroutine launched from a clear owner.
- The composable that renders the screen takes the state and callbacks. It doesn't reach into StateStore itself.
- A module that calls `transform` or `listener` must apply the Compose compiler plugin, even if it has no UI. That is why `network`, `store:*` and `paging` don't use them, and expose `Flow` instead.

## Tests

- Test Transform blocks with `transform-testing`. Feed inputs, assert the produced states.
- Test persistence against a DataStore on a temporary file: write, recreate the store, read.
- Use fakes for anything that does I/O.
