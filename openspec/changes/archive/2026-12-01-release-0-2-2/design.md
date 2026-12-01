# Design

`ShellRoot` passes `Screen` a bottom bar only when the root is main and the top route is not `CatalogRoute`. `Screen` already falls back to the safe-drawing inset when it has no bottom bar, so the catalog needs no change. Verified on the iOS simulator: opening the catalog removes the bar, edge-swipe back restores it.
