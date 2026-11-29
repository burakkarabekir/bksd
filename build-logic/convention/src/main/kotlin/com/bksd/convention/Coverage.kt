package com.bksd.convention

import org.gradle.api.Project

/**
 * True when the requested task names ask for coverage: any `kover*` task, matched on the last
 * path segment. Abbreviated names don't match.
 */
internal val Project.isCoverageRequested: Boolean
    get() =
        gradle.startParameter.taskNames.any {
            it.substringAfterLast(':').startsWith("kover")
        }
