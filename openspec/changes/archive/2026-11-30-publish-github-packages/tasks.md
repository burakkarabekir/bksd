# Tasks

## 1. Publishing

- [x] 1.1 `bksd.githubPackagesUrl` and the `GitHubPackages` repository in the publish convention
- [x] 1.2 Tag-triggered publish workflow with the version check and release checks
- [x] 1.3 Shared Xcode scheme `sample.iosApp`; the iOS sample builds through it

## 2. Documentation

- [x] 2.1 README getting started, CHANGELOG, AGENTS.md; close plan open item 1

## 3. Integration

- [x] 3.1 Run every gate plus `checkBomCoverage`, a dry run of the publish task, and `openspec validate --strict`; all pass
- [x] 3.2 Archive and commit; squash the M0 commits; recreate `v0.1.0`
- [x] 3.3 Push `main` and `v0.1.0` to trigger the publish workflow

## Workflow follow-up

- Archiving is part of done. A dry run cannot prove the upload; the first tag push does.
