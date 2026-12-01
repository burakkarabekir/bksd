# Proposal

## Why

The tab bar is an opaque row of text with a hairline. Current iOS and Android apps float a glass bar over the content and shrink it while the user scrolls.

## What Changes

- `TabBar`: floating glass capsule, icon + label items, sliding selection capsule, optional accessory and trailing action, minimize on scroll (D2–D6) — **BREAKING**: `icon` is a new required parameter
- `:navigation-ui` depends on `:components` (D1)
- The sample shows icons, an accessory and a trailing action, and minimizes on scroll

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `navigation-ui`: Tab bar (MODIFIED), Tab bar minimizes on scroll (ADDED).

## Impact

- Code: `:navigation-ui`, sample shell
- ABI dump of `:navigation-ui` changes (BREAKING); its POM gains `bksd-components`
- AGENTS.md dependency rules
