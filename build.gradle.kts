plugins {
    // Load every plugin once in the root classloader instead of once per subproject.
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room3) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.dokka)
    alias(libs.plugins.convention.ktlint)
}

tasks.register("checkBomCoverage") {
    group = "verification"
    description = "Fails when a published module is not constrained by the BOM."
    val published =
        subprojects
            .filter {
                it.path != ":bom" && it.buildFile.exists() &&
                    it.buildFile.readText().contains("convention.publish")
            }.map { it.path }
            .toSortedSet()
    val constrained =
        Regex("""api\(projects\.([A-Za-z.]+)\)""")
            .findAll(file("bom/build.gradle.kts").readText())
            .map { match ->
                val segments = match.groupValues[1].split(".")
                ":" + segments.joinToString(":") { it.replace(Regex("([a-z])([A-Z])"), "$1-$2").lowercase() }
            }.toSortedSet()
    val missing = published - constrained
    doLast {
        if (missing.isNotEmpty()) throw GradleException("Published modules missing from the BOM: $missing")
        println("BOM covers all ${published.size} published modules")
    }
}

dependencies {
    subprojects
        .filter {
            it.path != ":bom" && it.buildFile.exists() &&
                it.buildFile.readText().contains("convention.publish")
        }.forEach { dokka(it) }
}
