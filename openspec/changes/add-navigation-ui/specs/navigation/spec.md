# Spec Delta

## Purpose

How bksd apps navigate: declaring routes, deriving the active root from session state, keeping per-tab back stacks, guarding pushes, handling back, applying deep links (including after a login detour), and keeping navigation state across process death.

## ADDED Requirements

### Requirement: Every tab's stack is readable
The navigator SHALL expose each tab's back stack, observable like the visible stack, so hosts can keep state for tabs that are not shown.

#### Scenario: Hidden tab stack is readable
- **WHEN** a detail is pushed in the first tab and the second tab is selected
- **THEN** the first tab's stack still reads root then detail
