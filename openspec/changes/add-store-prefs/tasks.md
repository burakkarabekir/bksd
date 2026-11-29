# Tasks

## 1. Module scaffold

- [x] 1.1 Add catalog entries: `androidx-datastore-preferences-core` (1.3.0) and `okio`, pinned to the okio version `datastore-core-okio:1.3.0` declares in its POM; verify both resolve with `./gradlew :store:prefs:compileAndroidMain` once the module exists
- [x] 1.2 Create `store/prefs/build.gradle.kts` (kmp.library, publish, ktlint, detekt, kover; `api(projects.foundation)`, `api(libs.androidx.datastore.preferences.core)`, `api(libs.okio)`), register `:store:prefs` in `settings.gradle.kts`, add the `:bom` constraint; verify `./gradlew :store:prefs:publishToMavenLocal` produces `com.bksd:bksd-store-prefs`

## 2. Common factory

- [x] 2.1 Implement the common `preferencesStore(path, dispatcherProvider)` per the design: `createWithPath`, corruption handler to empty preferences, scope on the provider's io dispatcher, path-normalized copy-on-write cache, internal test-only cache clear
- [x] 2.2 Write commonTests on temp paths covering: explicit-path creation, cached instance on repeated calls, distinct instances for distinct paths, fresh store serves defaults, round trip across re-creation (via the internal cache clear), corrupted bytes reset to empty preferences and writes work after, and a TestDispatcherProvider-gated read; verify `testAndroidHostTest` and `iosSimulatorArm64Test` pass
- [x] 2.3 Run `updateLegacyAbi` and commit the new dumps with the code

## 3. Platform conveniences

- [x] 3.1 Implement the Android `preferencesStore(context, name, dispatcherProvider)` with the `filesDir/datastore/<name>.preferences_pb` default path, with the path computation in an internal function testable without a real Context
- [x] 3.2 Implement the iOS `preferencesStore(name, dispatcherProvider)` with the Application Support default path, creating the directory when missing
- [x] 3.3 Write the platform tests: an androidHostTest asserting the default-path computation, and an iosTest creating a store by name, writing and reading a value at the expected location; verify both test gates pass
- [x] 3.4 Run `updateLegacyAbi` and commit the updated dumps with the code

## 4. Documentation and integration

- [ ] 4.1 Update AGENTS.md "Current state" for `:store:prefs`; verify it names the new artifact and the deferred items stay accurate
- [ ] 4.2 Run every gate from AGENTS.md (`:sample:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:sample:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkLegacyAbi`) plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-store-prefs`); archiving is part of done.
