# Spec Delta

## MODIFIED Requirements

### Requirement: Glass surface
The glass surface SHALL render its content over a fill styled only by glass tokens, clipped to a shape, with a rim from the edge highlight to the edge shade. It SHALL use the theme's glass tokens unless the caller gives the surface its own, which then apply to that surface alone. Given a backdrop that marks the content behind it, the fill SHALL blur that content under the tint; with no backdrop the fill SHALL be the tint alone. The blur library SHALL NOT appear in any public signature.

#### Scenario: Content renders with a backdrop
- **WHEN** a glass surface is given a backdrop state that marks sibling content
- **THEN** the surface's own content is displayed

#### Scenario: Content renders without a backdrop
- **WHEN** a glass surface has no backdrop
- **THEN** the surface's own content is displayed over the tint

#### Scenario: Backdrop from the composition
- **WHEN** a glass surface is composed where a backdrop is provided through the composition and none is passed
- **THEN** it uses the provided backdrop

#### Scenario: Own glass tokens
- **WHEN** a glass surface without a backdrop is given glass tokens whose tint differs from the theme's
- **THEN** its fill is the given tint, not the theme's

#### Scenario: Two surfaces on one screen
- **WHEN** one glass surface is given its own glass tokens and another beside it is given none
- **THEN** the second is styled by the theme's glass tokens
