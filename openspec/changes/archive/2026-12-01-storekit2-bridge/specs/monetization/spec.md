# Spec Delta

## Purpose

How bksd apps sell features: listing store products, purchasing and restoring them, and deriving entitlements from what the store reports as owned.

## ADDED Requirements

### Requirement: App Store through StoreKit 2
On iOS a store SHALL be creatable from a bridge the app implements in Swift, and bksd SHALL ship such an implementation as source. That store SHALL report products, purchases and owned purchases with the same models and faults as every other store, and the store created without a bridge SHALL keep working.

#### Scenario: Purchase through the bridge
- **WHEN** a product is purchased on a store created from a bridge
- **THEN** the bridge is asked for that product id and its verified purchase is returned

#### Scenario: Sheet closed
- **WHEN** the bridge reports that the user cancelled
- **THEN** the purchase fails as cancelled

#### Scenario: Unknown product id
- **WHEN** products are requested and the bridge leaves one id out
- **THEN** the call fails naming that id as not found
