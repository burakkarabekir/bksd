# build-logic Specification

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation, compile-time guarantees about Compose code, and publishing.

## Requirements

### Requirement: Composable parameters are stable
Every restartable composable in a bksd Compose module SHALL have every parameter inferred stable by the Compose compiler. A verification task SHALL fail the build when any such parameter is not reported stable, judging a full non-incremental compile, and it is one of the gates. External types reach stability only through a bksd stable wrapper or, when not compiled by the Compose compiler, the shared stability configuration file, after confirming they meet the stability contract.

#### Scenario: An unstable parameter fails the gate
- **WHEN** a composable takes a parameter whose type the compiler cannot prove stable and the stability check runs
- **THEN** the check fails naming the composable and the parameter

#### Scenario: Paged items are stable
- **WHEN** the stability check runs over the paging-ui module
- **THEN** the paged-items parameter of the paged column is reported stable

### Requirement: Room code generation for both platforms
The room convention plugin SHALL generate Room database code for Android and both iOS targets and export each database's schema into the module, so migrations can be verified against committed schemas.

#### Scenario: Schema exported on build
- **WHEN** a module applying the room convention compiles a database
- **THEN** the database's schema JSON for its version is written under the module's schemas directory

### Requirement: The BOM covers every published module
A verification task SHALL fail when a module that applies the publish convention is not constrained by the BOM.

#### Scenario: Missing module fails
- **WHEN** a published module is added without a BOM constraint
- **THEN** the BOM coverage check fails naming that module

### Requirement: Releases publish to GitHub Packages
The publish convention SHALL add the GitHub Packages repository named in the root Gradle properties, with credentials supplied only through Gradle properties or the environment. Pushing a version tag SHALL publish every published module and the BOM there, after checking that the tag matches the project version and that the BOM coverage and ABI checks pass.

#### Scenario: A version tag publishes
- **WHEN** the tag `v` followed by the project version is pushed
- **THEN** every module applying the publish convention and the BOM are published to GitHub Packages

#### Scenario: A mismatched tag publishes nothing
- **WHEN** a `v*` tag that differs from the project version is pushed
- **THEN** the workflow fails before publishing

#### Scenario: Builds without credentials still work
- **WHEN** a build runs that does not publish to GitHub Packages and no credentials are set
- **THEN** the build succeeds

### Requirement: Published POMs declare the license
Every POM the publish convention generates SHALL declare the MIT license with its name and URL.

#### Scenario: Module POM carries the license
- **WHEN** the POM of a published module or the BOM is generated
- **THEN** it lists the MIT License with the URL https://opensource.org/licenses/MIT

### Requirement: Breaking releases bump the minor version
Before 1.0, a release that changes or removes a published signature SHALL raise the minor version, and the changelog SHALL list each breaking change.

#### Scenario: 0.2.0
- **WHEN** the changes after 0.1.0 that alter published signatures are released
- **THEN** the version is 0.2.0 and the changelog's Changed section names every altered signature
