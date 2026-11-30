# Spec Delta

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation, compile-time guarantees about Compose code, and publishing.

## ADDED Requirements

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
