# Proposal

## Why

Publishing every module for every target put 81 packages on the GitHub account. Burak does not want them there and asked for all of them to be removed.

## What Changes

- The tag-triggered publish workflow is removed (D3)
- The publish convention no longer adds the GitHub Packages repository; `bksd.githubPackagesUrl` is removed (D3)
- README, CHANGELOG, AGENTS.md and the `bksd-public-api` skill describe Maven local as the only way to consume bksd (D5)
- Every bksd package on GitHub is deleted (D1, D2); tags and version stay (D4)

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `build-logic`: the requirement "Releases publish to GitHub Packages" is REMOVED.

## Impact

- Code: `.github/workflows/publish.yml`, `build-logic` publish convention, `gradle.properties`, README.md, CHANGELOG.md, AGENTS.md
- Consumers: 0.1.0 and 0.2.0 stop resolving from GitHub Packages. **BREAKING** for anyone depending on them there; no ABI change.
