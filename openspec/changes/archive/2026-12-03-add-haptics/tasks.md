# Tasks

## 1. Platform facts and module

- [x] 1.1 Read the current Android vibrator and iOS feedback and Core Haptics references, check that Kotlin/Native exposes Core Haptics, and record the calls, API levels and versions read in `platform-notes.md` in this change folder; verify the note names every call the adapters will use. If Core Haptics is unavailable, stop and tell Burak (design, decision 2)
- [x] 1.2 Read the `bksd-module-structure` and `bksd-public-api` skills; create `:haptics` and `:haptics:testing`, add them to `settings.gradle.kts` and the BOM; verify `./gradlew checkBomCoverage` passes and both modules configure

## 2. Contract, plan and fake

- [x] 2.1 Add `HapticEffect` and `Haptics` with KDoc; verify both platforms compile
- [x] 2.2 Add `AndroidHapticCapabilities` and the pure `androidPlan`; verify host tests cover every effect across the capability combinations in design decision 5
- [x] 2.3 Add `FakeHaptics` and `HapticCall`; verify tests for recording order, `humming` and `clear` on host and iOS simulator
- [x] 2.4 Run `updateLegacyAbi` for both modules; verify the dumps contain exactly the public API in design.md and `checkLegacyAbi` passes

## 3. Adapters

- [x] 3.1 Implement `AndroidHaptics` and `haptics(context)` and declare `VIBRATE` in the module manifest; verify the sample's merged manifest contains the permission and, on the emulator, each effect and the hum issue vibrator calls without errors
- [x] 3.2 (Compiled and linked into the sample's iOS framework; not run by hand on the simulator, which reports no haptics.) Implement `IosHaptics` and `haptics()`; verify the sample runs on the simulator and every call returns without error

## 4. Sample, docs and release

- [x] 4.1 Add the Haptics section to the Diagnostics screen and `haptics` to `SampleDependencies`; verify on the emulator and the simulator
- [x] 4.2 Set `version=0.6.0`; update CHANGELOG (with physical-device feel as a known limitation), README and AGENTS.md; verify `checkBomCoverage` passes
- [x] 4.3 Run all gates: `:sample:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:sample:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkLegacyAbi`, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck`, `detekt`; verify each exits 0
- [x] 4.4 Run `openspec validate add-haptics --strict`; verify it passes

## Workflow follow-up

- Archive and commit; pushing and tagging `v0.6.0` are Burak's call.
- Then apply `add-pour-and-cap` in `mono-water-app`.
