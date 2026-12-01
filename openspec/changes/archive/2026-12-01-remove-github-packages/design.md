# Design

`PublishConventionPlugin` keeps `maven-publish`, the artifact ID rule and the POM block, and loses the `providers.gradleProperty(...)` repository block with its two constants and the `PasswordCredentials` import. With no remote repository declared, the only publish tasks left are the `...ToMavenLocal` ones. `gradle.properties` loses `bksd.githubPackagesUrl`. `.github/workflows/publish.yml` is deleted, which leaves the repository with no workflow.

Packages are deleted through the GitHub REST API (`DELETE /user/packages/maven/{name}`), one call per package, after listing them and confirming that each belongs to the `bksd` repository. This needs a token with `read:packages` and `delete:packages`, which Burak grants.

Verification: the gates, `./gradlew tasks --all` showing no `GitHubPackages` task, `publishToMavenLocal` for one module, and an empty package list afterwards.
