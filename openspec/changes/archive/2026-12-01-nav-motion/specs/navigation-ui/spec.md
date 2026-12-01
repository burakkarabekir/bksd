# Spec Delta

## Purpose

How bksd apps render navigation: hosting a navigator with per-tab saved screen state, token-driven transitions, dialog and sheet routes, a tab bar, and platform-correct back behaviour.

## MODIFIED Requirements

### Requirement: Host renders the visible stack
The navigation host SHALL render the top entry of the navigator's visible back stack, animate pushes and pops with the theme's spring tokens without overshoot, preview a pop while a back gesture is in progress, and fade new content in when the root or tab switches, without a push or pop animation.

#### Scenario: Push shows the new screen
- **WHEN** a route is pushed onto the visible stack
- **THEN** the host shows that route's screen
