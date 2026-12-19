plugins {
    alias(libs.plugins.convention.cmp.library)
    alias(libs.plugins.convention.publish)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
    alias(libs.plugins.convention.kover)
    alias(libs.plugins.convention.screenshot)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.designTokens)
            api(libs.kotlinx.collections.immutable)
            implementation(libs.compose.materialRipple)
            implementation(libs.haze)
            implementation(libs.haze.blur)
        }
        commonTest.dependencies {
            implementation(libs.compose.uiTest)
        }
    }
}
