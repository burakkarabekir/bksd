# Spec Delta

## ADDED Requirements

### Requirement: Typed store creation
The store module SHALL create a typed store from an explicit file path and a value serializer that defines the default value. Typed stores share the preference stores' guarantees: one cached instance per resolved path, work on an injectable dispatcher provider's io dispatcher.

#### Scenario: Typed round trip
- **WHEN** a typed value is written through a typed store and read back
- **THEN** the read yields the written value

#### Scenario: One typed instance per path
- **WHEN** a typed store is created twice for the same path
- **THEN** both calls return the same instance

### Requirement: Typed store corruption resets to the serializer default
When a typed store's file cannot be read with its serializer, the store SHALL replace the content with the serializer's default value instead of failing reads.

#### Scenario: Corrupted typed file is replaced
- **WHEN** the file contains bytes the serializer cannot read and the store is read
- **THEN** the read yields the serializer's default value and no error reaches the consumer
