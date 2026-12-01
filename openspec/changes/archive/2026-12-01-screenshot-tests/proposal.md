# Proposal

## Why

Visual regressions in the glass bars and controls were only caught by looking at a simulator.

## What Changes

- New test dependency: Roborazzi 1.80.0 (Gradle plugin and `roborazzi-compose-ios`), approved by Burak (D1)
- Convention plugin `com.bksd.convention.screenshot` (D2)
- Screenshot tests and committed baselines in `:components` and `:navigation-ui` (D3)
- `verifyRoborazziIosSimulatorArm64` becomes a gate (D4)
- `version=0.3.0` (D5)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `build-logic`: screenshots are verified against committed baselines. ADDED.

## Impact

- Code: `build-logic`, version catalog, root build, `:components` and `:navigation-ui` build files, new `iosTest` sources and `src/screenshots` images, README.md, CHANGELOG.md, AGENTS.md, `gradle.properties`
- Test-only dependency; no ABI change, nothing new in published POMs
