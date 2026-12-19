# Tasks

## 1. TextField

- [x] 1.1 Read the `bksd-public-api` and `bksd-components` skills; change `TextField` to the signature and internals in design.md, update its KDoc and preview; verify `:components` compiles for Android and iOS with no deprecation warning from `TextField.kt`
- [x] 1.2 Update `ControlsUiTest` (error text, typing reaches the state, changing the state changes the field, placeholder, password masking) and `ControlsScreenshotTest`; verify `:components:iosSimulatorArm64Test` passes and `verifyRoborazziIosSimulatorArm64` passes, recording a baseline again only after comparing the images
- [x] 1.3 Run `:components:updateLegacyAbi`; verify both dumps differ only in the `TextField` line and `checkLegacyAbi` passes

## 2. Sample and docs

- [x] 2.1 Move the sample's Login, Catalog and Realtime screens to `TextFieldState` as in design.md; verify `checkComposeStability` passes and, on the Android emulator and the iOS simulator, typing a name logs in and the Realtime screen sends a typed message and clears the field
- [x] 2.2 Extend the CHANGELOG 0.8.0 entry (breaking change and how to migrate, known limitation removed), update AGENTS.md's 0.8.0 paragraph and the README if it shows `TextField`; verify no document still describes the value-based signature
- [x] 2.3 Run all gates: `:sample:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:sample:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkLegacyAbi`, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck`, `detekt`, `checkBomCoverage`; verify each exits 0
- [x] 2.4 Run `openspec validate text-field-state --strict`; verify it passes

## Workflow follow-up

- Archive the change and commit; pushing and tagging `v0.8.0` are Burak's call.
