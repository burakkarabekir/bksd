# Tasks

## 1. PullToRefreshBox in :components

- [x] 1.1 Implement `PullToRefreshBox` per the design (nested-scroll connection, token indicator over LoadingArc, motion-token settle), own file + preview
- [x] 1.2 Common UI test (runs on the iOS-simulator gate; host tests exclude `*UiTest`): release past threshold fires onRefresh exactly once; short pull cancels
- [x] 1.3 Run `updateLegacyAbi` for :components and commit the dumps with the code

## 2. Paging-ui module

- [x] 2.1 Add the `androidx-paging-compose` catalog entry (3.5.3), create `paging-ui/build.gradle.kts` (cmp.library, publish, ktlint, detekt, kover; api paging + components + paging-compose), register `:paging-ui` in `settings.gradle.kts` and `:bom`, add the strings resources; verify `./gradlew :paging-ui:publishToMavenLocal` produces `com.bksd:bksd-paging-ui`
- [x] 2.2 Implement the fault-unwrap helper, `AppendLoadingRow`, `AppendErrorRow`, `LazyListScope.pagedItems`, `LazyListScope.appendStateItem` per the design
- [x] 2.3 Implement `PagedColumn` per the design, including the `refreshable` PullToRefreshBox wiring and preview
- [x] 2.4 Tests: state switching over controlled PagingData flows, append failure row retries, fault mapper receives the exact fault; verify `testAndroidHostTest` and `iosSimulatorArm64Test` pass
- [x] 2.5 Run `updateLegacyAbi` for :paging-ui and commit the dumps with the code

## 3. Sample paged list

- [x] 3.1 Add the "Paged list" catalog entry paging dummyjson `/products` through httpClient + safeCall + offsetPager into `PagedColumn(refreshable = true)`; verify on the Android sample that loading, paging, append and pull-to-refresh behave

## 4. Documentation and integration

- [x] 4.1 Update AGENTS.md "Current state" for `:paging-ui` and the components addition
- [x] 4.2 Run every gate from AGENTS.md plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-paging-ui`); archiving is part of done.
