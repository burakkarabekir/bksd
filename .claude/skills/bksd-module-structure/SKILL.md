---
name: bksd-module-structure
description: Module layout, naming, dependency rules, Gradle convention plugins and the version catalog for the bksd SDK monorepo. Use when adding a module, deciding where code lives, creating or changing a convention plugin, working in build-logic, or adding a dependency.
---

# bksd module structure

`AGENTS.md` has the module list, the naming table and the dependency rules. This skill covers how to build them.

## Layout

- `build-logic/` is an included build with one `convention` project. It reads the same version catalog as the main build.
- Every SDK module is a directory at the repo root, nested for groups: `foundation/`, `store/prefs/`, `navigation-ui/`.
- `sample/composeApp` is a KMP library with the sample's UI and wiring. `sample/androidApp` and `sample/iosApp/` are thin shells that only host it.
- The Android application plugin can't be applied to a Kotlin Multiplatform module with AGP 9. That is why the app shell is a separate module.

## Convention plugins

| Plugin ID | Applies | Use for |
|---|---|---|
| `com.bksd.convention.kmp.library` | AGP KMP library plugin, Kotlin Multiplatform, Android and iOS targets, explicit API, ABI validation, the test stack | Every SDK module |
| `com.bksd.convention.cmp.library` | `kmp.library` plus the Compose compiler and Compose Multiplatform | Modules with composables |
| `com.bksd.convention.serialization` | Serialization plugin and runtime | Modules with `@Serializable` types |
| `com.bksd.convention.room` | KSP and Room 3 | `:store:db` |
| `com.bksd.convention.screenshot` | Roborazzi on the iOS simulator, baselines in `src/screenshots` | UI modules with `*ScreenshotTest` classes |
| `com.bksd.convention.publish` | `maven-publish` with coordinates from the naming rules | Every published module |
| `com.bksd.convention.ktlint`, `.detekt`, `.kover` | The tool, never wired into `check` | Every module |
| `com.bksd.convention.cmp.application`, `.android.application` | App setup | `sample` only |

Rules for plugins:

- A module's `build.gradle.kts` holds only its `plugins` block and its own dependencies. The Android `namespace`, `compileSdk`, `minSdk`, targets and compiler options come from `kmp.library`.
- Derive the namespace and artifact ID from the project path. Never hand-write either in a module.
- A convention plugin doesn't add a library unless every module that applies it needs it. `kmp.library` adds the test stack and nothing else to `commonMain`.
- Read versions and libraries from the catalog inside plugins. No version strings in Kotlin code.
- SDK modules don't declare iOS framework binaries. Only `sample:composeApp` does.

## Adding a module

1. Ask first. New modules need the user's agreement.
2. Create the directory and a `build.gradle.kts` with the convention plugins.
3. Add it to `settings.gradle.kts` and to `:bom`.
4. Add it to the module list and dependency rules in `AGENTS.md` in the same commit.
5. Check its dependencies against the dependency rules in `AGENTS.md`.

## Adding a dependency

1. Check the tech stack table in `AGENTS.md`. If the library isn't there, ask first.
2. Add the version and the library to `gradle/libs.versions.toml`.
3. Use `implementation` unless a public signature exposes a type from the library. Then it must be `api`, and that belongs in the change's design.
4. Put it in `commonMain` when it is multiplatform. Platform engines and drivers go in `androidMain` and `iosMain`.

## Source sets

- Code lives in `commonMain`. Use `expect`/`actual` or an interface with platform implementations only when a platform API is needed, and implement both platforms in the same change.
- Tests live in `commonTest`. Platform-only tests go in `androidHostTest` or `iosTest`.
- No `java.*` in common code.
