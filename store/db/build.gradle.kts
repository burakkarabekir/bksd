plugins {
    alias(libs.plugins.convention.kmp.library)
    alias(libs.plugins.convention.room)
    alias(libs.plugins.convention.publish)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
    alias(libs.plugins.convention.kover)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.foundation)
            api(libs.room3.runtime)
            api(libs.androidx.sqlite.bundled)
        }
        commonTest.dependencies {
            implementation(projects.foundation.testing)
        }
    }
}

dependencies {
    listOf("kspAndroidHostTest", "kspIosSimulatorArm64Test", "kspIosArm64Test").forEach { configuration ->
        add(configuration, libs.room3.compiler)
    }
}
