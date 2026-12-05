# Tasks

## 1. Conventions

- [x] 1.1 Give nested `testing` projects their own group in the `kmp.library` convention; verify `:haptics:testing` reports `com.bksd.haptics` and `:haptics` reports `com.bksd`
- [x] 1.2 Pin publication groups to the root group in the `publish` convention; verify Maven local receives `com.bksd:bksd-haptics-testing` and the BOM lists it under `com.bksd`
- [x] 1.3 Verify from `../mono-water-app` that both fakes resolve to their own projects and its tests pass using bksd's `FakeHaptics`
- [x] 1.4 Note the rule in AGENTS.md; run all gates and `openspec validate --strict`; verify each passes
