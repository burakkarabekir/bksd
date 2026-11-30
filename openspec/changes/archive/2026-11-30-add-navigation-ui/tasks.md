# Tasks

## 1. Supporting API in existing modules

- [x] 1.1 `Navigator.stackOf(tab)` in :navigation (+ test) and `FakeNavigator`; ABI dumps
- [x] 1.2 `AlertDialogContent` in :components (`AlertDialog` composes it) + UI test; ABI dumps
- [x] 1.3 `appStateDataStore` factories and `StateStore.awaitRestored` in :state + test; ABI dumps

## 2. navigation-ui module

- [x] 2.1 Catalog entries, `navigation-ui/build.gradle.kts`, settings and `:bom` registration; confirm decorator and back-handler signatures from sources
- [x] 2.2 `NavHost` with per-tab decorated entries, token transitions, result bus and start-tab back handler
- [x] 2.3 `SheetSceneStrategy`, `SheetScene`, `SheetContainer` with enter/exit animation, scrim and drag-to-dismiss
- [x] 2.4 `TabBar`
- [x] 2.5 `NavHostUiTest` per the design; ABI dumps; `checkComposeStability`; `publishToMavenLocal`

## 3. Sample M4 flow

- [x] 3.1 Routes, registry, tabs, dependencies (state store, data store, inbox) on both platforms, splash until restored, theme from state
- [x] 3.2 Onboarding, login, products → detail, settings, catalog, logout dialog, about sheet screens (Root/Screen, previews)
- [x] 3.3 Platform deep links: Android intent filter + activity, iOS URL scheme + `onOpenURL`
- [x] 3.4 Emulator verification of the full flow per the design

## 4. Documentation and integration

- [x] 4.1 AGENTS.md current state (M4 done), module map
- [x] 4.2 Run every gate plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review; archiving is part of done.
