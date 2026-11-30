# Proposal

## Why

M5's first core module. Every app needs runtime permissions, and each platform reports them differently (Android cannot tell "never asked" from "denied for good" on its own; iOS has its own authorization enums per framework). Screens should read one status, request once, and recover through settings, without platform code.

## What Changes

- New module `:permissions`, published as `com.bksd:bksd-permissions`:
  - `Permission` sealed interface with `Notifications` and `Camera` (D1)
  - `PermissionStatus.Granted` / `PermissionStatus.NotGranted(canRequest)` (D2)
  - `@Composable rememberPermissionState(permission, onResult)` returning `@Stable PermissionState` (`permission`, `status`, `request()`, `openSettings()`), re-read on resume (D3)
- New `:permissions:testing`, published as `com.bksd:bksd-permissions-testing`: `FakePermissionState` (D4)
- Catalog: JetBrains lifecycle-runtime-compose 2.11.0 (D4)
- Sample: Settings shows camera and notification access with request and open-settings actions; manifest/Info.plist entries

## Capabilities

### New Capabilities
- `permissions`: reading, requesting and recovering runtime permissions on both platforms.

### Modified Capabilities
None.

## Impact

- Code: new `permissions/`, `permissions/testing/`, settings, `:bom`, catalog, sample (Settings, Android manifest, iOS Info.plist), AGENTS.md
- Published artifacts: `bksd-permissions`, `bksd-permissions-testing` (new), `bksd-bom`
- Dependencies: androidx activity-compose (Android), JetBrains lifecycle-runtime-compose
