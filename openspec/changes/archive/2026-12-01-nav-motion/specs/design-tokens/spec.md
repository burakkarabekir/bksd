# Spec Delta

## Purpose

The theming contract for bksd UI: which token roles exist, how an app supplies them for light and dark, and how composables read them without any Material dependency.

## ADDED Requirements

### Requirement: Spring without overshoot
A spring token SHALL offer a variant with the same stiffness that does not overshoot, for movement whose edges must not expose what is behind them.

#### Scenario: Overshoot removed
- **WHEN** the variant of a spring with damping ratio 0.8 is taken
- **THEN** its damping ratio is 1 and its stiffness is unchanged

#### Scenario: Already without overshoot
- **WHEN** the variant of a spring with damping ratio 1 is taken
- **THEN** it equals the original
