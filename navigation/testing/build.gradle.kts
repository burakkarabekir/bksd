plugins {
    alias(libs.plugins.convention.compose.runtime)
    alias(libs.plugins.convention.serialization)
    alias(libs.plugins.convention.publish)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
    alias(libs.plugins.convention.kover)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.navigation)
        }
    }
}
