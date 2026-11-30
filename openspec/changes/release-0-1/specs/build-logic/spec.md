# Spec Delta

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation and compile-time guarantees about Compose code.

## ADDED Requirements

### Requirement: The BOM covers every published module
A verification task SHALL fail when a module that applies the publish convention is not constrained by the BOM.

#### Scenario: Missing module fails
- **WHEN** a published module is added without a BOM constraint
- **THEN** the BOM coverage check fails naming that module
