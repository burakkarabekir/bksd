# Proposal

## Why

0.1.0 exists only in Maven local. Adopters need a remote repository, and releases need to be reproducible from a tag rather than from one laptop.

## What Changes

- `bksd.githubPackagesUrl` in the root `gradle.properties`; the publish convention adds the `GitHubPackages` repository with Gradle-property credentials (D1, D2)
- `.github/workflows/publish.yml`: on `v*` tags, check the tag against `version`, run `checkBomCoverage` and `checkLegacyAbi`, publish every module and the BOM (D3)
- README getting started uses GitHub Packages; CHANGELOG and AGENTS.md updated; plan open item 1 closed (D5)
- The M0 init commits squashed; `main` and `v0.1.0` pushed (D4)
- Shared Xcode scheme `sample.iosApp` for the iOS sample (D6)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `build-logic`: adds remote publishing. All deltas are ADDED.

## Impact

- Code: `build-logic` publish convention, `gradle.properties`, `.github/workflows/publish.yml`, the sample's shared Xcode scheme, README.md, CHANGELOG.md, AGENTS.md
- Published artifacts: every module and the BOM at 0.1.0 on GitHub Packages; no ABI change
