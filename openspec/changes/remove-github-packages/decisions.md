# Decisions: remove-github-packages

On 2026-12-01 Burak saw 81 packages on GitHub (one per module and target) and asked to remove them all. Asked what to delete and what to do with publishing, Burak chose "All packages, all versions" and "Cancel it, stop publishing". The remaining details were decided by Claude under the standing mandate.

## Summary

bksd no longer publishes to GitHub Packages. The tag workflow, the `GitHubPackages` repository in the publish convention and its Gradle property are removed. Every bksd package on GitHub is deleted, so 0.1.0 and 0.2.0 stop resolving from there and 0.2.1 never appears. Until a remote repository is chosen again, bksd is consumed from Maven local.

## Decisions

### D1 - What is deleted on GitHub
- **Question**: Which packages and versions go?
- **Decision**: All bksd Maven packages on the account, every version. The deletion is permanent.
- **Alternatives**: Keeping only the latest version (the package count stays at 81).
- **Depends on**: -

### D2 - The running 0.2.1 publish
- **Question**: The run for `v0.2.1` was uploading when the request came.
- **Decision**: Cancelled during the publish step. Whatever it uploaded is deleted with the rest (D1).
- **Alternatives**: Letting it finish (pointless when everything is deleted).
- **Depends on**: D1

### D3 - Build and workflow
- **Question**: What stays of the publishing setup?
- **Decision**: `.github/workflows/publish.yml`, the `GitHubPackages` repository block in `PublishConventionPlugin` and `bksd.githubPackagesUrl` are removed. `maven-publish`, the coordinates, the POM license and `publishToMavenLocal` stay, as do `checkBomCoverage` and the BOM.
- **Alternatives**: Keeping the repository block without the workflow (dead configuration that can still upload by hand).
- **Depends on**: -

### D4 - Tags and version
- **Question**: What happens to `v0.1.0`, `v0.2.0`, `v0.2.1` and `version=0.2.1`?
- **Decision**: Unchanged. The tags mark the source of each release; public history is not rewritten. With the workflow gone, pushing a tag publishes nothing.
- **Alternatives**: Deleting the tags (rewrites public refs).
- **Depends on**: D3

### D5 - How consumers get bksd
- **Question**: What does the README tell a consumer?
- **Decision**: Build from source: `./gradlew publishToMavenLocal`, then `mavenLocal()` and the BOM. A remote repository (Maven Central is the open item) is a later change.
- **Alternatives**: JitPack or a composite build guide (new distribution paths nobody asked for).
- **Depends on**: D3

## Facts

- `v0.2.0` was published by run 46685433212; the `v0.2.1` run 46689002722 was cancelled in its publish step on 2026-12-01 - source: `gh run view`
- Deleting packages needs a token with `read:packages` and `delete:packages`; the local `gh` login has neither - source: `gh auth status`

## Out of scope

- Maven Central or any other remote repository
- Deleting or moving release tags
