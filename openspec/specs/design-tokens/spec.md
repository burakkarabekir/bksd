# design-tokens Specification

## Purpose

The theming contract for bksd UI: which token roles exist, how an app supplies them for light and dark, and how composables read them without any Material dependency.

## Requirements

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

### Requirement: Theme carries both modes
A theme SHALL hold a complete token set for light and one for dark, and providing it SHALL select the set by an explicit flag the app computes. The module never reads shared app state itself.

#### Scenario: Dark flag selects the dark set
- **WHEN** a theme is provided with the dark flag set
- **THEN** token reads inside the content resolve to the theme's dark set

#### Scenario: Light flag selects the light set
- **WHEN** the same theme is provided with the dark flag unset
- **THEN** token reads resolve to the light set

### Requirement: Tokens readable in composition
Composables SHALL read every token group through one accessor inside composition, and swapping the provided theme SHALL update readers.

#### Scenario: Reads reflect the provided theme
- **WHEN** content under a provided theme reads a color, text style, spacing step, shape and duration
- **THEN** each value equals the one the provided set defines

### Requirement: Baseline theme ships
The module SHALL ship a public, deliberately plain baseline theme (grayscale plus one accent, light and dark), documented as a placeholder. Token reads outside any provider SHALL resolve to the baseline light set.

#### Scenario: Reads without a provider fall back
- **WHEN** a token is read in composition with no theme provided
- **THEN** the value equals the baseline theme's light set

#### Scenario: Baseline is complete
- **WHEN** the baseline theme is inspected
- **THEN** both its sets define every token in the contract

### Requirement: Material-free
The module SHALL NOT depend on Material libraries or read Material theme state; an app builds its theme purely by supplying contract values.

#### Scenario: No Material on the classpath
- **WHEN** the module's dependencies are resolved
- **THEN** no Material artifact is among them

### Requirement: Reduced motion
Providing a theme SHALL accept a reduced-motion flag the app computes. With the flag set, spatial springs read from the tokens SHALL NOT overshoot, and composables SHALL be able to read the flag. The module SHALL offer a composable read of the platform's reduced-motion setting that updates when the setting changes.

#### Scenario: Flag removes overshoot
- **WHEN** a theme is provided with reduced motion set and a spatial spring is read
- **THEN** its damping ratio is at least 1 and its stiffness is unchanged

#### Scenario: Flag is readable
- **WHEN** content under a theme provided with reduced motion set reads the flag
- **THEN** it is true, and false when the theme was provided without it

### Requirement: Spring without overshoot
A spring token SHALL offer a variant with the same stiffness that does not overshoot, for movement whose edges must not expose what is behind them.

#### Scenario: Overshoot removed
- **WHEN** the variant of a spring with damping ratio 0.8 is taken
- **THEN** its damping ratio is 1 and its stiffness is unchanged

#### Scenario: Already without overshoot
- **WHEN** the variant of a spring with damping ratio 1 is taken
- **THEN** it equals the original
