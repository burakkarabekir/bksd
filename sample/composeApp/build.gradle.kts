plugins {
    alias(libs.plugins.convention.cmp.application)
    alias(libs.plugins.convention.serialization)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
    alias(libs.plugins.convention.kover)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.components)
            implementation(projects.network)
            implementation(projects.pagingUi)
        }
    }
}
