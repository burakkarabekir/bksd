# Tasks

## 1. Compose stability

- [x] 1.1 Add `compose-stability.conf`, configure stability config + always-on reports in the cmp.library and compose.runtime conventions, mark `SnackbarHostState` `@Stable`, introduce `PagedItems` + `collectAsPagedItems` (paging-compose to implementation)
- [x] 1.2 Register `checkComposeStability` in both cmp conventions; prove it fails on a throwaway unstable parameter (naming composable and parameter), remove the throwaway, then pass it on every cmp module
- [x] 1.3 Update the components and paging-ui ABI dumps; add the gate and rule to AGENTS.md and point the bksd-components skill at it

## 2. Room toolchain

- [ ] 2.1 Add catalog entries (room3, sqlite-bundled, ksp, plugins), load KSP and Room plugins in the root build, write `RoomConventionPlugin`; prove it by compiling a minimal `@Database` for Android and iosSimulatorArm64 in a scratch module, confirming the Room extension and KSP configuration names; delete the scratch module
- [ ] 2.2 Extend the kmp.library host-test filter to exclude `*DeviceTest`

## 3. store:db module

- [ ] 3.1 Create `store/db/build.gradle.kts` (kmp.library, room, publish, ktlint, detekt, kover; api foundation + room3-runtime + sqlite-bundled), register `:store:db` in settings and `:bom`; verify `publishToMavenLocal` produces `com.bksd:bksd-store-db`
- [ ] 3.2 Implement the common `roomDatabaseBuilder`, the Android `Context` overload and the iOS name overload with `defaultDatabaseDirectory`, per the design
- [ ] 3.3 Device tests with a test `@Database`: round trip across rebuild, missing migration fails and keeps rows, queries on the injected dispatcher; verify `iosSimulatorArm64Test` passes and `testAndroidHostTest` still compiles and passes
- [ ] 3.4 Run `updateLegacyAbi` for :store:db and commit the dumps with the code

## 4. Cached pager

- [ ] 4.1 Extract the shared end-of-pagination rule, implement `OffsetRemoteMediator` and `cachedOffsetPager` in `:paging` per the design
- [ ] 4.2 Mediator tests over a fake cache: refresh replaces, append from cached count, end rule, failure keeps cache with the fault, prepend ends, initialize launches refresh; host + iOS pass
- [ ] 4.3 Add `onRefreshError` to `PagedColumn` with UI tests (fires once with the fault while items stay; silent when empty)
- [ ] 4.4 Run `updateLegacyAbi` for :paging and :paging-ui and commit the dumps with the code

## 5. Sample offline cache

- [ ] 5.1 Add `ProductEntity`, `ProductsDao`, `ProductsDatabase` (exported schema), platform database glue, switch `ProductsSource` to `cachedOffsetPager`, wire the refresh-failure snackbar
- [ ] 5.2 Verify on the Android emulator: first open online fills the cache; relaunch in airplane mode shows cached products plus the snackbar; empty cache offline shows the full-screen error; pull-to-refresh online replaces the cache

## 6. Documentation and integration

- [ ] 6.1 Update AGENTS.md "Current state" (store:db, room plugin, cached pager, M3 done) and settle open item 4 in docs/plan.md and AGENTS.md
- [ ] 6.2 Run every gate from AGENTS.md (now including `checkComposeStability`) plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-store-db`); archiving is part of done.
