# Tasks

## 1. State keys

- [ ] 1.1 Make `PendingDeepLinkKey` and `LocaleKey` non-null `String` (`""` = none), update state tests, add the cleared-pending-link persistence test; update the :state ABI dumps

## 2. Navigation module

- [ ] 2.1 Add the navigation3-runtime catalog entry, create `navigation/build.gradle.kts`, register `:navigation` in settings and `:bom`; confirm `rememberSerializable`/`SavedStateConfiguration` signatures from sources
- [ ] 2.2 Implement `Route`, `AppRoot`/`appRoot`, `Tab`, `RouteRegistry`/`routeRegistry`, `Navigator`, `DeepLinkInbox`
- [ ] 2.3 Implement `NavStacks` (+ serializer, reconcile) and `StateNavigator`
- [ ] 2.4 Implement `rememberNavigator`
- [ ] 2.5 `StateNavigatorTest` and `DeepLinkDeviceTest` per the design; host + iOS pass
- [ ] 2.6 ABI dumps for :navigation; `publishToMavenLocal` produces `bksd-navigation`

## 3. Navigation testing artifact

- [ ] 3.1 Create `navigation/testing` with `FakeNavigator`, `NavigatorOperation` and a test; register in settings and `:bom`; ABI dumps

## 4. Documentation and integration

- [ ] 4.1 AGENTS.md: current state for :navigation, DI row (Metro not adopted for 0.1), module map testing artifact
- [ ] 4.2 Run every gate plus `openspec validate --strict`; all pass

## Workflow follow-up

- Archive the change after review; archiving is part of done.
