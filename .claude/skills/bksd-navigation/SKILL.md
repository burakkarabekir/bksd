---
name: bksd-navigation
description: Navigation in bksd on Navigation 3 - routes, the Navigator, app roots and tab back stacks, deep links, guards, typed results and the navigation host. Use when adding a route or screen, navigating, handling a deep link, passing a result back, or working in the navigation or navigation-ui modules.
---

# bksd navigation (Navigation 3)

Navigation 3 gives the app a back stack it owns: a list of keys that the UI observes. bksd wraps it so that features don't touch Navigation 3 types, deep links and root trees work the same in every app, and navigation can be tested without a UI.

## Check the API before writing code

Navigation 3 is under active development. Read the pinned versions in `gradle/libs.versions.toml`, then the Navigation 3 release notes and the Compose Multiplatform Navigation 3 page for those versions. The names used below (`NavKey`, `NavBackStack`, `rememberNavBackStack`, `SavedStateConfiguration`, `NavDisplay`, `UriDeepLinkMatcher`, `DeepLinkMatcher.withBackStack`, `DeepLinkRequest`, `DeepLinkUri`, the result event bus) are from 1.2.0. Confirm signatures before using them.

## Two modules

- `:navigation` has no UI. It holds the route contract, the Navigator, root trees, deep links, guards and results. It depends on the Navigation 3 runtime only.
- `:navigation-ui` has the host composable around `NavDisplay`, the entry decorators, transitions and overlay routes.

## Routes

- A route is a `@Serializable` type that implements `com.bksd.navigation.Route`, which extends `NavKey`. Use `data object` for routes without arguments and `data class` for routes with them.
- Route arguments are IDs and small values. Never pass a loaded model through a route.
- Each feature exposes one registration object that contributes its routes, its screen entries and its deep-link matchers.
- On iOS there is no reflection-based serialization, so every route subtype has to be registered for polymorphic serialization of `NavKey`. The registration object does this. A route that isn't registered works on Android and crashes on iOS, so add an iOS test for every new route.

## Navigator

- Screens and their state logic depend on the `Navigator` interface: `navigate`, `back`, `popUpTo`, `replaceRoot`, `switchRoot`.
- Nothing outside `:navigation` and `:navigation-ui` mutates a back stack directly.
- Navigating to the route already on top is a no-op.
- Tests use `FakeNavigator` from the `-testing` artifact and assert on the recorded calls.

## Root trees

- **App roots** are onboarding, auth and main. The active root is derived from the session key in `:state`. Code doesn't navigate "to login". It changes the session, and the root follows.
- **The main root is tab-based.** Each tab has its own back stack, saved and restored. Selecting the current tab pops it to its start route. Back from a tab's start route goes to the start tab, and back from there exits.

## Deep links

- Each route that can be linked declares a URI pattern in its feature's registration, with a matcher that builds the back stack behind it.
- There is one entry point, `handleDeepLink(uri)`. The Android activity calls it for intents, the iOS shell calls it for URLs, and notification taps go through it too.
- If the route requires a session and there is none, the link is stored in the pending-deep-link key in `:state` and replayed after login.
- An unknown or malformed link is ignored and logged. It never crashes and never navigates.

## Guards and results

- A route can declare metadata such as `requiresAuth`. The Navigator checks guards before a push.
- A screen returns a result through the typed result API in `:navigation`, never through a shared mutable object or a StateStore key.

## Host

- The app calls one host composable from `:navigation-ui`. It wires saveable state per entry, entry-scoped state holders, transitions from the motion tokens in `design-tokens`, and predictive back.
- Dialogs and bottom sheets are routes shown as overlays.
- Not in 0.1: browser history, adaptive list-detail panes, dynamic feature modules.
