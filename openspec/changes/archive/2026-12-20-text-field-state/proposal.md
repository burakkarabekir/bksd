# Proposal

## Why

Compose Multiplatform 1.13 deprecates the value-based `BasicTextField` and `VisualTransformation` that `components`' `TextField` is built on. The recommended field holds its text in a `TextFieldState`, which removes the round trip through the caller on every key press and the lost-keystroke problems that come with it.

Use case: the sample's Login, Catalog and Realtime screens, which all use `TextField`.

## What Changes

- **BREAKING** `TextField(value, onValueChange, …)` is replaced by `TextField(state: TextFieldState, …)`. The other parameters keep their names, order and defaults.
- Password mode is built on `BasicSecureTextField` with the platform's masking: copy and cut are blocked, a password keyboard is requested, and on Android the last typed character may show briefly if the device setting allows it. A password field is always single-line.
- The sample's three screens hold `TextFieldState`s; the Realtime screen's state holder owns them and its `UrlChange` and `DraftChange` actions go away.
- CHANGELOG (0.8.0 entry), README and AGENTS.md updated; ABI dumps of `:components` regenerated. The version stays 0.8.0.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `components`: the "Text field states" requirement names a hoisted `TextFieldState` instead of value/onValueChange, and says what password mode does.

## Impact

- `components/src/commonMain/kotlin/com/bksd/components/TextField.kt`, `ControlsUiTest`, `ControlsScreenshotTest`, `components/api/` dumps.
- `sample/composeApp`: `LoginRoot`, `LoginScreen`, `CatalogScreen`, `RealtimeDemo`, `RealtimeState`, `RealtimeAction`, `RealtimeRoot`, `RealtimeScreen`.
- `CHANGELOG.md`, `AGENTS.md`.
- No new dependency. Apps that call `TextField` must change those calls.
