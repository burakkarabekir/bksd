plugins {
    alias(libs.plugins.convention.cmp.library)
    alias(libs.plugins.convention.serialization)
    alias(libs.plugins.convention.publish)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
    alias(libs.plugins.convention.kover)
    alias(libs.plugins.convention.screenshot)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.navigation)
            api(projects.designTokens)
            api(projects.components)
            api(libs.jetbrains.navigation3.ui)
            implementation(libs.jetbrains.navigationevent.compose)
        }
        commonTest.dependencies {
            implementation(libs.compose.uiTest)
        }
    }
}
