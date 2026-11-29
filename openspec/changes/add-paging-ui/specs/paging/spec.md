# Spec Delta

## Purpose

How bksd apps page remote data: building paging sources for offset and cursor APIs, when pagination ends, and how fetch failures travel as typed values.

## ADDED Requirements

### Requirement: Offset windows stay contiguous
Refreshing an offset source SHALL restart at the start offset of the page nearest the user's position, and loading earlier items SHALL fetch exactly the window ending where the earliest loaded page begins, so no item is skipped or duplicated regardless of initial and page load sizes.

#### Scenario: Refresh from the top restarts at zero
- **WHEN** the user is at the first item and refreshes after the first page loaded a larger initial size
- **THEN** the refresh fetch starts at offset zero

#### Scenario: Prepend fills the gap exactly
- **WHEN** earlier items load before a page starting at offset 60 with a load size of 20
- **THEN** the fetch requests offset 40 with limit 20
