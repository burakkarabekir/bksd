package com.bksd.convention

import org.gradle.api.Project
import java.util.Locale

private const val PACKAGE_ROOT = "com.bksd"
private const val ARTIFACT_PREFIX = "bksd"

/**
 * Derives the package / namespace from the module path, e.g.
 * `:store:prefs` → `com.bksd.store.prefs` and `:paging-ui` → `com.bksd.paging.ui`.
 */
fun Project.pathToPackageName(): String {
    val relativePackageName =
        path
            .replace(':', '.')
            .replace('-', '.')
            .lowercase()
    return "$PACKAGE_ROOT$relativePackageName"
}

/**
 * Derives the Maven artifact ID from the module path, e.g. `:store:prefs` → `bksd-store-prefs`.
 */
fun Project.pathToArtifactId(): String =
    ARTIFACT_PREFIX +
        path
            .replace(':', '-')
            .lowercase()

/**
 * Derives an iOS framework name from the module path, e.g. `:sample:composeApp` → `SampleComposeApp`.
 */
fun Project.pathToFrameworkName(): String {
    val parts = path.split(":", "-", "_", " ")
    return parts.joinToString("") { part ->
        part.replaceFirstChar { it.titlecase(Locale.ROOT) }
    }
}
