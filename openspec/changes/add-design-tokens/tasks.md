# Tasks

## 1. Module scaffold

- [x] 1.1 Add catalog entries `compose-animationCore` (org.jetbrains.compose.animation:animation-core) and `compose-uiTest` (org.jetbrains.compose.ui:ui-test); verify they resolve once the module exists
- [x] 1.2 Create `design-tokens/build.gradle.kts` (cmp.library, publish, ktlint, detekt, kover; api on compose runtime/ui/foundation/animation-core; compose-uiTest in commonTest), register `:design-tokens` in `settings.gradle.kts` and `:bom`; verify `./gradlew :design-tokens:publishToMavenLocal` produces `com.bksd:bksd-design-tokens` with no Material artifact in its resolved dependencies

## 2. Token contract

- [x] 2.1 Add the token classes (`ColorTokens`, `TypographyTokens`, `SpacingTokens`, `ShapeTokens`, `MotionTokens`, `DesignTokens`, `Theme`) per the design signatures
- [x] 2.2 Add `baselineTheme` with the plain grayscale-plus-accent values, complete for light and dark
- [x] 2.3 Write commonTests pinning the contract: the spacing 4dp grid values, motion duration defaults, and baseline completeness/distinctness of light vs dark; verify `testAndroidHostTest` and `iosSimulatorArm64Test` pass
- [x] 2.4 Run `updateLegacyAbi` and commit the new dumps with the code

## 3. Provision and access

- [x] 3.1 Implement the per-group static CompositionLocals, `ProvideTheme(theme, useDark, content)` and the `Tokens` accessor object per the design
- [x] 3.2 Write `ThemeProvisionUiTest` with `runComposeUiTest`: dark flag selects the dark set, light the light set, reads reflect a custom provided theme, and reads without a provider equal the baseline light set; verify it runs on `iosSimulatorArm64Test` and is excluded from the host run
- [x] 3.3 Run `updateLegacyAbi` and commit the updated dumps with the code

## 4. Documentation and integration

- [ ] 4.1 Update AGENTS.md "Current state" for `:design-tokens`
- [ ] 4.2 Run every gate from AGENTS.md plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-design-tokens`); archiving is part of done.
