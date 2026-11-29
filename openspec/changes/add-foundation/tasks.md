# Tasks

## 1. Result and error model

- [x] 1.1 Add the `kotlinx-coroutines-core` library entry to `gradle/libs.versions.toml` and declare it as `api` in `foundation/build.gradle.kts`; verify `./gradlew :foundation:compileAndroidMain` resolves it
- [x] 1.2 Add `Fault`, `Outcome` (Success/Failure) and `EmptyOutcome` in `com.bksd.foundation`, delete the `FoundationModule` placeholder and its test; verify the module compiles for Android and iOS (`compileAndroidMain`, `compileKotlinIosSimulatorArm64`)
- [x] 1.3 Add the helper extensions (`map`, `mapError`, `flatMap`, `recover`, `zip`, `onSuccess`, `onFailure`, `getOrNull`, `getOrElse`) matching the design signatures
- [x] 1.4 Write commonTests covering every spec scenario of the result requirements, including exception propagation through helper lambdas; verify `testAndroidHostTest` and `iosSimulatorArm64Test` pass
- [x] 1.5 Run `updateLegacyAbi` and commit the regenerated foundation dumps with the code

## 2. Dispatchers

- [x] 2.1 Add `DispatcherProvider` and its commonMain default factory in `com.bksd.foundation.coroutines`
- [x] 2.2 Write commonTests: the default provider returns distinct main/io/default dispatchers, and a provider backed by a test dispatcher controls dispatched work; verify both test gates pass
- [x] 2.3 Run `updateLegacyAbi` and commit the updated dumps with the code

## 3. Logging

- [x] 3.1 Add `LogLevel`, `LogSink` (with `isLoggable` defaulting true) and `Logger` with the `Logger(tag, sinks)` factory in `com.bksd.foundation.logging`
- [x] 3.2 Add `expect fun consoleLogSink(minLevel)` with the Logcat actual in androidMain and the os_log actual in iosMain (NSLog fallback only if the os_log bindings are uncallable, per design)
- [x] 3.3 Write commonTests with an in-test recording sink: fan-out order, lazy message evaluation when no sink is loggable, throwable pass-through, per-sink level filtering; verify both test gates pass
- [x] 3.4 Verify the console sink on each platform: a host test asserts the Android sink forwards to Logcat at the mapped priority (or robolectric-free seam equivalent), and an iosTest calls the sink and asserts no crash with entries visible via simulator logs
- [x] 3.5 Run `updateLegacyAbi` and commit the updated dumps with the code

## 4. Testing artifact

- [x] 4.1 Create the `:foundation:testing` module (kmp.library + publish + ktlint + detekt conventions, `api(projects.foundation)`), register it in `settings.gradle.kts` and add its constraint to `:bom`; verify `./gradlew :foundation:testing:publishToMavenLocal` produces `com.bksd:bksd-foundation-testing`
- [x] 4.2 Implement `TestDispatcherProvider` and `RecordingLogSink` per the design signatures
- [x] 4.3 Write commonTests: the provider routes main/io/default to the supplied dispatcher, the sink records entries in order with all fields; verify both test gates pass
- [x] 4.4 Run `updateLegacyAbi` for the new module and commit its dumps

## 5. Documentation and integration

- [ ] 5.1 Update AGENTS.md: rewrite the DI row (Metro from the first object graph; SDK APIs stay constructor-injectable), add `:foundation:testing` to the module list, and refresh "Current state"; verify the file reflects decisions D12/D14
- [ ] 5.2 Run every gate from AGENTS.md (`:sample:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `:sample:composeApp:linkDebugFrameworkIosSimulatorArm64`, `checkLegacyAbi`) plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-foundation`); archiving is part of done.
