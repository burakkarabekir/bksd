# Design

## Publish convention

`PublishConventionPlugin` reads `providers.gradleProperty("bksd.githubPackagesUrl")`. When present it registers `publishing.repositories.maven { name = "GitHubPackages"; url = …; credentials(PasswordCredentials::class) }`, which yields `publishAllPublicationsToGitHubPackagesRepository` in every published module and the BOM, and makes Gradle validate `GitHubPackagesUsername` / `GitHubPackagesPassword` only when a task publishing there is in the task graph.

## Workflow

`.github/workflows/publish.yml`, trigger `push: tags: ["v*"]`, `permissions: contents: read, packages: write`, one job on `macos-latest`:

1. `actions/checkout`
2. Fail unless `${GITHUB_REF_NAME#v}` equals the `version=` line of `gradle.properties`
3. `actions/setup-java` (Temurin 21) and `gradle/actions/setup-gradle`
4. `./gradlew checkBomCoverage checkLegacyAbi`
5. `./gradlew publishAllPublicationsToGitHubPackagesRepository` with `ORG_GRADLE_PROJECT_GitHubPackagesUsername: ${{ github.actor }}` and `ORG_GRADLE_PROJECT_GitHubPackagesPassword: ${{ secrets.GITHUB_TOKEN }}`

## History

The first ten commits (`chore: add agent layer and plan` through `docs: record M0 state, ABI task names and foojay resolver`) are replaced by one root commit with the tree of the tenth (`git commit-tree`), and the remaining commits are rebased onto it (`git rebase --onto`). The rewritten `HEAD` must have the same tree as before. The annotated `v0.1.0` tag is recreated on the final commit.
