# Spec Delta

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation, compile-time guarantees about Compose code, and publishing.

## ADDED Requirements

### Requirement: Published POMs declare the license
Every POM the publish convention generates SHALL declare the MIT license with its name and URL.

#### Scenario: Module POM carries the license
- **WHEN** the POM of a published module or the BOM is generated
- **THEN** it lists the MIT License with the URL https://opensource.org/licenses/MIT
