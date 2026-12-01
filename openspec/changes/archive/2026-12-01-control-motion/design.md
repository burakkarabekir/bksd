# Design

No public API change.

- `Modifier.pressScale(interactionSource)` (internal): `collectIsPressedAsState` → `animateFloatAsState(fastSpatial)` → `graphicsLayer` scale. `rippleClickable(pressScale = true)` shares one interaction source between ripple and scale.
- `Button`: background and content color through `animateColorAsState(defaultEffects)`.
- `SegmentedControl`: a `Box` with a thumb laid out at `animatedIndex * segmentWidth` (layout phase) under a transparent `Row` of segments.
- `TextField`: a `MutableInteractionSource` on the `BasicTextField`; border/label color animated; error text in `AnimatedContent` with a spatial `SizeTransform`.
- `SnackbarHost`: `AnimatedContent(targetState = message, contentKey = id)`; the auto-dismiss timer is keyed by the message id as before.
- `PageIndicator`: dot width `space2 → space6` and color animated.

Tests: the existing control, container and template tests cover behavior and must pass unchanged.
