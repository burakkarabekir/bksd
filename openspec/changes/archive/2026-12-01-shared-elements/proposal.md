# Proposal

## Why

A list item that opens a detail screen slid away with its screen. The reference platforms move the item into the page, and the Compose API for it is now stable.

## What Changes

- `Modifier.sharedElement(key)` and `Modifier.sharedBounds(key)` in `:navigation-ui` (D1, D2, D3)
- `NavHost` hosts the shared-transition layout (D1, D4)
- Sample: a product row grows into its product page

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `navigation-ui`: shared elements between screens. ADDED.

## Impact

- Code: `:navigation-ui` (`NavHost`, `SheetContainer`, new `SharedElement`, `SharedBounds`, `SharedBoundsSpring`, `SharedTransitionLocal`), sample product screens
- ABI: two new public functions in `:navigation-ui`; additive
