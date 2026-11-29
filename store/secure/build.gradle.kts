plugins {
    alias(libs.plugins.convention.kmp.library)
    alias(libs.plugins.convention.publish)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
    alias(libs.plugins.convention.kover)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.foundation)
        }
        commonTest.dependencies {
            implementation(projects.foundation.testing)
        }
    }
}
