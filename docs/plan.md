# bksd SDK plan (v0.1)

Status: agreed in chat on 28–29 Nov 2026. This is the source plan for the `bksd` repo until the OpenSpec specs replace it section by section.

Reference repo: `philipplackner/cardigan-mobile`, branch `16-static-analysis-setup` (commit `101e646`, 28 Nov 2026). It is a reference for patterns. bksd files are written for bksd; the repo has no license file, so its files are not copied verbatim.

## 1. Decisions

| Topic | Decision |
|---|---|
| Scope | A standalone SDK root, `bksd`. Not planned around any earlier app. |
| Naming | `bksd` is the organisation level only: Maven group and package root. Types carry no `Bksd` prefix. See section 3. |
| Targets | Android and iOS only (`iosArm64`, `iosSimulatorArm64`). |
| Repo | One Kotlin Multiplatform monorepo, one version for all modules, published under a BOM. |
| Consumer | A `sample` app inside the repo is the only consumer until 0.1. |
| Build logic | Structured like the reference repo's `build-logic`, with `com.bksd.convention.*` plugin IDs. |
| Spec workflow | OpenSpec with the `careful-planning` schema: decisions → proposal → specs → design → tasks. |
| Agent setup | `AGENTS.md` as the project system prompt (`CLAUDE.md` points to it), plus skills under `.claude/skills/`. |
| App state | AndroidX AppState (Transform + StateStore) is used directly, alpha accepted. |
| Navigation | Navigation 3. Tab-based main root. Deep links and root trees are owned by the SDK. |

## 2. Rules (go into `AGENTS.md` and `openspec/config.yaml`)

1. Android and iOS only. Code lives in `commonMain` unless a platform API forces otherwise.
2. No DI framework inside SDK modules. Constructor injection and small factory functions only.
3. Explicit API mode everywhere. Internal by default. ABI dumps are committed and checked.
4. `network`, `store-*` and `paging` expose `suspend` functions and `Flow`, and do not apply the Compose compiler. Compose `State` appears in `state`, `navigation`, `design-tokens`, `components` and the `-ui` modules.
5. Components read only design tokens. No hardcoded colors, sizes or durations. `design-tokens` does not depend on Material.
6. A feature enters an SDK only when the `sample` flow needs it.
7. Every change goes through OpenSpec. Archiving the change is part of done.
8. Every public API has a `commonTest`. Fakes, not mocks. Fakes ship in `-testing` artifacts where they help consumers.
9. A dependency is added in the change that first needs it.

## 3. Naming and Maven coordinates

| Thing | Convention | Example |
|---|---|---|
| Maven group | `com.bksd`, set once in `gradle.properties` | `com.bksd` |
| Artifact ID | `bksd-<module>`, so jar names stay unique | `com.bksd:bksd-navigation` |
| BOM | `bksd-bom` | `com.bksd:bksd-bom` |
| Gradle project path | Module name without the prefix | `:navigation`, `:store:secure` |
| Package root | `com.bksd.<module>` | `com.bksd.navigation` |
| Type names | No `Bksd` prefix; the package is the namespace | `com.bksd.navigation.Route` |
| Convention plugin IDs | `com.bksd.convention.<name>` | `com.bksd.convention.kmp.library` |
| Version | One version for every module, from `gradle.properties` | `0.1.0` |

- Public type names must not shadow Kotlin or Compose types that consumers import all the time (for example `Result` or `State`). The exact names are settled in each module's design.
- **Publishing path:** Maven local in M0, then a remote repository in M5.
  - GitHub Packages accepts any group, so `com.bksd` works as-is.
  - Maven Central needs a verified namespace. `com.bksd` requires a DNS TXT record on `bksd.com`. Without that domain, the group for Central becomes `io.github.burakkarabekir`.
  - Changing the group is a one-line change in `gradle.properties`. Packages and type names do not change.

## 4. Module map

| Artifact | Purpose | Depends on |
|---|---|---|
| `bksd-foundation` | Result and error model, dispatchers, logging, connectivity | none |
| `bksd-store-prefs` | Platform DataStore factory (file path per platform) | foundation, DataStore |
| `bksd-store-secure` | Small expect/actual API over Android Keystore and iOS Keychain | foundation |
| `bksd-store-db` | Room 3 setup helpers (builder, driver, migrations hook) | foundation, Room 3 |
| `bksd-state` | StateStore keys, DataStore persistence, Transform helpers for screen state | foundation, store-prefs, AppState |
| `bksd-network` | Ktor client factory, auth-token provider interface, retry, error mapping | foundation, Ktor |
| `bksd-paging` | Paging source factories for cursor and offset APIs | foundation, AndroidX Paging |
| `bksd-design-tokens` | Color roles, type scale, spacing, shape, motion; swappable theme | foundation, Compose runtime/ui |
| `bksd-components` | Token-only UI: buttons, fields, sheets, loading/empty/error states | design-tokens |
| `bksd-paging-ui` | Load-state rows and list helpers | paging, components |
| `bksd-navigation` | Route contract, Navigator, root trees, deep links, guards, typed results | foundation, state, Nav3 runtime |
| `bksd-navigation-ui` | `NavDisplay` host, decorators, transitions, overlay routes | navigation, design-tokens, Nav3 UI |
| `bksd-permissions` | Runtime permissions for Android and iOS (core feature, added 2026-11-29; shape settled at its own proposal) | foundation |
| `bksd-notifications` | Local and push notifications (core feature, added 2026-11-29; shape settled at its own proposal) | foundation |
| `bksd-monetization` | In-app purchases and subscription entitlements (core feature, added 2026-11-29; shape settled at its own proposal) | foundation |
| `bksd-bom` | Version alignment for all of the above | all |
| `sample` (not published) | `:sample:composeApp` (KMP library), `:sample:androidApp` (thin shell), `iosApp/` (thin SwiftUI shell) | all |

Optional later, only if `sample` or a real product needs it: `bksd-network-supabase`.

## 5. Build logic

Layout follows the reference repo: an included build `build-logic/` with a `convention` project, the version catalog shared into it, helper files (`KotlinMultiplatform`, `KotlinAndroid`, `PathUtil`, `ProjectExt`), and root `settings.gradle.kts` with repository content filtering and type-safe project accessors.

**Convention plugins in bksd**

| Plugin ID | Pattern from the reference | bksd differences |
|---|---|---|
| `com.bksd.convention.kmp.library` | AGP `com.android.kotlin.multiplatform.library`; namespace from the module path; `compileSdk`/`minSdk` from the catalog; iOS targets; default hierarchy template; host and device test builders; test stack in `commonTest` | Adds explicit API mode and ABI checks. Serialization and the Ktor mock engine are not added by default. |
| `com.bksd.convention.cmp.library` | Compose compiler and Compose Multiplatform on top of `kmp.library`; Android resources enabled; preview tooling | Material 3 becomes opt-in, so `design-tokens` stays Material-free. |
| `com.bksd.convention.serialization` | new | Opt-in serialization plugin and runtime. |
| `com.bksd.convention.room` | new | Room 3 (`androidx.room3`) with KSP for Android and both iOS targets. |
| `com.bksd.convention.publish` | new | Group and version from `gradle.properties`, artifact ID `bksd-` plus the module name, sources jar, POM metadata. |
| `com.bksd.convention.ktlint` | Opt-in `ktlintCheck` / `ktlintFormat`, never part of `check`, also covers `build-logic` | none |
| `com.bksd.convention.detekt` | Opt-in detekt, never part of `check` | No custom rule module in 0.1. |
| `com.bksd.convention.kover` | Applied only when a coverage task is requested | none |
| `com.bksd.convention.cmp.application`, `android.application` | Thin app shells | Used by `sample` only. |

**Not taken:** the feature plugin (hardwires core modules and Koin), BuildKonfig (app config), mutation testing (revisit after 0.1).

**Gates before a commit:** `:sample:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, linking the `sample` iOS framework for the simulator, and the ABI check.

## 6. Versions

**Toolchain pins to start from** (the reference repo's catalog on 28 Nov 2026; confirm against AppState alpha03 in M0):

| Tool | Version |
|---|---|
| Kotlin | 2.4.20 |
| AGP | 9.1.1 |
| Compose Multiplatform | 1.12.1 |
| Ktor | 3.6.1 |
| kotlinx-coroutines / serialization | 1.11.0 / 1.13.0 |
| ktlint / ktlint-gradle | 1.8.0 / 14.2.0 |
| detekt | 2.0.0-alpha.6 |
| Kover | 0.9.11 |
| AssertK / Turbine | 0.28.1 / 1.2.1 |
| Android SDK | minSdk 26, compileSdk 37 |

**Libraries checked on 28–29 Nov 2026:**

| Library | Version seen | Note |
|---|---|---|
| Navigation 3 (AndroidX) | 1.2.x stable | Deep-link APIs are in the runtime and are multiplatform. |
| Navigation 3 UI (JetBrains multiplatform) | 1.2.0, 24 Oct 2026 | Confirm the iOS artifact on the first `sample` iOS build. |
| AppState Transform / StateStore | 1.0.0-alpha03, 18 Nov 2026 | Core artifacts publish iOS targets; the DataStore artifact gained iOS in alpha03. Google's setup example uses Kotlin 2.4.10. Exact signatures verified from the published artifacts and sources during `add-state` (see its decisions.md Facts). |
| Room | 3.0.3 | KMP-focused rewrite, KSP only. |
| DataStore | 1.3.0 | |
| Paging | 3.5.0 | `paging-common` publishes iOS targets. Check for a newer release at setup. |
| OpenSpec | `@fission-ai/openspec` 2.2.0, Node 20.19+ | The schema and config in the repo were validated with this version. |

## 7. Spec workflow (OpenSpec, `careful-planning`)

**Schema** at `openspec/schemas/careful-planning/`, with one template per artifact:

| Artifact | File | Purpose |
|---|---|---|
| decisions | `decisions.md` | Written only after an interview: questions asked in rounds, facts looked up and recorded with their source, anything left open listed as deferred with the artifact it must be settled before. |
| proposal | `proposal.md` | Why, what changes, which capabilities are new or modified, impact. Built on the decisions. |
| specs | `specs/<capability>/spec.md` | Behaviour contract as requirements with WHEN/THEN scenarios. No class names or library choices. |
| design | `design.md` | How: context, goals and non-goals, technical decisions with alternatives, risks. For bksd it also carries the public API. |
| tasks | `tasks.md` | Numbered groups of checkbox tasks, each stating how completion is verified. |

**`openspec/config.yaml` (draft):**

```yaml
schema: careful-planning

context: |
  bksd is a Kotlin Multiplatform SDK monorepo for Android and iOS, built
  with Compose Multiplatform. It publishes libraries; the sample app in
  this repo is the only consumer until 0.1.
  Project rules, naming, module map and commands are in AGENTS.md. Read it
  before planning a change, and don't restate it here.

rules:
  proposal:
    - Name the sample-app use case that needs this change
    - Mark any change to a published signature as BREAKING
  specs:
    - One capability per SDK module
    - Describe behaviour a consumer can observe, not internals
  design:
    - Include a "Public API" section with the Kotlin signatures and KDoc this change adds or changes
    - Public types carry no Bksd prefix and do not shadow common Kotlin or Compose type names
    - Mark every expect/actual declaration and say what each platform does
    - List new dependencies and the module that owns each
  tasks:
    - Each group ends with its commonTest tasks and an ABI dump update
    - Last group: run the gates, then archive the change
```

**Capabilities (one living spec each):** `build-logic`, `foundation`, `store`, `state`, `network`, `paging`, `design-tokens`, `components`, `navigation`.

**Day to day** (OpenSpec 2.2 skill names): `/openspec-explore` → `/openspec-propose` (runs the interview first) → `/openspec-apply-change` → `/openspec-archive-change`. The skills are generated per machine with `openspec init . --tools claude --scope project`, which keeps the existing config and schema.

**Not adopted now:** the test-first variant of the schema with separate test-writer and implementer agents. It can be added later for `navigation` and `network` without changing existing specs.

## 8. Agent setup

**`AGENTS.md`** (with `CLAUDE.md` pointing to it), in this order: what bksd is; tech stack table; naming; module map and dependency rules; project decisions (state, navigation, storage, theming); public API and versioning rules; testing table; commands table and gates; git workflow; decision rules ("ask, don't assume"); open items; skill map. `AGENTS.md` wins over any skill.

**Skills under `.claude/skills/`:**

| Skill | Source | Covers |
|---|---|---|
| `careful-planning` | pattern from the reference | The interview that produces `decisions.md` |
| `openspec-*` | generated by `openspec init` / `openspec update` | explore, propose, apply, update, sync specs, archive |
| `bksd-module-structure` | adapted from the reference's module-structure skill | Modules, naming, convention plugins, catalog, adding a dependency |
| `bksd-public-api` | new | Explicit API, ABI dumps, visibility, deprecation, publishing |
| `bksd-state` | new | AppState: StateStore keys, persistence, Transform for screen state |
| `bksd-navigation` | new | Navigation 3: routes, Navigator, root trees, deep links, results |
| `bksd-components` | adapted | Token-only components, previews, accessibility, string resources |
| `bksd-error-handling` | adapted | Result and error types, safe call helpers |
| `bksd-testing` | adapted | Unit, integration (Ktor mock engine) and Compose UI tests; fakes |

Not carried over from the reference, because bksd decided differently: its navigation skill (navigation-compose), its MVI/ViewModel presentation skill, and its Koin skill.

## 9. Navigation spec (summary)

Package `com.bksd.navigation`.

**`bksd-navigation` (no UI)**
- **Route contract.** `Route : NavKey`, serializable. Each feature contributes a registration object with its routes, screen entries and deep-link matchers. The SDK aggregates the polymorphic serializers that iOS requires.
- **Navigator.** `navigate`, `back`, `popUpTo`, `replaceRoot`, `switchRoot`; single-top and double-tap guards. Screens depend on the interface. `FakeNavigator` ships in `bksd-navigation-testing`.
- **Root trees.**
  - App roots: onboarding, auth, main. The active root is derived from session state in `bksd-state`.
  - Main root: tabs. Each tab keeps its own saved back stack. Back returns to the start tab, then exits.
- **Deep links.** A registry on Nav3's `UriDeepLinkMatcher` and `DeepLinkMatcher.withBackStack`. One `handleDeepLink(uri)` entry point for Android intents, iOS URLs and notification taps. A link that arrives while logged out is stored and replayed after login.
- **Guards.** Route metadata such as `requiresAuth`, checked before a push.
- **Typed results.** A thin layer over Nav3's result event bus.

**`bksd-navigation-ui`**
- Host composable wrapping `NavDisplay`, with saveable-state and entry-scoped state decorators wired.
- Default transitions from the design-token motion values; predictive back.
- Overlay routes for dialogs and bottom sheets.

**Out of 0.1:** browser history, adaptive list-detail panes, dynamic feature modules.

## 10. State spec (summary)

Package `com.bksd.state`.

- **Shared app state** lives in StateStore keys, persisted through `statestore-datastore` on the DataStore instance from `bksd-store-prefs`.
- **Initial keys:** session, theme mode, locale, onboarding completed, pending deep link.
- **Screen state** is produced with Transform; side effects observe state with its listener API. Tests use `transform-testing`.
- Exact signatures are taken from the 1.0.0-alpha03 reference when the design for `state` is written. The AppState version is pinned and bumped deliberately.

## 11. Build order

| Milestone | Contents | Done when |
|---|---|---|
| M0 | Repo, `build-logic`, version pins, `AGENTS.md`, skills, OpenSpec init with the schema and config, publishing to Maven local, empty `sample` on both platforms | `sample` launches on Android and iOS; one empty module publishes as `com.bksd:bksd-foundation`; `openspec schema validate careful-planning` passes |
| M1 | `foundation`, `store-prefs`, `store-secure`, `state` | Theme mode persists across restarts on both platforms |
| M2 | `design-tokens`, `components` | Catalog screen in `sample` renders every component under two themes |
| M3 | `network`, `paging`, `paging-ui`, `store-db` | A paged list loads from a network API with loading, empty and error states |
| M4 | `navigation`, `navigation-ui` | Onboarding → auth → tabs works, with per-tab back stacks and a deep link into a detail screen |
| M5 | `permissions`, `notifications`, `monetization` (core features, added 2026-11-29) | Each module's acceptance is defined in its own OpenSpec change |
| M6 | BOM, ABI dumps, docs, remote publishing, tag 0.1 | A fresh project can consume `bksd` through the BOM |

M0 is set up by hand from this plan. From M1 on, each module is one OpenSpec change.

**Sample flow that drives all of it:** onboarding → login (fake auth) → tabs: Home (paged list → detail) and Settings (theme toggle) → deep link straight to a detail screen.

## 12. Open items

1. Remote repository for M5: GitHub Packages (group `com.bksd` as-is) or Maven Central (needs `bksd.com`, or the `io.github.burakkarabekir` group).
2. ~~Repo name~~ Settled 2026-11-29: `github.com/burakkarabekir/bksd`. Visibility still open.
3. ~~Data source for the `sample` list~~ Settled 2026-11-29 (add-network): dummyjson.com (`/products`, limit/skip/total pagination).
4. ~~Whether `bksd-store-db` stays in 0.1~~ Settled 2026-11-30 (add-store-db): it stays; the `sample` caches its product list in Room so the list works offline.
5. ~~Whether Kotlin 2.4.20 and Compose Multiplatform 1.12.1 work with AppState alpha03~~ Settled 2026-11-29 (add-state): they do; the pins stay.
