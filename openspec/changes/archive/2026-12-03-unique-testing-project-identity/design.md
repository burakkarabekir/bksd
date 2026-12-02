# Design

No Public API section: no public declaration changes.

## Context

Gradle identifies a project inside a resolved graph by `group:name`. bksd sets one group for all projects in `gradle.properties`, and every fake project is named `testing`.

## Goals / Non-Goals

**Goals:** distinct identities for fake projects; identical published coordinates.

**Non-Goals:** renaming anything.

## Decisions

- `KmpLibraryConventionPlugin` sets `group = "<root group>.<parent path with dots>"` for a nested project named `testing`, before any plugin is applied.
- `PublishConventionPlugin` sets `groupId` of every Maven publication to the root project's group.
- Verification is by the water app's build (both fakes resolved and used) and by inspecting Maven local output.

### Changed during apply

- **iOS library names changed, and that is part of the fix.** Each fake's klib used to carry the same unique name `com.bksd:testing`; it is now `com.bksd.<parent>:testing`. The six committed klib ABI dumps were regenerated; only that header line differs. An iOS consumer using two fakes would have hit the same clash with published klibs.

## Risks / Trade-offs

- [Something else reads `project.group` of a fake project] → Only the publish convention did; it is pinned. Checked by publishing and reading the module metadata and the BOM.
- [A future nested project not named `testing` with a duplicate name] → Out of scope; the rule is documented in AGENTS.md.
