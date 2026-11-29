# Spec Delta

## Purpose

The token-only UI kit for bksd apps: controls, containers, feedback views, a snackbar, and screen templates, all styled exclusively by the design-tokens contract and accessible by default.

## ADDED Requirements

### Requirement: Pull-to-refresh container
The components module SHALL offer a pull-to-refresh container that wraps any vertically scrollable content: dragging down from the top reveals a token-styled indicator that tracks the pull, releasing past the threshold invokes the refresh callback once, and the indicator spins while the container is marked refreshing and settles away when it no longer is. It uses nested scroll and tokens only, with no Material dependency.

#### Scenario: Release past threshold refreshes once
- **WHEN** content at the top is pulled past the threshold and released
- **THEN** the refresh callback fires exactly once and the indicator keeps spinning while refreshing is true

#### Scenario: Short pull cancels
- **WHEN** content is pulled less than the threshold and released
- **THEN** no refresh fires and the indicator settles back
