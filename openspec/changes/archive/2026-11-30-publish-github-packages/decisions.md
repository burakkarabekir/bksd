# Decisions: publish-github-packages

Burak chose GitHub Packages on 2026-11-30 and asked to push the repository with the init commits squashed. The rest was decided by Claude under the standing mandate (solo, SOLID / clean architecture); no interview was run.

## Summary

bksd 0.1.0 is published to GitHub Packages at `https://maven.pkg.github.com/burakkarabekir/bksd` under the unchanged `com.bksd` group. The publish convention adds that repository from a root Gradle property with credentials that never live in the repo, and a GitHub Actions workflow publishes every module and the BOM when a `v*` tag is pushed. The local history is cleaned up (the M0 init commits squashed into one) and pushed with the `v0.1.0` tag. Plan open item 1 is closed.

## Decisions

### D1 - Repository
- **Question**: Where does 0.1.0 publish?
- **Decision**: GitHub Packages of `github.com/burakkarabekir/bksd`; group `com.bksd` and artifact IDs unchanged.
- **Alternatives**: Maven Central (needs a verified namespace: the `bksd.com` domain or `io.github.burakkarabekir`, plus signing).
- **Depends on**: -

### D2 - Build configuration
- **Question**: How does the build know the repository and credentials?
- **Decision**: The root `gradle.properties` sets `bksd.githubPackagesUrl`; the publish convention adds a Maven repository named `GitHubPackages` only when that property is set, with Gradle's `PasswordCredentials` (properties `GitHubPackagesUsername` / `GitHubPackagesPassword`, usually `ORG_GRADLE_PROJECT_*` environment variables). Builds that do not publish never need credentials; nothing secret is committed.
- **Alternatives**: Hard-coding the URL in the plugin (a second place for project coordinates); reading environment variables directly (bypasses Gradle's credential validation).
- **Depends on**: D1

### D3 - Who publishes
- **Question**: From where is a release uploaded?
- **Decision**: A GitHub Actions workflow on `v*` tag pushes, on a macOS runner (the iOS klibs need Xcode), with the workflow's `GITHUB_TOKEN` and `packages: write`. It first fails unless the tag equals `v` + `version`, then runs `checkBomCoverage` and `checkLegacyAbi`, then `publishAllPublicationsToGitHubPackagesRepository`. The full gates stay local, before every commit.
- **Alternatives**: Publishing from the laptop (needs a personal token with `write:packages` and is not reproducible); running every gate in CI (the iOS simulator tests make releases slow and flaky for no gain over the local gates).
- **Depends on**: D2

### D4 - History and push
- **Question**: What gets pushed?
- **Decision**: The ten M0 init commits (agent layer and plan through the M0 state docs) become one root commit; every later commit is kept as it is. `main` and the annotated `v0.1.0` tag are pushed; the tag moves to the commit that includes this change so the workflow exists at the tag. The local filter-branch backup ref is not pushed.
- **Alternatives**: Squashing everything into one commit (loses the per-module history the archive refers to).
- **Depends on**: D3

### D5 - Consumers
- **Question**: What does an adopter need?
- **Decision**: README documents the repository block with `credentials(PasswordCredentials::class)` and a GitHub token with `read:packages`, which GitHub Packages requires even for public packages.
- **Alternatives**: -
- **Depends on**: D1

### D6 - iOS sample run name
- **Question**: Burak noted the IDE run widget shows `sample.androidApp` but only `iosApp` for iOS. What should iOS be called?
- **Decision**: A shared Xcode scheme `sample.iosApp` (committed under `xcshareddata`), which IDEs and `xcodebuild -list` show instead of the auto-created `iosApp` scheme, matching the Android module name `sample.androidApp`. The Xcode project, target and `BksdSample.app` product keep their names.
- **Alternatives**: Renaming the Xcode project and target (churns the pbxproj and paths for no user-visible gain); renaming only the local IDE run configuration (not committed, every fresh clone shows `iosApp` again).
- **Depends on**: -

## Facts

- The GitHub repository exists, is public and was empty before the push - source: `gh repo view burakkarabekir/bksd`
- GitHub Packages Maven needs authentication for downloads, also for public packages - source: GitHub Packages documentation (Working with the Apache Maven registry)
- No license file exists; the repository is public - source: repository tree

## Out of scope

- Maven Central and artifact signing
- A CI workflow that runs the gates on every push
- Choosing a license

## Deferred

- License choice - settle before: the first external consumer
- Maven Central - settle before: consumers that cannot authenticate to GitHub
