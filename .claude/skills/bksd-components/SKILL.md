---
name: bksd-components
description: Design tokens and UI components in bksd - the token contract, theming, token-only composables, component API shape, previews, string resources and accessibility. Use when working in design-tokens or components, building any reusable composable, or adding a token.
---

# bksd design tokens and components

## Tokens

- `:design-tokens` defines the contract: color roles, type scale, spacing, shape and motion. It also defines the theme mechanism that provides them to composables.
- Tokens are named for their role, not their value: `surface`, `onSurface`, `accent`, not `grey100` or `blue`.
- `:design-tokens` doesn't depend on Material. An app builds its theme by supplying values for the contract.
- Adding or renaming a token is a public API change. It goes through a design.
- A theme must provide every token for light and dark.

## Components

- A component reads colors, type, spacing, shape and motion only from the theme. No hex values, no raw `dp` or `sp` for anything a token covers, no hardcoded durations.
- No `MaterialTheme` lookups in `:components`. If a component wraps a Material composable, it maps bksd tokens into that composable's parameters explicitly.
- Component API shape:
  - Required parameters first, then `modifier: Modifier = Modifier` as the first optional parameter, then other optionals, then trailing content lambdas.
  - State is hoisted: the component takes a value and an `on...` callback. It doesn't own business state.
  - Slots (`@Composable` lambdas) over long lists of text and icon parameters.
  - `enabled`, `loading` and error variants are parameters, not separate components, unless the layout differs.
- Apply the `modifier` parameter to the outermost layout only, and exactly once.
- Every component handles the three list states where they apply: loading, empty and error.

## Strings and resources

- A component never contains user-facing text. Text comes in through parameters.
- Strings the library itself must show, such as a default retry label, come from Compose Multiplatform resources in the module, and can be overridden through a parameter.

## Accessibility

- Every interactive element has a touch target of at least 48dp and a content description or a label the screen reader can use.
- Don't convey state by color alone.
- Respect the system font scale. Don't clamp text size.

## Composable structure and previews

- Every composable lives in its own file, named after it, and that file carries its own `private` @Preview at the bottom — including internal helpers. (Changed from separate Preview.kt files, decided in add-components.)
- Exception — the `XxxRoot` / `XxxScreen` skeleton: the stateful `XxxRoot` (wires StateStore / screenState, no preview) pairs with the stateless `XxxScreen` (state + callbacks in), which gets the @Preview.
- Reads without a ProvideTheme resolve to the baseline theme, so simple previews need no wrapper; wrap in a specific theme only when the preview is about theming.
- Previews are not part of the public API. Mark them `private` or `internal`.

## Performance

- Every parameter of a restartable composable is inferred stable; `./gradlew checkComposeStability` (a gate) enforces it. Fix own types with `@Stable`/`@Immutable` at the source; use immutable collections of stable elements; wrap Compose-compiled external types (e.g. `LazyPagingItems` → `PagedItems`) in a bksd `@Stable` type; list other external types in `build-logic/convention/compose-stability.conf` only after checking their source meets the contract.
- Don't read state that changes often high in the tree. Pass lambdas that read it where it is drawn.
