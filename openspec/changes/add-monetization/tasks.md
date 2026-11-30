# Tasks

## 1. Monetization module

- [ ] 1.1 Catalog entry, `monetization/` and `monetization/testing/` build files, settings and `:bom`
- [ ] 1.2 Common model, `Store`, `Entitlements`; `FakeStore`; `EntitlementsTest`, `FakeStoreTest` (host + iOS)
- [ ] 1.3 Play Billing adapter and `billingFault` + host test
- [ ] 1.4 StoreKit 1 adapter and `storeKitFault` + iOS test
- [ ] 1.5 ABI dumps; publish to Maven local

## 2. Sample

- [ ] 2.1 Premium screen on the demo store (products, buy, restore, entitlement) and "Check Google Play"
- [ ] 2.2 Emulator verification per the design

## 3. Documentation and integration

- [ ] 3.1 AGENTS.md current state and module map
- [ ] 3.2 Run every gate plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review; archiving is part of done.
