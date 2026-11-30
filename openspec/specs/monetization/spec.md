# monetization Specification

## Purpose

How bksd apps sell features: listing store products, purchasing and restoring them, and deriving entitlements from what the store reports as owned.

## Requirements

### Requirement: Products and purchases with typed faults
The store abstraction SHALL list products by id with their store-formatted price, purchase a product, and report owned purchases, failing with typed faults for unavailable billing, cancellation, unknown products, already-owned products, network problems and other errors.

#### Scenario: Unknown product
- **WHEN** the app requests a product id the store does not know
- **THEN** that product is reported not found rather than silently dropped

#### Scenario: Cancelled purchase
- **WHEN** the user cancels the purchase sheet
- **THEN** the purchase fails with a cancelled fault

### Requirement: Entitlements follow owned purchases
Entitlements SHALL be exactly the configured entitlement ids of completed owned purchases; pending purchases grant nothing; a completed purchase activates its entitlement immediately, and refreshing re-derives the set from the store.

#### Scenario: Purchase unlocks
- **WHEN** the user completes the purchase of a product granting "premium"
- **THEN** the active entitlements contain "premium"

#### Scenario: Pending grants nothing
- **WHEN** the store reports a pending purchase of that product
- **THEN** "premium" is not active

### Requirement: Published store fake
A published fake store SHALL let tests configure products, owned purchases and the next purchase result.

#### Scenario: Fake purchase result
- **WHEN** a test configures the fake to cancel the next purchase
- **THEN** purchasing fails with a cancelled fault
