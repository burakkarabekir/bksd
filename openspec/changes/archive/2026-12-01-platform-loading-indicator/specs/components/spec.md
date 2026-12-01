# Spec Delta

## Purpose

The token-only UI kit for bksd apps: controls, containers, feedback views, a snackbar, and screen templates, all styled exclusively by the design-tokens contract and accessible by default.

## ADDED Requirements

### Requirement: Loading indicator
The kit SHALL offer an indeterminate loading indicator in two drawn styles, a rotating arc and fading ticks, announced to accessibility as indeterminate progress. The style SHALL default to the platform's (ticks on iOS, arc on Android) and be overridable for a subtree. The loading view, a loading button and the pull-to-refresh indicator SHALL use the provided style. No platform view SHALL be embedded.

#### Scenario: Platform default
- **WHEN** the platform style is resolved
- **THEN** it is the arc on Android and the ticks on iOS

#### Scenario: Announced as progress
- **WHEN** an indicator of either style is shown
- **THEN** it is exposed as indeterminate progress

#### Scenario: Override for a subtree
- **WHEN** the ticks style is provided above a loading view and a loading button
- **THEN** both show an indeterminate indicator in that style
