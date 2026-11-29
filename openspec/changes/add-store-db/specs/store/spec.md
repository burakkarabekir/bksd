# Spec Delta

## Purpose

Local storage for bksd consumers: creating and sharing platform-correct preference stores, secure storage, and database setup.

## ADDED Requirements

### Requirement: Database builder creation
The store:db module SHALL create a Room database builder for a database class from an absolute file path in common code, and from a database name on each platform resolving to the platform's standard database location. The builder is Room's own, so consumers add migrations and callbacks before building.

#### Scenario: Built database round-trips rows
- **WHEN** a consumer builds a database from the builder, inserts a row, closes it and builds again on the same path
- **THEN** the row is read back

### Requirement: Uniform driver and injectable dispatch
Builders SHALL use the bundled SQLite driver on every platform and run queries on the io dispatcher of an injectable dispatcher provider.

#### Scenario: Queries run on the injected dispatcher
- **WHEN** a builder is created with a dispatcher provider and the built database runs a query
- **THEN** the query executes on that provider's io dispatcher

### Requirement: No silent data loss on schema change
Builders SHALL NOT enable destructive migration fallback. Opening a database whose stored schema version has no migration path fails with an error instead of deleting data, unless the consumer explicitly enabled destructive fallback on the builder.

#### Scenario: Missing migration fails loudly
- **WHEN** a database file at version 1 is opened by a version 2 database with no migration
- **THEN** opening fails and the version 1 rows remain on disk
