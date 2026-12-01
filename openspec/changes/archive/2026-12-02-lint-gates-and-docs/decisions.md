# Decisions: lint-gates-and-docs

0.5.0, which Burak asked for on 2026-12-01 ("go on with 0.5.0"). The roadmap listed Maven Central, an API docs site, and ktlint and detekt as gates. Asked about Maven Central, Burak chose "Not now"; asked where the docs live, Burak chose "Local only". The remaining details were decided by Claude under the standing mandate.

## Summary

Formatting and static analysis now block a commit like the tests do, and the whole repository passes them. The API reference for every published module can be built into a local site with one command. bksd stays build-from-source: nothing is published or hosted.

## Decisions

### D1 - No remote repository
- **Question**: Should 0.5.0 publish to Maven Central?
- **Decision**: No, and no publishing setup is added either. Burak removed the GitHub packages the day before; Maven Central releases cannot be deleted, and Lumen is the only consumer. It stays an open item.
- **Alternatives**: Preparing signing and upload without publishing (offered, not chosen).
- **Depends on**: -

### D2 - ktlint and detekt are gates
- **Question**: How do they become gates when they were deliberately kept out of `check`?
- **Decision**: `ktlintCheck` and `detekt` join the gate list that runs before every commit. They stay out of `check`, so a plain build is not slowed. Every module was formatted once with `ktlintFormat` (formatting only; no ABI change).
- **Alternatives**: Wiring them back into `check` (every `build` would lint).
- **Depends on**: -

### D3 - The one naming exception
- **Question**: The sample's `MainViewController(...)` breaks ktlint's function naming and cannot be auto-fixed.
- **Decision**: Suppressed on that function with `@Suppress("ktlint:standard:function-naming")`. The capitalised name is the Compose Multiplatform convention for the iOS entry point and is what Swift calls.
- **Alternatives**: Renaming it (breaks the convention and the Swift call site); excluding the file from ktlint (hides other findings in it).
- **Depends on**: D2

### D4 - API docs
- **Question**: How are the docs built and where do they go?
- **Decision**: Dokka 2.3.0, a new build-only dependency approved by Burak. The publish convention applies it to every Kotlin module it publishes; the root build aggregates them. `./gradlew dokkaGenerate` writes the site to `build/dokka/html`. Not hosted, not a gate.
- **Alternatives**: A GitHub Pages workflow (offered, not chosen).
- **Depends on**: -

### D5 - Version
- **Decision**: `version=0.5.0`, CHANGELOG dated 2026-12-02. No SDK API or behavior change. Tagging and pushing stay Burak's call.

## Facts

- Before this change `ktlintCheck` failed in `:foundation`, `:foundation:testing`, `:network`, `:store:prefs`, `:store:secure`, `:store:secure:testing`, the root build script and both sample modules; `detekt` passed everywhere - source: `./gradlew ktlintCheck detekt --continue` on 2026-12-01
- Dokka 2.3.0 is the latest release and generates with Kotlin 2.4.20 and the Android KMP library plugin - source: Maven Central metadata and a `dokkaGenerate` run on 2026-12-02

## Out of scope

- Hosting the docs
- Maven Central or any other remote repository
