# Decisions: paged-state-crossfade

Part of 0.3.0, which Burak asked for on 2026-12-01 ("go on with the next milestone 0.3.0"). Deferred from `control-motion` in 0.2.0. Decided by Claude under the standing mandate.

## Summary

`PagedColumn` fades between its loading, error, empty and list states instead of cutting. A list whose items come back right after it appears, as when returning to a screen with cached pages, shows them at once without a fade.

## Decisions

### D1 - What animates
- **Question**: Which changes fade?
- **Decision**: Changes between the four phases (loading, failed, empty, content). Changes inside the list (appends, refresh over shown items) are untouched. The fade uses the theme's default effects spring; no size animation, since every phase fills the column.
- **Alternatives**: Sliding or scaling phases (spatial motion for a state change reads as navigation).
- **Depends on**: -

### D2 - No fade right after appearing
- **Question**: Returning to a list recomposes it with zero items for a moment before cached pages arrive. A fade there shows a spinner dissolving over the list during the pop.
- **Decision**: A phase change within 250 ms of the list's first composition is immediate. Found on the emulator while checking shared elements.
- **Alternatives**: Delaying the loading view (changes first-load behavior for every list); fading only the entering side (the list would be dim during the pop).
- **Depends on**: D1

### D3 - API
- **Question**: Is the animation configurable?
- **Decision**: No parameter. Motion comes from tokens; reduced motion keeps the fade (it is not spatial).
- **Depends on**: -

## Out of scope

- Item placement animation inside the list
