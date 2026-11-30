# Decisions: release-0-1

Decided by Claude on 2026-11-30 under Burak's standing mandate (solo, SOLID / clean architecture); no interview was run.

## Summary

M6 prepares bksd 0.1.0: the version drops `-SNAPSHOT`, the BOM is checked to cover every published module, a fresh consumer project outside the repo resolves the SDKs through the BOM from Maven local and compiles for Android and iOS, the README becomes the user guide with a module catalogue and quick start, a CHANGELOG records 0.1.0 with its known limitations, and `v0.1.0` is tagged locally. Remote publishing is not done: the repository choice is an open item the plan reserves for Burak, and publishing is outward-facing.

## Decisions

### D1 - Version and BOM
- **Question**: What is released?
- **Decision**: `version=0.1.0`; the BOM constrains all 20 published modules (13 SDK modules plus 7 `-testing` and UI artifacts); a check task fails if a published module is missing from the BOM.
- **Alternatives**: Keeping `-SNAPSHOT` until remote publishing.
- **Depends on**: -

### D2 - Consumer proof
- **Question**: How is "a fresh project can consume bksd through the BOM" shown?
- **Decision**: A throwaway Kotlin Multiplatform project in the scratchpad (not committed) with `mavenLocal()`, `platform("com.bksd:bksd-bom:0.1.0")` and version-less dependencies on a cross-section of modules (foundation, network, state, navigation-ui, paging-ui, permissions, notifications, monetization), compiled for Android and the iOS simulator, including a composable using SDK UI.
- **Alternatives**: A consumer module inside the repo (would resolve projects, not published artifacts).
- **Depends on**: D1

### D3 - Documentation
- **Question**: What do adopters read?
- **Decision**: README: what bksd is, the module catalogue with artifacts, BOM quick start, per-area usage snippets matching the shipped APIs, platform setup notes (manifest entries, Info.plist keys, notification handling, deep links), and the verification status. CHANGELOG: 0.1.0 contents and known limitations (unverified on-device paths, AppState alpha, StoreKit 1). AGENTS.md: current state for M6.
- **Alternatives**: Per-module docs sites (premature).
- **Depends on**: D1

### D4 - Remote publishing and tag
- **Question**: Publish and tag now?
- **Decision**: No remote publishing (plan open item 1: GitHub Packages vs Maven Central, plus credentials; outward-facing). Tag `v0.1.0` locally on the release commit; nothing is pushed.
- **Alternatives**: Picking a repository without the owner.
- **Depends on**: D1–D3

## Facts

- 20 library modules are registered and published; the BOM lists 20 constraints - source: `settings.gradle.kts`, `bom/build.gradle.kts`
- Plan M6 done-criterion: "A fresh project can consume bksd through the BOM" - source: `docs/plan.md` section 11

## Out of scope

- Remote publishing and signing
- A documentation website

## Deferred

- Remote repository choice and publishing - settle before: the first external consumer
