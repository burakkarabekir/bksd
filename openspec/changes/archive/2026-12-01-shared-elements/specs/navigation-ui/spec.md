# Spec Delta

## Purpose

How bksd apps render navigation: hosting a navigator with per-tab saved screen state, token-driven transitions, dialog and sheet routes, a tab bar, and platform-correct back behaviour.
## ADDED Requirements

### Requirement: Shared elements between screens
Content tagged with an equal key on two screens of the host SHALL move from its place on the screen being left to its place on the screen being entered, on the theme's spatial spring without overshoot. Tags SHALL do nothing outside a host, in sheet routes, and with reduced motion.

#### Scenario: Row opens its page
- **WHEN** a screen pushes another and both tag content with the same key
- **THEN** the tagged content travels between its two places and both screens settle with only the entered one present

#### Scenario: No host
- **WHEN** tagged content is composed outside a host
- **THEN** it renders unchanged
