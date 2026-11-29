# Spec Delta

## ADDED Requirements

### Requirement: Fault bridge for exception transports
Foundation SHALL provide an exception type carrying a Fault, for APIs that transport errors as exceptions. Wrapping and unwrapping preserve the fault value.

#### Scenario: Bridge preserves the fault
- **WHEN** a fault is wrapped in the bridge exception and read back
- **THEN** it is the same fault value
