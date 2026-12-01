# Design

`PublishConventionPlugin` applies `org.jetbrains.dokka` once the Kotlin Multiplatform plugin is present, so the BOM (a platform project) is skipped. The root build applies Dokka and adds every project whose build file applies the publish convention, except the BOM, to its `dokka` configuration, the same selection `checkBomCoverage` uses. `dokkaGenerate` on the root then produces one site with a section per module.

The gate list gains `ktlintCheck detekt`. Both conventions keep removing their tasks from `check`.
