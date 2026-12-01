# Spec Delta

## Purpose

How paged data renders in bksd apps: switching full-screen load states to the components' feedback views, inline append rows, unwrapping typed faults into wording, pull-to-refresh wiring, and reporting refresh failures over shown items.
## ADDED Requirements

### Requirement: Refresh states fade into each other
The paged column SHALL fade between its loading, error, empty and list states. A change that happens right after the column first appears SHALL be immediate.

#### Scenario: First load finishes
- **WHEN** the first page arrives after the loading view has been on screen
- **THEN** the loading view fades out as the list fades in

#### Scenario: Cached items return
- **WHEN** the column appears and its items arrive within a quarter of a second
- **THEN** the list is shown without a fade
