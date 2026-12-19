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
            api(libs.ktor.client.core)
            api(libs.kotlinx.io.bytestring)
        }
        commonTest.dependencies {
            implementation(projects.foundation.testing)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.ktor.client.okhttp)
        }
    }
}
