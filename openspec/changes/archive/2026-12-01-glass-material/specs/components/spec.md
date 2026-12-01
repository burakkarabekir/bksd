# Spec Delta

## Purpose

The token-only UI kit for bksd apps: controls, containers, feedback views, a snackbar, and screen templates, all styled exclusively by the design-tokens contract and accessible by default.

## ADDED Requirements

### Requirement: Glass surface
The glass surface SHALL render its content over a fill styled only by the glass tokens, clipped to a shape, with a rim from the edge highlight to the edge shade. Given a backdrop that marks the content behind it, the fill SHALL blur that content under the tint; with no backdrop the fill SHALL be the tint alone. The blur library SHALL NOT appear in any public signature.

#### Scenario: Content renders with a backdrop
- **WHEN** a glass surface is given a backdrop state that marks sibling content
- **THEN** the surface's own content is displayed

#### Scenario: Content renders without a backdrop
- **WHEN** a glass surface has no backdrop
- **THEN** the surface's own content is displayed over the tint

#### Scenario: Backdrop from the composition
- **WHEN** a glass surface is composed where a backdrop is provided through the composition and none is passed
- **THEN** it uses the provided backdrop
