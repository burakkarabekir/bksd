# Design

## Public API

`MotionSpring.withoutOvershoot(): MotionSpring` becomes public. Nothing else changes.

## Transitions

- `pushTransition` / `popTransition`: `slideInHorizontally` / `slideOutHorizontally` with `defaultSpatial.withoutOvershoot().spec<IntOffset>()`, fades with `defaultEffects`.
- `predictivePopTransition`: `scaleIn(0.96) + fadeIn` together with `scaleOut(0.9) + slideOutHorizontally(width / 4) + fadeOut`, passed as `predictivePopTransitionSpec`.
- Switch entrance: inside `key(root, displayKey)`, an `Animatable` from 0 to 1 (`defaultEffects`) drives `graphicsLayer` alpha and scale on `NavDisplay`; a remembered flag outside the key starts the first display at 1.
- `SheetState.show` and `settle` use spatial springs without overshoot; `hide` keeps its exit tween.

## Tests

Existing `NavHostUiTest` (push, pop, tabs, dialogs, sheets, logout from a dialog) must pass unchanged. `TokenContractTest` covers `withoutOvershoot`.
