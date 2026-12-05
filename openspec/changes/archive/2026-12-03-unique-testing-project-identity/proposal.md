# Proposal

## Why

The water app builds against a bksd checkout through a composite build and needs two of bksd's test fakes. All fake projects share the name `testing` and the group `com.bksd`, which is how Gradle identifies a project in a dependency graph, so only one of them could be resolved.

Use case: `../mono-water-app` tests using `bksd-foundation-testing` and `bksd-haptics-testing` together.

## What Changes

- `kmp.library` convention: a nested project named `testing` takes the Gradle group `com.bksd.<parent path>`.
- `publish` convention: every publication's group is pinned to the root group, so published coordinates do not change.
- AGENTS.md notes the rule.

No public API, artifact, or version changes.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `build-logic`: a new requirement that test-fake projects are distinguishable when bksd is included in another build.

## Impact

- `build-logic/convention`, plus the klib ABI dumps of the fake modules: their library unique name changes from `com.bksd:testing` to `com.bksd.<parent>:testing`. No declaration changes.
- Builds that include bksd can now depend on any number of `-testing` artifacts.
