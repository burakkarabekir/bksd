# Tasks

## 1. Foundation bridge

- [x] 1.1 Add `FaultException` to `:foundation` per the design, with a commonTest proving the fault round-trips; verify both test gates pass
- [x] 1.2 Run `updateLegacyAbi` for :foundation and commit the dumps with the code

## 2. Paging module

- [x] 2.1 Add the `androidx-paging-common` catalog entry (3.5.3), create `paging/build.gradle.kts` (kmp.library, publish, ktlint, detekt, kover; api foundation + paging-common), register `:paging` in `settings.gradle.kts` and `:bom`; verify `./gradlew :paging:publishToMavenLocal` produces `com.bksd:bksd-paging`
- [x] 2.2 Implement `OffsetPage`, `CursorPage`, the internal sources and the four public factories per the design
- [x] 2.3 Write commonTests driving `load` directly: offset advances by received items, exact-total end, short-page end, cursor chaining, null-cursor end, fetch faults surface as `LoadResult.Error(FaultException(fault))` for both kinds, offset refresh-key computation; verify `testAndroidHostTest` and `iosSimulatorArm64Test` pass
- [x] 2.4 Run `updateLegacyAbi` for :paging and commit the dumps with the code

## 3. Documentation and integration

- [ ] 3.1 Update AGENTS.md "Current state" for `:paging` and the foundation bridge
- [ ] 3.2 Run every gate from AGENTS.md plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review (`openspec archive add-paging`); archiving is part of done.
