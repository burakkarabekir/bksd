# Tasks

## 1. Room toolchain

- [ ] 1.1 Add catalog entries (room3, sqlite-bundled, ksp, plugins), load KSP and Room plugins in the root build, write `RoomConventionPlugin`; prove it by compiling a minimal `@Database` for Android and iosSimulatorArm64 in a scratch module, confirming the Room extension and KSP configuration names; delete the scratch module
- [ ] 1.2 Extend the kmp.library host-test filter to exclude `*DeviceTest`

## 2. store:db module

- [ ] 2.1 Create `store/db/build.gradle.kts` (kmp.library, room, publish, ktlint, detekt, kover; api foundation + room3-runtime + sqlite-bundled), register `:store:db` in settings and `:bom`; verify `publishToMavenLocal` produces `com.bksd:bksd-store-db`
- [ ] 2.2 Implement the common `roomDatabaseBuilder`, the Android `Context` overload and the iOS name overload with `defaultDatabaseDirectory`, per the design
- [ ] 2.3 Device tests with a test `@Database`: round trip across rebuild, missing migration fails and keeps rows, queries on the injected dispatcher; verify `iosSimulatorArm64Test` passes and `testAndroidHostTest` still compiles and passes
- [ ] 2.4 Run `updateLegacyAbi` for :store:db and commit the dumps with the code

## 3. Cached pager

- [ ] 3.1 Extract the shared end-of-pagination rule, implement `OffsetRemoteMediator` and `cachedOffsetPager` in `:paging` per the design
- [ ] 3.2 Mediator tests over a fake cache: refresh replaces, append from cached count, end rule, failure keeps cache with the fault, prepend ends, initialize launches refresh; host + iOS pass
- [ ] 3.3 Add `onRefreshError` to `PagedColumn` with UI tests (fires once with the fault while items stay; silent when empty)
- [ ] 3.4 Run `updateLegacyAbi` for :paging and :paging-ui and commit the dumps with the code

## 4. Sample offline cache

- [ ] 4.1 Add `ProductEntity`, `ProductsDao`, `ProductsDatabase` (exported schema), platform database glue, switch `ProductsSource` to `cachedOffsetPager`, wire the refresh-failure snackbar
- [ ] 4.2 Verify on the Android emulator: first open online fills the cache; relaunch in airplane mode shows cached products plus the snackbar; empty cache offline shows the full-screen error; pull-to-refresh online replaces the cache

## 5. Documentation and integration

- [ ] 5.1 Update AGENTS.md "Current state" (store:db, room plugin, cached pager, M3 done) and settle open item 4 in docs/plan.md and AGENTS.md
- [ ] 5.2 Run every gate from AGENTS.md plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-store-db`); archiving is part of done.
