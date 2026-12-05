# Decisions: unique-testing-project-identity

Confirmed with Burak on 2026-12-03 ("Yes, fix it", after the water app could not resolve `bksd-haptics-testing`).

## Summary

Every `-testing` artifact lives in a Gradle project named `testing`, all in the group `com.bksd`. A build that includes bksd as a composite build cannot tell them apart. Each nested `testing` project now gets its own Gradle group, while published coordinates stay exactly as they were.

## Decisions

### D1 - Fix it in bksd
- **Question**: Fix the test-fake naming clash now?
- **Decision**: Yes, in bksd.
- **Alternatives**: Later; keep local fakes in apps.
- **Why**: Apps that build against a bksd checkout need more than one fake.
- **Depends on**: -

### D2 - How (decided by Claude under Burak's mandate to proceed alone)
- **Question**: Rename the projects or change their identity another way?
- **Decision**: Keep project paths and names. A nested project named `testing` takes the group `com.bksd.<parent path>`; the publish convention pins every publication's group to the root group.
- **Alternatives**: Renaming the projects (changes paths, type-safe accessors and the artifact-ID rule).
- **Why**: Smallest change; nothing published or referenced by path moves.
- **Depends on**: D1

## Facts

- With one group, Gradle resolved the app's `com.bksd:bksd-haptics-testing` substitution to `:foundation:testing` content; after the change the app's test classpath shows `bksd-foundation-testing -> project ':bksd:foundation:testing'` and `bksd-haptics-testing -> project ':bksd:haptics:testing'` - source: `./gradlew :composeApp:dependencies` in `../mono-water-app`
- After the change `:haptics:testing` reports group `com.bksd.haptics`, `:store:secure:testing` `com.bksd.store.secure`, `:haptics` `com.bksd` - source: `./gradlew <project>:properties`
- Maven local still receives `com.bksd:bksd-haptics-testing:0.6.0`, its module file names only group `com.bksd`, and the BOM lists it under `com.bksd` - source: `~/.m2/repository/com/bksd/`

## Out of scope

- Renaming projects or artifacts; a version bump (nothing published changes).

## Deferred

- None.
