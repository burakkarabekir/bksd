# Spec Delta

## ADDED Requirements

### Requirement: Test-fake projects are distinguishable in an including build
A build that includes bksd as a composite build SHALL be able to depend on several `-testing` artifacts at once and receive each one's own project, and the coordinates bksd publishes SHALL stay `com.bksd:bksd-<path>`.

#### Scenario: Two fakes in one app
- **WHEN** an including build substitutes `com.bksd:bksd-foundation-testing` and `com.bksd:bksd-haptics-testing` with bksd's projects
- **THEN** each resolves to its own project and both fakes can be used in the same test source set

#### Scenario: Published coordinates
- **WHEN** a `-testing` module is published to Maven local
- **THEN** it is published under the group `com.bksd` with the artifact ID derived from its path
