# Decisions: add-datetime-catalog-entry

Confirmed with Burak on 2026-12-03 (in the water app's `add-logging` interview, D5).

## Summary

bksd's version catalog gains kotlinx-datetime so the water app, which takes its catalog from bksd, can compute local days. No SDK module uses it.

## Decisions

### D1 - Add kotlinx-datetime to the catalog
- **Question**: How does the water app work out an entry's local day, given the catalog has no date library?
- **Decision**: Add kotlinx-datetime to bksd's catalog, used only by the app.
- **Alternatives**: Platform code behind expect/actual in the app.
- **Why**: Later app changes need dates too.
- **Depends on**: -

## Facts

- kotlinx-datetime's newest stable release is 0.8.0 - source: `https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-datetime/maven-metadata.xml`, read 2026-12-03

## Out of scope

- Using the library in any SDK module, or adding it to the BOM.

## Deferred

- None.
