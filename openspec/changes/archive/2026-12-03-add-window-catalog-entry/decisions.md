# Decisions: add-window-catalog-entry

Confirmed with Burak on 2026-12-03 ("Add it, build half-folded", in the water app's polish step).

## Summary

bksd's version catalog gains Jetpack WindowManager so the water app, which takes its catalog from bksd, can read a folding phone's hinge. No SDK module uses it.

## Decisions

### D1 - Add androidx.window to the catalog
- **Question**: How does the water app learn that a phone is half folded, given the catalog has no library for it?
- **Decision**: Add `androidx.window:window` to bksd's catalog, used only by the app.
- **Alternatives**: None. The hinge is only reported through this library.
- **Why**: The water app's half-folded layout (its decision D15) needs it.
- **Depends on**: -

## Facts

- The newest stable release is 1.5.1 - source: `https://dl.google.com/android/maven2/androidx/window/window/maven-metadata.xml`, read 2026-12-03

## Out of scope

- Using the library in any SDK module, or adding it to the BOM.

## Deferred

- None.
