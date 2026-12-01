# Spec Delta

## Purpose

The token-only UI kit for bksd apps: controls, containers, feedback views, a snackbar, and screen templates, all styled exclusively by the design-tokens contract and accessible by default.

## MODIFIED Requirements

### Requirement: Containers
The card SHALL clip and style its content by shape and surface tokens; the top bar SHALL render a title with optional navigation and action slots; the sheet surface SHALL render a token-styled sheet visual (hosting and gestures arrive with navigation-ui); the alert dialog SHALL render title, message and confirm/optional-dismiss actions over a scrim and report dismiss requests.

#### Scenario: Dialog confirm
- **WHEN** the alert dialog's confirm action is clicked
- **THEN** the confirm callback is invoked

## ADDED Requirements

### Requirement: Screen scaffold
The screen scaffold SHALL draw its content over the whole screen, under an optional top bar, bottom bar and snackbar host, and hand the content the padding that clears them: a bar's height, or the system-bar inset where there is no bar. The padding SHALL be published to descendants, a nested scaffold SHALL keep the outer padding on edges where it has no bar, and bars SHALL receive the content as their glass backdrop.

#### Scenario: Padding matches the bars
- **WHEN** a scaffold has a 40dp top bar and a 70dp bottom bar
- **THEN** its content receives 40dp top and 70dp bottom padding

#### Scenario: Nested scaffold inherits
- **WHEN** a scaffold with a 40dp top bar is nested in a scaffold with a 70dp bottom bar
- **THEN** the inner content receives 40dp top and 70dp bottom padding

#### Scenario: Slots are placed
- **WHEN** a scaffold has a top bar, content and a snackbar host
- **THEN** all three are present

### Requirement: Bar scroll state
The bar scroll state SHALL report a collapse fraction from 0 to 1 that rises as attached content scrolls down over the collapse distance and falls as it scrolls up, counting only scroll the content consumed, and SHALL reset to 0 on request.

#### Scenario: Unconsumed scroll is ignored
- **WHEN** content cannot scroll and a drag is not consumed
- **THEN** the fraction stays 0

#### Scenario: Scroll down collapses, scroll up expands
- **WHEN** content consumes half the collapse distance downward, then more than the distance, then the distance upward
- **THEN** the fraction is 0.5, then 1, then 0
