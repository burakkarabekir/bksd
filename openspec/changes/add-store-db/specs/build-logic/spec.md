# Spec Delta

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation and compile-time guarantees about Compose code.

## ADDED Requirements

### Requirement: Composable parameters are stable
Every composable in a bksd Compose module SHALL have every parameter inferred stable by the Compose compiler. A verification task SHALL fail the build when any composable parameter is not reported stable, and it is one of the gates. External types are declared stable only through the shared stability configuration file, after confirming they meet the stability contract.

#### Scenario: An unstable parameter fails the gate
- **WHEN** a composable takes a parameter whose type the compiler cannot prove stable and the stability check runs
- **THEN** the check fails naming the composable and the parameter

#### Scenario: Paged items are stable
- **WHEN** the stability check runs over the paging-ui module
- **THEN** the lazy paging items parameter of the paged column is reported stable

### Requirement: Room code generation for both platforms
The room convention plugin SHALL generate Room database code for Android and both iOS targets and export each database's schema into the module, so migrations can be verified against committed schemas.

#### Scenario: Schema exported on build
- **WHEN** a module applying the room convention compiles a database
- **THEN** the database's schema JSON for its version is written under the module's schemas directory
