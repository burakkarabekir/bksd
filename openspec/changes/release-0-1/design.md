# Design

## BOM coverage check

Root `build.gradle.kts` registers `checkBomCoverage` (group `verification`): at configuration it collects `subprojects` that have the `maven-publish` plugin applied (the publish convention applies it) excluding `:bom`, and reads the `:bom` project's `api` constraints' project paths; the task action fails listing paths present in the first set but not the second. Inputs are captured as plain string sets so the task is configuration-cache compatible.

## Consumer proof

`<scratchpad>/bksd-consumer/`: Gradle wrapper copied from the repo; `settings.gradle.kts` with `pluginManagement { google(); mavenCentral(); gradlePluginPortal() }` and `dependencyResolutionManagement { mavenLocal(); google(); mavenCentral() }`; a `:shared` KMP module (AGP KMP library plugin, Compose Multiplatform + compiler plugins, the repo's versions) with `commonMain` depending on `implementation(project.dependencies.platform("com.bksd:bksd-bom:0.1.0"))` and version-less `com.bksd:bksd-*` coordinates. Sources use `Outcome`, `httpClient`, `appStateStore`, `routeRegistry`, `PagedColumn`, `rememberPermissionState`, `LocalNotification`, `Entitlements`. Gate: `:shared:compileAndroidMain` and `:shared:compileKotlinIosSimulatorArm64` succeed.

## Docs

README sections: overview; modules table (artifact, purpose, platforms); getting started (repositories, BOM, dependencies); usage by area (foundation, storage, state, design system, networking & paging, navigation, permissions, notifications, monetization) with code taken from the shipped APIs; platform setup (Android manifest, iOS Info.plist, deep links, notification handling, permissions declarations); verification status and known limitations; development (gates, OpenSpec). CHANGELOG `0.1.0 — 2026-11-30`.
