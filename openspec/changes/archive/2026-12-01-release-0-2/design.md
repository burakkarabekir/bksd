# Design

`gradle.properties` carries `version=0.2.0`. The publish workflow already refuses a tag that does not match it, so `v0.2.0` is the only tag that can publish this state. CHANGELOG's top entry is `0.2.0 — unreleased` until the tag is pushed; README's BOM coordinate and version line say 0.2.0 and gain a "Theme, motion and glass" section. `SettingsScreen` wraps its column in `verticalScroll` with an expand-at-top bar scroll state.
