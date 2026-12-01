# Decisions: screenshot-tests

The last part of 0.3.0. On 2026-12-01 Burak was asked "Add Roborazzi as a test dependency for screenshot tests?" and answered "Yes, add it". The details were decided by Claude under the standing mandate.

## Summary

The glass bars and the controls are rendered in tests and compared with images committed to the repository, in light and dark. A visual change now fails a gate and shows a side-by-side diff, where before it was caught only by looking at the simulator. With this, 0.3.0 is complete and the version becomes 0.3.0.

## Decisions

### D1 - Where the screenshots are taken
- **Question**: Roborazzi runs on Android through Robolectric and, experimentally, on Compose Multiplatform iOS.
- **Decision**: The iOS simulator test target, through `roborazzi-compose-ios` 1.80.0. bksd's Compose UI tests already run only there, so nothing else is added: no Robolectric, no change to the Android host tests.
- **Alternatives**: Android host tests with Robolectric (a second new dependency, resources enabled in every host test, and Robolectric's own renderer where the kit's blur does not run).
- **Depends on**: -

### D2 - Wiring
- **Question**: How do modules opt in?
- **Decision**: A convention plugin `com.bksd.convention.screenshot` applies the Roborazzi Gradle plugin, adds the iOS test dependency, and sets the baseline directory to `src/screenshots` in the module. Applied to `:components` and `:navigation-ui`.
- **Alternatives**: Applying Roborazzi in each module's build file (repeats the same three settings).
- **Depends on**: D1

### D3 - What is covered
- **Question**: Which screens?
- **Decision**: `:components`: controls (buttons, segmented control, text fields, list item, card) in light and dark; a glass surface over content; the large-title top bar in light and dark. `:navigation-ui`: the floating tab bar with accessory and trailing action in light and dark. Static frames only; loading indicators and transitions are left out because they never settle.
- **Alternatives**: Capturing every preview (many images, most of them duplicates of these).
- **Depends on**: -

### D4 - Gate
- **Question**: Is verification a gate?
- **Decision**: Yes: `verifyRoborazziIosSimulatorArm64` joins the gates. A deliberate visual change re-records with `recordRoborazziIosSimulatorArm64` and commits the new images.
- **Depends on**: D2

### D5 - Version
- **Question**: Shared elements and list crossfades are already in; is this 0.3.0?
- **Decision**: Yes. `version=0.3.0`, CHANGELOG dated 2026-12-01. Additive against 0.2.x. Tagging and pushing stay Burak's call.
- **Depends on**: -

## Facts

- Roborazzi 1.80.0 is the latest release - source: Maven Central `maven-metadata.xml`, read 2026-12-01
- Recording and verifying work with Kotlin 2.4.20 and Compose Multiplatform 1.12.1 on the iPhone simulator; unchanged baselines verify clean, and a swapped baseline fails with an assertion and writes `_actual` and `_compare` images under `build/outputs/roborazzi` - source: runs on 2026-12-01
- iOS support is marked experimental upstream; file names must be given explicitly - source: Roborazzi README
- The Roborazzi plugin prints an advisory about `isIncludeAndroidResources` for the Android host test on configuration; it does not apply because no screenshot runs there - source: build output

## Out of scope

- Android screenshots
- Screenshots of the sample app
