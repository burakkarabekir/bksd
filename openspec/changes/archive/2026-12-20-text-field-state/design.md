# Design

## Public API

Changed in `:components` (`com.bksd.components`):

```kotlin
/**
 * Single-line token-styled input. The text lives in [state], which the caller owns: read
 * `state.text`, or change it with `setTextAndPlaceCursorAtEnd` and `clearText`. Error text
 * renders with the error role and is announced with the field.
 *
 * @param password masks the text as the platform does, blocks copy and cut and asks for a
 * password keyboard. A password field is always single-line.
 */
@Composable
public fun TextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorText: String? = null,
    password: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
)
```

Removed: `TextField(value: String, onValueChange: (String) -> Unit, …)` (**BREAKING**, source and binary). No expect/actual. No new dependency: `TextFieldState` reaches consumers through `:design-tokens`' `api(libs.compose.foundation)`.

## Inside the field

- The surrounding `Column`, label, bordered `Box`, placeholder and animated error text stay as they are.
- `password = false`: `BasicTextField(state, modifier, enabled, textStyle, lineLimits, interactionSource, cursorBrush)` with `lineLimits = TextFieldLineLimits.SingleLine` when `singleLine`, else `TextFieldLineLimits.Default`.
- `password = true`: `BasicSecureTextField(state, modifier, enabled, textStyle, interactionSource, cursorBrush)`, leaving `textObfuscationMode` at its default, `TextObfuscationMode.System` (D2).
- The placeholder is shown while `state.text.isEmpty()`.
- The error is attached to the inner field's semantics as before.

## Sample

- `LoginRoot` uses `rememberTextFieldState()` (saved across configuration change and process death, as `rememberSaveable` was) and passes it to `LoginScreen(name: TextFieldState, onLogIn)`.
- `CatalogScreen` remembers two states, one empty and one holding `"secret"` for the password example.
- `RealtimeDemo` owns `url` and `draft` as `TextFieldState`s. The Transform block reads `draft.text` to compute `canSend`; a collector on `snapshotFlow { url.text.toString() }` closes the gate when the URL is edited, which the `UrlChange` action did before. `RealtimeState` loses `url` and `draft` and gains `canSend`; `RealtimeAction` loses `UrlChange` and `DraftChange`. `RealtimeScreen(state, url, draft, onAction, onBack)`.

## Risks

- The screenshot baseline `controls` may shift if the state-based field lays text out differently. Compare before recording again.
- The masked text that UI tests can read may differ from today's six bullets; the test asserts what the secure field reports and that the plain text is not shown.

## As built

- The screenshot baselines pass unchanged.
- The secure field reports the plain text in its semantics, marked as a password (`Password`, `IsPasswordObfuscated = true`), which is how Compose hands passwords to the platform. The password test therefore reads the drawn text from the field's text layout (six bullets) and asserts the password semantics and the absence of copy and cut actions.
- The `bksd-components` skill still says a component "takes a value and an `on...` callback"; it was not edited in this change.
