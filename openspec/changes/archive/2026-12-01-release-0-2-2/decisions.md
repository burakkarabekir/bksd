# Decisions: release-0-2-2

On 2026-12-01 Burak asked to "keep working on 0.2.2 and go on with the next milestone 0.3.0, also take a look at Jetpack Compose Styles API". 0.2.2 was proposed as the release that closes what 0.2 left unchecked. Decided by Claude under the standing mandate.

## Summary

0.2.2 changes no SDK code. It fixes the sample's catalog screen, records the checks that 0.2.0 left open and what still cannot be checked here, records the decision on the Compose Styles API, and carries the removal of GitHub Packages publishing (change `remove-github-packages`).

## Decisions

### D1 - Catalog under the tab bar
- **Question**: The component catalog applies its own theme, so the shell's tab bar kept the app theme over the catalog's page.
- **Decision**: The sample hides the tab bar while the catalog is the top route. The catalog is a theme playground and keeps its own theme switch.
- **Alternatives**: Driving the app theme from the catalog (the catalog would change the persisted theme mode); re-providing the theme around the bar (the bar lives outside the catalog's composition).
- **Depends on**: -

### D2 - Checks done and not done
- **Question**: Which of 0.2.0's unchecked items are closed?
- **Decision**: Checked on 2026-12-01: iOS edge-swipe back on the simulator (pops the catalog and the tab bar returns); the Android sample with animations removed (`animator_duration_scale` 0) on the Pixel_10a emulator: the tab bar minimizes into three pieces, the top bar collapses, tab switch and back reach their end states. Not checked, and kept as open items: reduced motion on iOS, blur cost on a low-end Android phone, the tint-only fallback below Android 12 (no system image below API 35 is installed; downloading one needs Burak's go-ahead), any physical device.
- **Alternatives**: -
- **Depends on**: -

### D3 - Compose Styles API
- **Question**: Should bksd components adopt `androidx.compose.foundation.style` (`Style`, `Modifier.styleable`)?
- **Decision**: Not now. bksd keeps its token-driven components and hand-written state animation. Revisit when Compose Multiplatform ships the `StyleResolver` design as non-deprecated, and only behind bksd's own types, never in a public signature.
- **Alternatives**: Adopting `Style` internally on CMP 1.12.1 (written against a shape that upstream is replacing); a public `style: Style` parameter (forces an experimental opt-in on every consumer and breaks binary compatibility when upstream changes).
- **Depends on**: -

### D4 - Manual publish trigger
- **Question**: The roadmap listed a manual trigger for the publish workflow.
- **Decision**: Dropped; the workflow no longer exists.
- **Depends on**: change `remove-github-packages`

## Facts

- The Styles API is experimental (`@ExperimentalFoundationStyleApi`), present in CMP 1.12.1 commonMain and the iOS klib - source: the CMP 1.12.1 foundation artifacts in the Gradle cache
- Foundation 1.12.0-alpha03 broke its binary compatibility; 1.13 adds `CommonStyle` / `StyleResolver`; 1.14.0-alpha01 deprecates `styleable()`, `Style` and `StyleScope` - source: https://developer.android.com/jetpack/androidx/releases/compose-foundation (read through a summarising fetch on 2026-12-01)
- `Style` carries no stability annotation in 1.12.1, and its `animate` takes `AnimationSpec<Float>` only - source: same artifacts

## Out of scope

- Any SDK API or behavior change
- Tagging and pushing (Burak's call each time)
