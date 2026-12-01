# Spec Delta

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation, compile-time guarantees about Compose code, and publishing.

## ADDED Requirements

### Requirement: Breaking releases bump the minor version
Before 1.0, a release that changes or removes a published signature SHALL raise the minor version, and the changelog SHALL list each breaking change.

#### Scenario: 0.2.0
- **WHEN** the changes after 0.1.0 that alter published signatures are released
- **THEN** the version is 0.2.0 and the changelog's Changed section names every altered signature
