# Tasks

## 1. Permissions module

- [ ] 1.1 Catalog entry, `permissions/` and `permissions/testing/` build files, settings and `:bom`
- [ ] 1.2 Public types, mapping functions and their tests (host + iOS)
- [ ] 1.3 Android implementation (`RequestHistory`, state, launcher, resume refresh, settings)
- [ ] 1.4 iOS implementation (AVFoundation, UserNotifications, settings, main-thread results)
- [ ] 1.5 `FakePermissionState` + test; ABI dumps; stability gate; publish to Maven local

## 2. Sample

- [ ] 2.1 Settings rows for camera and notifications with status, request and open-settings; manifest and Info.plist entries
- [ ] 2.2 Emulator verification per the design

## 3. Documentation and integration

- [ ] 3.1 AGENTS.md current state and module map
- [ ] 3.2 Run every gate plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review; archiving is part of done.
