# Decisions: text-field-state

Confirmed with Burak on 2026-12-20.

## Summary

`components`' `TextField` moves from the value-based `BasicTextField`, which Compose 1.13 deprecates, to the state-based one. Its public signature changes with it: `TextField(state: TextFieldState, …)` replaces `TextField(value, onValueChange, …)`. Password mode uses `BasicSecureTextField` with the platform's masking. The change is part of 0.8.0, which is committed but not tagged.

## Decisions

### D1 - Public signature
- **Question**: The recommended `BasicTextField` overload takes a `TextFieldState`. What should bksd's public `TextField` take?
- **Decision**: State only. `TextField(state: TextFieldState, modifier, label, placeholder, errorText, password, enabled, singleLine)` replaces the value/onValueChange function. In an MVI screen the `TextFieldState` lives in the state holder beside the immutable state, and the Transform block reads `state.text`.
- **Alternatives**: Both overloads, the value one bridging to an internal state; keep the value signature and bridge inside.
- **Why**: One way to use it and no hidden copying between a string and a state (as recommended).
- **Depends on**: -

### D2 - Password masking
- **Question**: Today every character is always a bullet. How should the state-based field mask typing?
- **Decision**: Follow the platform: `BasicSecureTextField` with `TextObfuscationMode.System`. On Android the last typed character shows briefly when the device's "Show passwords" setting is on; on iOS Compose 1.13 hides everything. The secure field also blocks copy and cut and asks for a password keyboard.
- **Alternatives**: Always hidden (as today); reveal the last typed character on both platforms.
- **Why**: Compose's default (as recommended).
- **Depends on**: D1

### D3 - Version
- **Question**: The change breaks callers, and 0.8.0 is committed but not tagged or pushed. Which version carries it?
- **Decision**: 0.8.0. Its CHANGELOG entry is extended; the change goes in as a new commit and the existing commit is not rewritten.
- **Alternatives**: 0.9.0; 0.8.1.
- **Why**: Apps already migrate for `compileSdk` 37.1 and AppState in 0.8.0, so they migrate once (as recommended).
- **Depends on**: D1

## Facts

- Compose Multiplatform 1.13.0 deprecates `BasicTextField(value: String, onValueChange, …)` and `VisualTransformation`; the build of `:components` warns on both - source: `:components:compileKotlinIosSimulatorArm64` output, 2026-12-20
- The state-based `BasicTextField(state, modifier, enabled, readOnly, inputTransformation, textStyle, keyboardOptions, onKeyboardAction, lineLimits, onTextLayout, interactionSource, cursorBrush, outputTransformation, decorator, scrollState)` and `BasicSecureTextField(state, …, textObfuscationMode = TextObfuscationMode.System, textObfuscationCharacter = '\u2022', …)` are stable API; `TextFieldState` is `@Stable` and `rememberTextFieldState` saves it - source: `foundation-1.13.0-sources.jar`, `commonMain/androidx/compose/foundation/text/`
- `BasicSecureTextField` is always single-line - source: same, KDoc of `scrollState`
- On iOS the platform's reveal setting is hard-coded off (`SplitVisibilitySettings(touch = false, physical = false)`, CMP-8484), so `System` behaves as `Hidden` there - source: `skikoMain/androidx/compose/foundation/text/BasicSecureTextField.skiko.kt`
- `:components` has `api(projects.designTokens)` and `:design-tokens` has `api(libs.compose.foundation)`, so `TextFieldState` is already on the compile classpath of every consumer; no dependency changes - source: `components/build.gradle.kts`, `design-tokens/build.gradle.kts`
- Callers today: `ControlsUiTest` (2), `ControlsScreenshotTest` (2), the preview in `TextField.kt` (2), and the sample's `LoginScreen` (1), `CatalogScreen` (2) and `RealtimeScreen` (2) - source: `grep "TextField("`
- The spec's "Text field states" requirement says "with hoisted value/onValueChange state" - source: `openspec/specs/components/spec.md`

## Out of scope

- New parameters (keyboard options, input or output transformations, line limits beyond `singleLine`, read-only, a reveal toggle).
- A value/onValueChange overload or any bridge between a string and a `TextFieldState`.
- Changing how the field looks.

## Deferred

None.
