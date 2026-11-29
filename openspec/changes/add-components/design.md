# Design

## Public API

All additive, in `com.bksd.components` (module :components), pure commonMain, one composable per file with its private @Preview in the same file (D7). KDoc shown once per group; every public declaration gets it. Token types come from `com.bksd.design.tokens` (api).

### Controls

```kotlin
public enum class ButtonStyle { Primary, Secondary, Ghost }

/** Action button. Ignores clicks while disabled or loading; loading replaces the label with an indicator. */
@Composable
public fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
)

@Composable
public fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorText: String? = null,
    password: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
)

@Composable
public fun SegmentedControl(
    options: ImmutableList<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
)

@Composable
public fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
)

@Composable
public fun ListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
)
```

### Containers

```kotlin
@Composable
public fun Card(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
)

@Composable
public fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
)

/** Screen scaffold: top bar, content, snackbar host; paints the background role. */
@Composable
public fun Screen(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
)

/** Token-styled sheet visual (shape, surface, drag handle). Hosting and gestures arrive with navigation-ui. */
@Composable
public fun SheetSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
)

@Composable
public fun AlertDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = null,
)
```

### Feedback

```kotlin
@Composable
public fun LoadingView(modifier: Modifier = Modifier)

/** EmptyView, ErrorView and SuccessView share this parameter shape (separate files/composables, D3). */
@Composable
public fun ErrorView(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
)

/** Shows one message at a time; a new message replaces the current one. Not thread-safe across threads. */
public class SnackbarHostState {
    public fun show(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null)
    public fun dismiss()
}

@Composable
public fun SnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
    displayMillis: Int = 4_000,
)
```

### Templates

```kotlin
@Immutable
public class OnboardingPage(
    public val title: String,
    public val description: String,
    public val illustration: (@Composable () -> Unit)? = null,
)

@Composable
public fun OnboardingScreen(
    pages: ImmutableList<OnboardingPage>,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    onSkip: (() -> Unit)? = null,
    skipLabel: String? = null,
    nextLabel: String? = null,
    doneLabel: String? = null,
)

@Immutable
public class ConsentPage(
    public val title: String,
    public val body: String,
)

/** Multi-page consent; accept enables only after every page was visited. */
@Composable
public fun ConsentScreen(
    pages: ImmutableList<ConsentPage>,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
    acceptLabel: String? = null,
    declineLabel: String? = null,
)

@Composable
public fun SplashScreen(
    modifier: Modifier = Modifier,
    logo: (@Composable () -> Unit)? = null,
    title: String? = null,
)
```

Nullable `*Label` parameters default to the module's resource strings when null (D8). `ImmutableList` is kotlinx.collections.immutable — see Decisions.

## Context

See proposal.md — Why, and the delta spec for behavior. Constraints: the components skill's API/a11y/string rules (with the preview rule amended per D7), the token-only rule against the design-tokens contract, Root+Screen skeleton (D7b) for the sample catalog.

## Goals / Non-Goals

**Goals:**
- Every sample-flow screen expressible from these parts without raw values
- Templates that make the M4/M5 flows (onboarding, consent) one call each

**Non-Goals:**
- Paging rows, sheet gestures/hosting, pickers, menus, queueing snackbars (decisions: Out of scope)

## Decisions

- **Stable collections**: public list parameters use `kotlinx.collections.immutable.ImmutableList` per the skill's performance rule; the library (kotlinx-collections-immutable) becomes an `api` dependency — the one new third-party artifact, pinned in the catalog.
- **Ripple via material-ripple only** (`implementation`): `ripple()` supplies press feedback through `LocalIndication`-style usage inside components; no Material components or theme.
- **Dialog on `androidx.compose.ui.window.Dialog`** (common in CMP); the scrim color comes from the scrim token.
- **Pager**: foundation's `HorizontalPager` drives OnboardingScreen and ConsentScreen; visited-page tracking is `rememberSaveable` state inside ConsentScreen. ConsentScreen also shows a Next button until the last page (found during apply: swipe-only paging is inaccessible and untestable deterministically); Accept appears on the last page, still gated on all pages visited.
- **SnackbarHostState is snapshot-backed** (`mutableStateOf` current message); `show` replaces, auto-dismiss via `LaunchedEffect(current)` with `displayMillis`; enter/exit animation uses motion tokens.
- **Loading button indicator** is a small token-colored circular arc drawn with foundation Canvas; no Material progress indicator.
- **Skill update**: `.claude/skills/bksd-components/SKILL.md` preview section changes to same-file previews and documents the Root+Screen skeleton (D7, D7b).
- **Catalog**: `CatalogRoot` (holds selected theme/dark state) + `CatalogScreen` (stateless, renders every component section) in `:sample:composeApp`, with `sampleThemeA`/`sampleThemeB` as the two throwaway themes.

## Risks / Trade-offs

- [17 public composables freeze a wide surface] → the user chose the wide 0.1 deliberately; pre-0.1 breaking changes stay allowed and marked.
- [Custom-drawn controls (segmented, progress arc, sheet handle) risk platform polish gaps] → UiTests pin behavior; visual polish iterates before 0.1 under the catalog.
- [kotlinx-collections-immutable in signatures couples consumers to it] → standard KMP practice for stable lists; recorded as the dependency's reason.
- [ConsentScreen visited tracking across process death] → rememberSaveable keeps it; full process-death verification lands with the sample flows.

## Migration Plan

Additive only: one new artifact plus sample-app code. No external consumers yet.
