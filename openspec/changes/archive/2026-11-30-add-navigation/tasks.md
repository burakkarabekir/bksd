# Tasks

## 1. State keys

- [x] 1.1 Make `PendingDeepLinkKey` and `LocaleKey` non-null `String` (`""` = none), update state tests, add the cleared-pending-link persistence test; update the :state ABI dumps

## 2. Navigation module

- [x] 2.1 Add the navigation3-runtime catalog entry, create `navigation/build.gradle.kts`, register `:navigation` in settings and `:bom`; confirm `rememberSerializable`/`SavedStateConfiguration` signatures from sources
- [x] 2.2 Implement `Route`, `AppRoot`/`appRoot`, `Tab`, `RouteRegistry`/`routeRegistry`, `Navigator`, `DeepLinkInbox`
- [x] 2.3 Implement `NavStacks` (+ serializer, reconcile) and `StateNavigator`
- [x] 2.4 Implement `rememberNavigator`
- [x] 2.5 `StateNavigatorTest` and `DeepLinkDeviceTest` per the design; host + iOS pass
- [x] 2.6 ABI dumps for :navigation; `publishToMavenLocal` produces `bksd-navigation`

## 3. Navigation testing artifact

- [x] 3.1 Create `navigation/testing` with `FakeNavigator`, `NavigatorOperation` and a test; register in settings and `:bom`; ABI dumps

## 4. Documentation and integration

- [x] 4.1 AGENTS.md: current state for :navigation, DI row (Metro not adopted for 0.1), module map testing artifact
- [x] 4.2 Run every gate plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review; archiving is part of done.
