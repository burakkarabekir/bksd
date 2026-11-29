---
name: bksd-public-api
description: Rules for the public surface of bksd libraries - explicit API mode, visibility, naming, ABI dumps, deprecation, versioning and publishing. Use when adding or changing any public declaration, writing the Public API section of a design, reviewing an ABI diff, or publishing artifacts.
---

# bksd public API

bksd is a library. Every public declaration is a promise to consumers, so the public surface is planned before it is written and kept as small as it can be.

## Before writing code

- The change's `design.md` has a **Public API** section with the Kotlin signatures and KDoc. Write code that matches it. If the code needs a different signature, change the design first and tell the user.
- Read the existing public API of the module so new names follow the ones already there.

## Visibility

- Explicit API mode is on. Every declaration states its visibility, and public functions and properties state their types.
- Default to `internal`. Make something public only when a consumer has to call it, implement it or name it.
- Keep constructors of data-carrying classes out of the public surface when a factory function is enough. A public `data class` exposes `copy` and `componentN`, so adding a property later is a breaking change. Prefer a regular class with explicit properties for anything that may grow.
- Sealed hierarchies that consumers match on are closed forever. Add a subtype only with a design that says how existing `when` expressions are affected.
- Don't expose types from third-party libraries unless the module exists to wrap that library. If a signature exposes one, the dependency must be `api`.

## Naming

- No `Bksd` prefix. The package is the namespace: `com.bksd.navigation.Route`.
- Don't shadow names consumers import constantly, such as `Result`, `State`, `Flow`, `Color` or `Modifier`.
- A factory function is named after what it returns. Composable functions that return a remembered object start with `remember`.
- Experimental surface gets an opt-in annotation defined in the module, never a naming convention.

## Platform declarations

- Prefer an interface in `commonMain` with internal platform implementations and a public factory function. Use `expect`/`actual` classes only when a platform type has to appear in the signature.
- The design marks every `expect`/`actual` and says what each platform does.

## ABI dumps

- ABI dumps are committed. The check task is one of the gates.
- When a change alters a dump on purpose, update the dump in the same commit as the code and say so in the commit body.
- A removed or changed signature is **BREAKING**. Until 0.1, breaking changes are allowed but must be marked in the proposal.
- If the dump changes and you didn't intend it, stop. Something became public by accident.

## Deprecation (from 0.1 on)

1. Add `@Deprecated` with a `ReplaceWith` and level `WARNING`.
2. Raise to `ERROR` one minor version later.
3. Remove one minor version after that.

## KDoc

- Every public declaration has KDoc that says what it does, what it throws or returns on failure, and which thread or dispatcher it uses when that matters.
- State cancellation behavior for every `suspend` function and the completion behavior for every `Flow`.

## Publishing

- Coordinates come from the `publish` convention plugin and `gradle.properties`. Never set a group, artifact ID or version in a module.
- `publishToMavenLocal` is the only publishing task until the user decides on a remote repository. Never publish to a remote repository yourself.
