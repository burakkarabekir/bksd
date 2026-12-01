# Design

`ScreenshotConventionPlugin` applies `io.github.takahirom.roborazzi`, sets `roborazzi.outputDir` to `src/screenshots` and adds `roborazzi-compose-ios` to `iosTestImplementation`. The plugin is on build-logic's compile classpath and loaded once in the root build with `apply false`, like the other plugins.

Tests live in `src/iosTest` as `*ScreenshotTest` classes. Each one sets content inside `ProvideTheme(baselineTheme, useDark)`, waits for idle and calls `onRoot().captureRoboImage(this, filePath = "<name>.png")`. Outside the record and verify tasks the capture does nothing, so the plain `iosSimulatorArm64Test` gate still runs them as ordinary tests. Comparison images go to `build/outputs/roborazzi` and are not committed.
