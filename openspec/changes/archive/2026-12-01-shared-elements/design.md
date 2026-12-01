# Design

`NavHost` replaces its outer `Box` with `SharedTransitionLayout(modifier)` and provides `LocalSharedTransitionScope` (internal, static, null by default) around the keyed `NavDisplay`. Each modifier factory reads that local and `Tokens.reduceMotion`, returns the receiver when there is no scope or motion is reduced, and otherwise applies the scope's own `sharedElement` / `sharedBounds` with `rememberSharedContentState(key)`, `LocalNavAnimatedContentScope.current` and a remembered `BoundsTransform` over the non-overshooting default spatial spring. `SheetContainer` provides a null scope around sheet content.

The functions are `@Composable` and return `Modifier`, so they are not restartable and the stability gate does not inspect their `key: Any` parameter.

Tests (`SharedElementUiTest`): a round trip between two tagged screens settles with only the target screen present, with and without reduced motion; tags outside a host render the content unchanged.
