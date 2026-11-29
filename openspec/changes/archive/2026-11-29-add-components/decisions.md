# Decisions: add-components

Confirmed with Burak on 2026-11-29.

## Summary

`:components` ships the full 0.1 token-only UI set in one change: controls (Button, TextField, SegmentedControl, SettingsRow, ListItem), containers (Card, TopBar, Screen scaffold, SheetSurface, AlertDialog), feedback (LoadingView, EmptyView/ErrorView/SuccessView, Snackbar with a simple host), and screen templates with standard behaviors (SplashScreen, OnboardingScreen, multi-page ConsentScreen). Built on compose-foundation plus material-ripple only. The change also delivers the sample's two throwaway themes and the catalog screen, closing M2.

## Decisions

### D1 - Inventory and single change
- **Question**: Which components ship in 0.1, and in how many changes?
- **Decision**: One change with the full inventory above. The user widened the plan's row (buttons, fields, sheets, states) with dialogs, snackbar, scaffold, card, segmented control, settings row, top bar, and the splash/onboarding/consent templates as core 0.1 surface.
- **Alternatives**: Splitting templates into a follow-up change; the plan's minimal row.
- **Depends on**: -

### D2 - Rendering base
- **Question**: What does the module build on?
- **Decision**: compose-foundation primitives with the material-ripple artifact for press feedback only. No Material components or MaterialTheme anywhere in the graph.
- **Alternatives**: Pure foundation (custom indication); wrapping Material 3 composables.
- **Depends on**: D1

### D3 - Variants and status views
- **Question**: How are visual variants and the message views modeled?
- **Decision**: Variants are parameters (ButtonStyle Primary/Secondary/Ghost). The message views are separate composables — LoadingView, EmptyView, ErrorView, SuccessView — chosen on SOLID grounds the user delegated: one responsibility per view, new kinds arrive without touching frozen signatures, a shared internal layout keeps them consistent.
- **Alternatives**: One StatusView(kind) enum function; separate button functions.
- **Depends on**: D1

### D4 - Templates with standard behaviors
- **Question**: How interactive are the templates?
- **Decision**: OnboardingScreen: pager, page indicator, skip/next/done callbacks. ConsentScreen: multi-page consent/terms, accept enabled only after every page was visited, accept/decline callbacks. SplashScreen: logo/title slots, no timing logic (the app decides when to leave).
- **Alternatives**: Dumb layout shells.
- **Why**: The user asked for templates as core features; "contract screen" means a consent/terms screen with multi-page support.
- **Depends on**: D1

### D5 - Snackbar scope
- **Question**: How big is the snackbar API?
- **Decision**: A Snackbar visual plus a simple host state: one message at a time, auto-dismiss, optional action. Display duration is a parameter (default 4 seconds) — display time is not a motion-token concern; transitions read motion tokens.
- **Alternatives**: Material-style queueing host with result callbacks.
- **Depends on**: D1

### D6 - Naming and API shape
- **Question**: Naming and signature conventions?
- **Decision**: Plain names (Button, TextField, AlertDialog) — the package `com.bksd.components` is the namespace. Signatures follow the components skill: required parameters first, `modifier: Modifier = Modifier` as first optional, hoisted state, slots over parameter lists, `enabled`/`loading` as parameters.
- **Alternatives**: Role-prefixed names to avoid import collisions with Material in mixed apps.
- **Depends on**: D1

### D7 - Preview convention
- **Question**: The user's global rule (preview in the same file as each composable) conflicts with the components skill (separate *Preview.kt). Which governs?
- **Decision**: Same file: every composable file carries its own private @Preview. The skill text is updated in this change.
- **Alternatives**: Separate Preview.kt files.
- **Depends on**: -

### D7b - Root + Screen skeleton
- **Question**: Which two-layer composable skeleton does bksd standardize on (added mid-interview by the user, after the summary)?
- **Decision**: `XxxRoot` + `XxxScreen`, the Lumen convention: Root is stateful (wires StateStore/screenState), carries no preview; Screen is stateless (state + callbacks in) and carries the @Preview. Components' templates are the stateless Screen layer; the sample's catalog gets `CatalogRoot` + `CatalogScreen`. Every composable lives in its own file named after it.
- **Alternatives**: Screen + Content naming.
- **Depends on**: D7

### D8 - Strings and accessibility
- **Question**: Where do library-shown strings live, and which a11y rules bind?
- **Decision**: Defaults the library shows (retry, skip, next, done, accept, decline, close) ship as Compose Multiplatform resources in the module and are overridable through parameters. A11y per skill: 48dp minimum touch targets, no state by color alone, system font scale respected.
- **Alternatives**: Hardcoded English strings.
- **Depends on**: D1

### D9 - Verification and the catalog
- **Question**: How is the change verified and does it close M2?
- **Decision**: Every public composable gets at least one `*UiTest` via runComposeUiTest (iOS-simulator gate). The change also adds two throwaway themes to the sample and a catalog screen rendering every component, switchable between the two themes and light/dark via SegmentedControl — M2's acceptance criterion.
- **Alternatives**: A separate sample change for the catalog.
- **Depends on**: D1

### D10 - Dependencies and compatibility
- **Question**: Scopes and compatibility?
- **Decision**: `api(projects.designTokens)` (token types in signatures); material-ripple implementation-scoped; compose foundation/ui via the cmp.library convention; kotlinx-collections-immutable as `api` because the components skill's performance rule requires immutable collections in public list signatures. Purely additive; `bksd-components` is new.
- **Alternatives**: api-scoped ripple (leaks an implementation detail).
- **Depends on**: D2

## Facts

- The components skill fixes the API shape rules, token-only rule, string-resource rule and a11y rules this change follows - source: `.claude/skills/bksd-components/SKILL.md`
- M2 is done when the sample catalog renders every component under two themes - source: `docs/plan.md` section 11
- `androidx.compose.ui.window.Dialog` is available in common code in Compose Multiplatform - source: CMP ui artifact (common API)
- material-ripple is published as org.jetbrains.compose.material:material-ripple for KMP - source: Maven Central compose artifacts
- The dependency rule allows components → design-tokens only among bksd modules - source: `AGENTS.md` dependency rules

## Out of scope

- Paging load-state rows (M3 `:paging-ui`)
- Overlay/route hosting, scrims and sheet presentation logic (M4 `:navigation-ui`)
- Multiline text areas, pickers, menus
- A queueing snackbar host

## Deferred

- Sheet drag/expand gestures - settle before: the M4 navigation-ui design (hosting owns gestures)
- Whether templates grow theming presets - settle before: 0.1 tag
