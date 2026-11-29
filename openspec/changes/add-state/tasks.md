# Tasks

## 1. Build logic and catalog

- [x] 1.1 Add the `compose.runtime` convention plugin (kmp.library + Compose compiler + compose-runtime as commonMainApi), register it in `build-logic` and the catalog plugin list; verify `./gradlew help` compiles build-logic
- [x] 1.2 Add catalog entries: `appstate = "1.0.0-alpha03"` with `androidx-appstate-statestore`, `androidx-appstate-statestore-datastore`, `androidx-appstate-transform`, `androidx-appstate-transform-testing`, plus `androidx-datastore-core-okio`; verify they resolve

## 2. Typed store in store:prefs

- [x] 2.1 Generalize the instance cache to `DataStore<*>` and implement `dataStore(path, serializer, dispatcherProvider)` via `DataStoreFactory.create` + `OkioStorage` with corruption reset to the serializer default and an internal expect/actual `systemFileSystem`
- [x] 2.2 Make `defaultDataStoreDirectory` public per platform and refactor the `preferencesStore` conveniences onto it, behavior unchanged
- [x] 2.3 Write commonTests with a small test `OkioSerializer`: typed round trip, one instance per path, corruption resets to the serializer default; verify `testAndroidHostTest` and `iosSimulatorArm64Test` pass (existing prefs tests stay green)
- [x] 2.4 Run `updateLegacyAbi` for :store:prefs and commit the updated dumps with the code

## 3. State module: keys and wiring

- [x] 3.1 Create the `:state` module (compose.runtime, serialization, publish, ktlint, detekt, kover conventions; api on store:prefs, statestore, statestore-datastore, transform), register it in `settings.gradle.kts` and `:bom`; verify `./gradlew :state:publishToMavenLocal` produces `com.bksd:bksd-state`
- [x] 3.2 Add `Session`, `ThemeMode` and the five key objects with their contract names and serializers per the design
- [x] 3.3 Implement `appStateStore(dataStore, scope, dispatcherProvider)` plus the Android (`Context`) and iOS platform conveniences on `statestore.preferences_pb` in the default store directory
- [x] 3.4 Write commonTests: fresh-install defaults for all five keys, write-updates-observer, theme and logged-in-session round trip across rewiring on the same file (cancel the wiring scope, rewire, read), defaults observed before a gated restore completes (TestDispatcherProvider), and a serialization round trip for every key value type; verify both test gates pass
- [x] 3.5 Run `updateLegacyAbi` for :state and commit the dumps with the code

## 4. Screen-state helper

- [ ] 4.1 Implement `screenState(...)` forwarding to transform with `dispatcherProvider.default`
- [ ] 4.2 Write transformTest-based commonTests: produced state follows an observable input, and updates compute only when the test dispatcher runs; verify both test gates pass
- [ ] 4.3 Run `updateLegacyAbi` and commit the updated dumps with the code

## 5. Documentation and integration

- [ ] 5.1 Amend docs/plan.md: add `:permissions`, `:notifications`, `:monetization` to the module map as planned core modules, insert them as the new M5 and renumber BOM/docs/0.1 to M6; note the AppState facts source
- [ ] 5.2 Update AGENTS.md: module list (`:state` implemented; the three planned M5 modules), tech-stack/state rows if touched, and "Current state" including the M1 criterion being met by the sample at the next sample change
- [ ] 5.3 Run every gate from AGENTS.md plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-state`); archiving is part of done.
- M1's acceptance criterion (theme persists across restarts, observed in the running sample) is demonstrated when the sample app wires :state — schedule a small sample change if M2 doesn't cover it.
