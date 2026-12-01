# Spec Delta

## Purpose

The theming contract for bksd UI: which token roles exist, how an app supplies them for light and dark, and how composables read them without any Material dependency.

## MODIFIED Requirements

### Requirement: Role-named token contract
The design-tokens module SHALL define the complete token contract as roles, not values, covering colors, type scale, spacing, shapes, motion and glass.

#### Scenario: The frozen role set
- **WHEN** the contract's groups are enumerated
- **THEN** colors hold exactly the twelve roles (background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant, accent, onAccent, outline, error, onError, scrim), the type scale the fifteen slots (display, headline, title, body and label in large/medium/small), spacing space1–space8, shapes none/small/medium/large/full, motion fast/medium/slow durations with standard/emphasized/exit easings plus fast/default/slow springs for spatial movement and for effects, and glass a tint, a blur radius, an edge highlight and an edge shade

#### Scenario: Spacing follows the 4dp grid
- **WHEN** the spacing tokens of any theme are read
- **THEN** space1 through space8 are 4, 8, 12, 16, 20, 24, 28 and 32 dp

#### Scenario: Contract is complete per mode
- **WHEN** a theme is constructed
- **THEN** it must supply every color, type, spacing, shape, motion and glass token for both light and dark — a partial set does not compile

#### Scenario: Baseline springs
- **WHEN** the baseline theme's springs are read
- **THEN** the spatial springs overshoot (damping ratio below 1), the effects springs do not (damping ratio 1), and within each family fast is stiffer than default and default stiffer than slow

#### Scenario: Baseline glass is translucent
- **WHEN** the baseline theme's glass tint is read in light and in dark
- **THEN** each has an alpha below 1 and the two differ
