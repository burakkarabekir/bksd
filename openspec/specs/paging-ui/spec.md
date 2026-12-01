# paging-ui Specification

## Purpose

How paged data renders in bksd apps: switching full-screen load states to the components' feedback views, inline append rows, unwrapping typed faults into wording, pull-to-refresh wiring, and reporting refresh failures over shown items.

## Requirements

### Requirement: Paged column switches refresh states
The paging-ui module SHALL offer a one-call paged column over lazy paging items that renders the loading view while the first page loads, the error view with a retry action when the first page fails, the empty view when loading settles with no items, and the item list otherwise.

#### Scenario: First page loading
- **WHEN** the refresh load is in progress and no items are present
- **THEN** the loading view fills the content area

#### Scenario: First page failure retries
- **WHEN** the refresh load failed with no items present and the error view's action is invoked
- **THEN** the paged items retry

#### Scenario: Settled and empty
- **WHEN** loading settles with zero items and pagination has ended
- **THEN** the empty view renders

### Requirement: Append rows render inline
While more items load, the list SHALL show a compact inline loading row after the last item; when an append fails, it SHALL show a compact inline row with a retry action instead, and retrying resumes appending. Append failures never replace the already-loaded list.

#### Scenario: Append failure shows inline retry
- **WHEN** items are on screen and the next page fails to load
- **THEN** the list keeps its items and ends with a retry row whose action retries the load

### Requirement: Wording defaults with fault mapping
Default empty, error and append wording SHALL come from the module's overridable string resources, and every error surface SHALL accept an optional mapper from the unwrapped fault to custom wording, falling back to the resource default when the mapper returns null.

#### Scenario: Fault reaches the mapper
- **WHEN** a load fails with a load error carrying a fault through the foundation bridge and a mapper is provided
- **THEN** the mapper receives exactly that fault and its non-null result is the shown title

### Requirement: Granular helpers compose into custom lists
The module SHALL offer lazy-list-scope helpers that render paged items and the append-state row inside a consumer-owned lazy column, so custom layouts reuse the same append behavior without the one-call column.

#### Scenario: Append row in a custom list
- **WHEN** a consumer list uses the paged-items and append-state helpers and an append is in progress
- **THEN** the same inline loading row renders as in the one-call column

### Requirement: Pull-to-refresh refreshes the paged list
When refresh is enabled on the paged column, a pull gesture past the threshold SHALL trigger a paged refresh, the indicator SHALL remain visible while the refresh load is in progress with items present, and the already-loaded list stays on screen during that refresh.

#### Scenario: Pull triggers refresh
- **WHEN** items are on screen and the user pulls past the threshold and releases
- **THEN** the paged items refresh and the indicator spins until the refresh settles

### Requirement: Refresh failure over shown items is reported
When a refresh fails while items are on screen, the paged column SHALL keep showing the items and SHALL invoke an optional consumer callback once for that failure with the unwrapped fault, leaving presentation to the app.

#### Scenario: Callback fires once with the fault
- **WHEN** items are shown and a refresh fails with a fault
- **THEN** the callback receives exactly that fault once and the items stay on screen

### Requirement: Refresh states fade into each other
The paged column SHALL fade between its loading, error, empty and list states. A change that happens right after the column first appears SHALL be immediate.

#### Scenario: First load finishes
- **WHEN** the first page arrives after the loading view has been on screen
- **THEN** the loading view fades out as the list fades in

#### Scenario: Cached items return
- **WHEN** the column appears and its items arrive within a quarter of a second
- **THEN** the list is shown without a fade
