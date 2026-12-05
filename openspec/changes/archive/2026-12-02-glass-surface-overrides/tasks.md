# Tasks

## 1. GlassSurface

- [x] 1.1 Read the `bksd-public-api` and `bksd-components` skills; add the `glass` parameter and KDoc to `GlassSurface` as in design.md; verify `:components` and `:navigation-ui` compile for Android and iOS with no caller changed
- [x] 1.2 Add a preview of an overridden surface in `GlassSurface.kt`; verify it renders beside the default one
- [x] 1.3 Tests in `GlassUiTest`: a surface given its own tint is filled with it, and a default surface beside it keeps the theme's; verify `iosSimulatorArm64Test` passes
- [x] 1.4 Add one screenshot frame with an overridden surface to `ControlsScreenshotTest`, record it, and verify `verifyRoborazziIosSimulatorArm64` passes on a second run with the existing baselines unchanged
- [x] 1.5 Run `:components:updateLegacyAbi`; verify both dumps differ only in the `GlassSurface` line and `checkLegacyAbi` passes

## 2. Sample, docs and version

- [x] 2.1 Show a default and an overridden glass surface in the sample catalog; verify on the Android emulator and the iOS simulator
- [x] 2.2 Set `version=0.5.1`; add the CHANGELOG entry (binary change noted), the README sentence and the AGENTS.md state note; verify `checkBomCoverage` passes
- [x] 2.3 Run all gates: `:sample:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:sample:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkLegacyAbi`, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck`, `detekt`; verify each exits 0
- [x] 2.4 Run `openspec validate glass-surface-overrides --strict`; verify it passes

## Workflow follow-up

- Archive the change and commit; pushing and tagging `v0.5.1` are Burak's call.
- Then apply `add-app-shell` in `mono-water-app`.
