# Spec Delta

## Purpose

How bksd apps page remote data: building paging sources for offset and cursor APIs, when pagination ends, how fetch failures travel as typed values, and caching pages locally.

## ADDED Requirements

### Requirement: Cached offset pager
The paging module SHALL offer a one-call pager that pages from a local cache while filling it from an offset API, without depending on any database library. A refresh replaces the cache with the first remote page; each append fetches from the remote offset equal to the cached item count and adds that page; pagination ends by the same total-or-short-page rule as offset paging.

#### Scenario: Refresh replaces the cache
- **WHEN** the cached pager refreshes and the fetch succeeds
- **THEN** the cache writer is called with the first page and a replace flag, and the list shows the cached rows

#### Scenario: Append continues from the cached count
- **WHEN** the cache holds 60 items and the list reaches its end
- **THEN** the fetch is called with offset 60

### Requirement: Cache refreshes on every open
Opening a cached pager SHALL show cached items immediately and start a remote refresh at the same time.

#### Scenario: Cached rows show while refreshing
- **WHEN** a cached pager opens with rows already cached
- **THEN** the cached rows are emitted and a refresh fetch starts

### Requirement: Cached pager failures keep the cache
A failed remote fetch SHALL surface as a load error carrying the original fault and SHALL leave cached items untouched.

#### Scenario: Offline refresh keeps cached rows
- **WHEN** a refresh fetch fails while rows are cached
- **THEN** the cached rows remain available and the refresh load state carries the fault
