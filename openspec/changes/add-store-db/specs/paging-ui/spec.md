# Spec Delta

## Purpose

How paged data renders in bksd apps: switching full-screen load states to the components' feedback views, inline append rows, unwrapping typed faults into wording, pull-to-refresh wiring, and reporting refresh failures over shown items.

## ADDED Requirements

### Requirement: Refresh failure over shown items is reported
When a refresh fails while items are on screen, the paged column SHALL keep showing the items and SHALL invoke an optional consumer callback once for that failure with the unwrapped fault, leaving presentation to the app.

#### Scenario: Callback fires once with the fault
- **WHEN** items are shown and a refresh fails with a fault
- **THEN** the callback receives exactly that fault once and the items stay on screen
