# Proposal

## Why

M2 closes when the sample catalog renders every component under two themes, and every later screen (auth, lists, settings, onboarding, consent) is built from these parts. Nothing renders token-styled UI today, and the user has declared the templates (splash, onboarding, multi-page consent) core 0.1 surface alongside the controls.

## What Changes

- New module `:components`, published as `com.bksd:bksd-components`, token-only on compose-foundation + material-ripple (D2):
  - controls: `Button` (style/enabled/loading), `TextField` (label/placeholder/error/password), `SegmentedControl`, `SettingsRow`, `ListItem` (D1, D3)
  - containers: `Card`, `TopBar`, `Screen` scaffold, `SheetSurface` (visual only), `AlertDialog` (D1)
  - feedback: `LoadingView`, `EmptyView`, `ErrorView`, `SuccessView` (separate composables, D3), `Snackbar` + simple one-at-a-time host (D5)
  - templates with standard behaviors: `SplashScreen`, `OnboardingScreen` (pager/indicator/skip-next-done), `ConsentScreen` (multi-page, accept after all pages visited) (D4)
  - library strings as overridable CMP resources; a11y per the components skill (D8)
- Conventions codified: previews live in each composable's own file (D7); the `XxxRoot`+`XxxScreen` skeleton becomes the project standard (D7b); the components skill text is updated accordingly
- Sample: two throwaway themes and the `CatalogRoot`/`CatalogScreen` rendering every component with theme and light/dark switching — **M2's acceptance** (D9)
- Catalog gains material-ripple (implementation) (D10)

No **BREAKING** changes: `bksd-components` is a new artifact (D10).

## Capabilities

### New Capabilities
- `components`: the token-only UI kit — what each component does, its states, its accessibility guarantees, and the screen templates' behaviors.

### Modified Capabilities

None.

## Impact

- Code: new `components/` module, sample composeApp (themes + catalog), `settings.gradle.kts`, `:bom`, catalog, `.claude/skills/bksd-components/SKILL.md` (preview + skeleton conventions), AGENTS.md
- Published artifacts: `bksd-components` (new), `bksd-bom`
- Dependencies: `:design-tokens` (api), org.jetbrains.compose.material:material-ripple (implementation), compose-uiTest (commonTest)
- Consumers: the sample catalog now; `:paging-ui` (M3) and `:navigation-ui` (M4) build on these
