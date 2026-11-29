# paging Specification

## Purpose

How bksd apps page remote data: building paging sources for offset and cursor APIs, when pagination ends, and how fetch failures travel as typed values.

## Requirements

### Requirement: Offset paging
The paging module SHALL build a paging source from a fetch function taking offset and limit and returning a page of items with an optional total. Consecutive loads advance the offset by the number of items received.

#### Scenario: Pages advance by received items
- **WHEN** the first page returns a full page and the next load runs
- **THEN** the fetch is called with the offset advanced by the received item count

#### Scenario: Total ends pagination exactly
- **WHEN** a page's offset plus its item count reaches the reported total
- **THEN** pagination ends even if the page was full

#### Scenario: Short page ends pagination without a total
- **WHEN** a page returns fewer items than requested and no total
- **THEN** pagination ends

### Requirement: Cursor paging
The paging module SHALL build a paging source from a fetch function taking the previous cursor (null for the first page) and returning items with the next cursor. A null next cursor ends pagination; refresh restarts from the first page.

#### Scenario: Cursor chains
- **WHEN** a page returns a next cursor and the next load runs
- **THEN** the fetch is called with exactly that cursor

#### Scenario: Null cursor ends pagination
- **WHEN** a page returns no next cursor
- **THEN** pagination ends

### Requirement: Pager flows with defaults
The module SHALL offer one-call pager flows for both source kinds, producing a cold flow of paging data with bksd defaults: placeholders disabled and prefetch distance equal to the page size; only the page size is required.

#### Scenario: One call yields a paging flow
- **WHEN** a consumer calls the offset pager with a page size and fetch function
- **THEN** it receives a flow of paging data backed by the offset source

### Requirement: Failures travel as Fault values
A fetch returning a failure SHALL surface as a load error carrying the original fault through the foundation bridge, so UI layers can match on the typed fault. Cancellation propagates as cancellation, never as a load error.

#### Scenario: Fetch fault reaches the load error
- **WHEN** a fetch returns a failure with a specific fault
- **THEN** the load result is an error whose cause carries exactly that fault

### Requirement: Offset windows stay contiguous
Refreshing an offset source SHALL restart at the start offset of the page nearest the user's position, and loading earlier items SHALL fetch exactly the window ending where the earliest loaded page begins, so no item is skipped or duplicated regardless of initial and page load sizes.

#### Scenario: Refresh from the top restarts at zero
- **WHEN** the user is at the first item and refreshes after the first page loaded a larger initial size
- **THEN** the refresh fetch starts at offset zero

#### Scenario: Prepend fills the gap exactly
- **WHEN** earlier items load before a page starting at offset 60 with a load size of 20
- **THEN** the fetch requests offset 40 with limit 20
