# Spec Delta

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation, compile-time guarantees about Compose code, and publishing.

## ADDED Requirements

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
