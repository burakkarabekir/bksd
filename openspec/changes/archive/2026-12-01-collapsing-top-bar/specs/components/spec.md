# Spec Delta

## Purpose

The token-only UI kit for bksd apps: controls, containers, feedback views, a snackbar, and screen templates, all styled exclusively by the design-tokens contract and accessible by default.

## MODIFIED Requirements

### Requirement: Bar scroll state
The bar scroll state SHALL report a collapse fraction from 0 to 1 from the scroll its attached content consumed, and SHALL reset to 0 on request. In its default mode the fraction rises as content scrolls down over the collapse distance and falls as it scrolls up. In expand-at-top mode the fraction stays 1 until the content is back within the collapse distance of the top. The state SHALL survive its screen being restored.

#### Scenario: Unconsumed scroll is ignored
- **WHEN** content cannot scroll and a drag is not consumed
- **THEN** the fraction stays 0

#### Scenario: Scroll down collapses, scroll up expands
- **WHEN** content consumes half the collapse distance downward, then more than the distance, then the distance upward
- **THEN** the fraction is 0.5, then 1, then 0

#### Scenario: Expand at top waits for the top
- **WHEN** in expand-at-top mode content scrolls down five collapse distances and back up two
- **THEN** the fraction is still 1, and it falls only over the last collapse distance before the top

## ADDED Requirements

### Requirement: Top bar
The top bar SHALL render over a glass background that extends under the status bar. Given a bar scroll state the background SHALL be invisible at fraction 0 and fully visible at fraction 1. With a large title the bar SHALL show the title large below its row at fraction 0 and in its row at fraction 1, and expose the title to accessibility once, as a heading.

#### Scenario: Large title is announced once
- **WHEN** a large-title top bar is shown
- **THEN** exactly one node carries the title text
