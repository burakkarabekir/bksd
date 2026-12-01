# Spec Delta

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation, compile-time guarantees about Compose code, and publishing.

## ADDED Requirements

### Requirement: Public signatures carry no experimental upstream API
A public bksd declaration SHALL NOT expose a type or require an opt-in from an upstream API marked experimental. Experimental upstream APIs MAY be used behind bksd's own types.

#### Scenario: Compose Styles API
- **WHEN** a component could take an upstream experimental `Style` as a parameter
- **THEN** it does not; styling stays driven by bksd tokens and bksd's own parameters
