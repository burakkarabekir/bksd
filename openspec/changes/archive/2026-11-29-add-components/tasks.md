# Tasks

## 1. Module scaffold

- [x] 1.1 Add catalog entries: `compose-materialRipple` (org.jetbrains.compose.material:material-ripple) and `kotlinx-collections-immutable`; verify they resolve once the module exists
- [x] 1.2 Create `components/build.gradle.kts` (cmp.library, publish, ktlint, detekt, kover; api designTokens + collections-immutable, implementation ripple, commonTest compose-uiTest), register `:components` in `settings.gradle.kts` and `:bom`; verify `./gradlew :components:publishToMavenLocal` produces `com.bksd:bksd-components`

## 2. Controls

- [x] 2.1 Implement Button, TextField, SegmentedControl, SettingsRow and ListItem per the design signatures, each in its own file with its private same-file @Preview, reading only tokens, with ripple feedback and 48dp targets
- [x] 2.2 Write UiTests covering the control scenarios: loading/disabled buttons block clicks, error text renders with error tokens and password masks, segmented selection callback, settings-row and list-item clicks; verify `iosSimulatorArm64Test` passes
- [x] 2.3 Run `updateLegacyAbi` and commit the dumps with the code

## 3. Containers and feedback

- [x] 3.1 Implement Card, TopBar, Screen scaffold, SheetSurface and AlertDialog per the design, previews in-file
- [x] 3.2 Implement LoadingView, EmptyView, ErrorView, SuccessView over a shared internal message layout, and Snackbar + SnackbarHostState + SnackbarHost with motion-token animations
- [x] 3.3 Add the module's string resources (retry, skip, next, done, accept, decline, close) and wire the nullable label defaults
- [x] 3.4 Write UiTests: dialog confirm/dismiss, error-view action, snackbar show/replace/action-dismiss and auto-dismiss, scaffold slot placement; verify `iosSimulatorArm64Test` passes
- [x] 3.5 Run `updateLegacyAbi` and commit the dumps with the code

## 4. Templates

- [x] 4.1 Implement OnboardingPage/OnboardingScreen (pager, indicator, skip/next/done) and SplashScreen per the design
- [x] 4.2 Implement ConsentPage/ConsentScreen with rememberSaveable visited tracking gating accept
- [x] 4.3 Write UiTests: onboarding done fires past the last page, skip fires, consent accept stays disabled until all pages visited then enables, decline fires; verify `iosSimulatorArm64Test` passes
- [x] 4.4 Run `updateLegacyAbi` and commit the dumps with the code

## 5. Sample catalog and conventions

- [x] 5.1 Add `sampleThemeA` and `sampleThemeB` throwaway themes and `CatalogRoot`/`CatalogScreen` in `:sample:composeApp` rendering every component with theme + light/dark SegmentedControl switching; `App()` shows the catalog
- [x] 5.2 Update `.claude/skills/bksd-components/SKILL.md`: same-file previews and the Root+Screen skeleton
- [x] 5.3 Verify M2 visually: build the sample on Android and link the iOS framework; the catalog renders under both themes in light and dark

## 6. Documentation and integration

- [x] 6.1 Update AGENTS.md "Current state" for `:components` and M2
- [x] 6.2 Run every gate from AGENTS.md plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-components`); archiving is part of done.
