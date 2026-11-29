---
name: bksd-testing
description: How to test bksd libraries - unit tests in commonTest, integration tests with Ktor MockEngine and temporary storage, Compose UI tests with runComposeUiTest, fakes, coroutine and time control, and shipped testing artifacts. Use when writing or changing any test, adding a fake, or deciding what level a test belongs at.
---

# bksd testing

## Levels, cheapest first

| Level | What it covers | Real | Faked |
|---|---|---|---|
| Unit | Pure logic: mappers, matchers, the Navigator, Transform blocks, token math | The unit | Every collaborator |
| Integration | A module's public API across its internal boundary | Ktor client, serialization, DataStore, Room | The network (`MockEngine`), the file location (temporary) |
| UI | Components and the navigation host | The composables | Data sources and the Navigator |

Pick the cheapest level that can observe the behavior.

## Where tests live

- `commonTest` of the module under test, same package as the code.
- Platform-only behavior, such as Keystore or Keychain, goes in `androidHostTest`, `androidDeviceTest` or `iosTest`.
- UI test classes end in `UiTest`. The Android host run leaves them out, so they run on the iOS simulator.
- A test is done when it is green on Android host and iOS simulator.

## Rules

- Fakes, not mocks. No MockK or Mockito.
- A fake is a small working implementation with in-memory state and, where useful, a way to make the next call fail. It lives in the module's test sources, or in its `-testing` artifact when consumers need it too.
- Test through the public API. A test that needs an `internal` declaration is a sign the unit is too large, or the test is at the wrong level.
- One behavior per test. Name tests for the behavior: `back from the start route of a tab selects the start tab`.
- Write down the ways the code could break before writing tests, then write one test per distinct way: boundaries, empty input, duplicate calls, wrong order, cancellation, restoring after process death.
- No sleeping and no real time. Use `runTest` with the test dispatcher and a fake clock. Inject dispatchers. Never use `Dispatchers.IO` or `Dispatchers.Main` directly in code under test.
- Test `Flow`s with Turbine. Assert every emission you expect, then that nothing else arrives.
- Assertions use AssertK.

## Network

- Use Ktor `MockEngine`. Handlers return JSON built from fixtures that match the real payload shape.
- Cover success, each mapped error status, a malformed body, a timeout and no connection.
- No test talks to a running server.

## Storage

- DataStore and Room run against a temporary file or an in-memory database created per test.
- For persisted state, test the round trip across a recreated store, not only the in-memory value.

## Navigation

- Unit tests drive the Navigator and assert on the back stacks.
- Every route has a serialization round-trip test that runs on iOS, because unregistered routes only fail there.
- Every deep-link pattern has a test for a match, a non-match and a malformed URI.

## UI

- Use `runComposeUiTest`. Find nodes by text, content description or test tag, in that order of preference.
- Wrap content in a test theme so tokens resolve.
- Assert what a user can observe: what is displayed, what is enabled, what a click causes.

## Before committing

Run the gates from `AGENTS.md`. If a change touches `build-logic/`, also run its tests.
