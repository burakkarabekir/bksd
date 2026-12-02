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

### Requirement: Public signatures carry no experimental upstream API
A public bksd declaration SHALL NOT expose a type or require an opt-in from an upstream API marked experimental. Experimental upstream APIs MAY be used behind bksd's own types.

#### Scenario: Compose Styles API
- **WHEN** a component could take an upstream experimental `Style` as a parameter
- **THEN** it does not; styling stays driven by bksd tokens and bksd's own parameters

### Requirement: Screenshots are verified against committed baselines
A module that applies the screenshot convention SHALL keep its baseline images under `src/screenshots`, and a verification task SHALL fail when a rendered screen differs from its baseline.

#### Scenario: Unchanged UI
- **WHEN** verification runs and no rendering changed
- **THEN** it passes

#### Scenario: Changed UI
- **WHEN** a rendered screen differs from its committed baseline
- **THEN** verification fails and writes the actual image and a comparison image to the build output

### Requirement: Formatting and static analysis are gates
The formatting check and the static analysis SHALL pass for every module before a commit, without being part of the ordinary build.

#### Scenario: Unformatted code
- **WHEN** a source file does not match the formatting rules
- **THEN** the formatting check fails naming the file and position

### Requirement: API reference builds locally
One task SHALL generate an API reference site covering every published Kotlin module into the build directory.

#### Scenario: Generate
- **WHEN** the documentation task runs on the root project
- **THEN** a site with a section for each published module is written under the root build directory

### Requirement: Test-fake projects are distinguishable in an including build
A build that includes bksd as a composite build SHALL be able to depend on several `-testing` artifacts at once and receive each one's own project, and the coordinates bksd publishes SHALL stay `com.bksd:bksd-<path>`.

#### Scenario: Two fakes in one app
- **WHEN** an including build substitutes `com.bksd:bksd-foundation-testing` and `com.bksd:bksd-haptics-testing` with bksd's projects
- **THEN** each resolves to its own project and both fakes can be used in the same test source set

#### Scenario: Published coordinates
- **WHEN** a `-testing` module is published to Maven local
- **THEN** it is published under the group `com.bksd` with the artifact ID derived from its path
