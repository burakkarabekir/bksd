# Design

`LICENSE` at the repository root holds the MIT text unchanged apart from the year and holder. `PublishConventionPlugin` already configures `pom { name; description }` for every `MavenPublication`; it gains a `licenses` block there, so the KMP root publication, each per-target publication and the BOM's `bom` publication all carry it. Verification: generate the POM of a KMP module's root and Android publications and of the BOM and check the `<licenses>` element.
