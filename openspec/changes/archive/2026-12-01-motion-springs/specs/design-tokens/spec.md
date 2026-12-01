# Spec Delta

## Purpose

The theming contract for bksd UI: which token roles exist, how an app supplies them for light and dark, and how composables read them without any Material dependency.

## MODIFIED Requirements

### Requirement: Role-named token contract
The design-tokens module SHALL define the complete token contract as roles, not values, covering colors, type scale, spacing, shapes and motion.

#### Scenario: The frozen role set
- **WHEN** the contract's groups are enumerated
- **THEN** colors hold exactly the twelve roles (background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant, accent, onAccent, outline, error, onError, scrim), the type scale the fifteen slots (display, headline, title, body and label in large/medium/small), spacing space1–space8, shapes none/small/medium/large/full, and motion fast/medium/slow durations with standard/emphasized/exit easings plus fast/default/slow springs for spatial movement and for effects

#### Scenario: Spacing follows the 4dp grid
- **WHEN** the spacing tokens of any theme are read
- **THEN** space1 through space8 are 4, 8, 12, 16, 20, 24, 28 and 32 dp

#### Scenario: Contract is complete per mode
- **WHEN** a theme is constructed
- **THEN** it must supply every color, type, spacing, shape and motion token for both light and dark — a partial set does not compile

#### Scenario: Baseline springs
- **WHEN** the baseline theme's springs are read
- **THEN** the spatial springs overshoot (damping ratio below 1), the effects springs do not (damping ratio 1), and within each family fast is stiffer than default and default stiffer than slow

## ADDED Requirements

### Requirement: Reduced motion
Providing a theme SHALL accept a reduced-motion flag the app computes. With the flag set, spatial springs read from the tokens SHALL NOT overshoot, and composables SHALL be able to read the flag. The module SHALL offer a composable read of the platform's reduced-motion setting that updates when the setting changes.

#### Scenario: Flag removes overshoot
- **WHEN** a theme is provided with reduced motion set and a spatial spring is read
- **THEN** its damping ratio is at least 1 and its stiffness is unchanged

#### Scenario: Flag is readable
- **WHEN** content under a theme provided with reduced motion set reads the flag
- **THEN** it is true, and false when the theme was provided without it
