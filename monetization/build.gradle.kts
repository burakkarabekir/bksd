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
            api(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.billing)
        }
        commonTest.dependencies {
            implementation(projects.monetization.testing)
        }
    }
}
