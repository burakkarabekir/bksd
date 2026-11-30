# Decisions: add-mit-license

Burak asked for an MIT license on 2026-11-30. The details were decided by Claude under the standing mandate; no interview was run.

## Summary

bksd is licensed under MIT. A `LICENSE` file at the repository root holds the standard MIT text with the copyright line "Copyright (c) 2026 Burak Karabekir", and every published POM declares the license so build tools and license scanners see it. 0.1.0 is already published and immutable, so its POMs carry no license element; the next release is the first with one. The repository license covers 0.1.0's code from now on.

## Decisions

### D1 - License text and holder
- **Question**: Which text and copyright line?
- **Decision**: The standard MIT text (as GitHub's license picker and opensource.org publish it), "Copyright (c) 2026 Burak Karabekir", in `LICENSE` at the root, so GitHub detects it.
- **Alternatives**: A per-file license header (adds a comment to every file, which the project rules forbid).
- **Depends on**: -

### D2 - Published metadata
- **Question**: Do the artifacts state the license?
- **Decision**: The publish convention adds `licenses { license { name = "MIT License"; url = "https://opensource.org/licenses/MIT" } }` to every POM, the BOM included. 0.1.0 is not republished (GitHub Packages versions are immutable); the license element arrives with the next version.
- **Alternatives**: Republishing 0.1.0 (not possible without deleting the package versions).
- **Depends on**: D1

## Facts

- 0.1.0 was published on 2026-11-30 without a license element in its POMs - source: `PublishConventionPlugin` at the `v0.1.0` tag

## Out of scope

- License headers in source files
- Third-party license notices (dependencies keep their own licenses; no dependency is vendored)
