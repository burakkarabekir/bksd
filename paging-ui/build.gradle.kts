plugins {
    alias(libs.plugins.convention.cmp.library)
    alias(libs.plugins.convention.publish)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
    alias(libs.plugins.convention.kover)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.paging)
            api(projects.components)
            implementation(libs.androidx.paging.compose)
        }
        commonTest.dependencies {
            implementation(libs.compose.uiTest)
        }
    }
}

compose.resources {
    packageOfResClass = "com.bksd.paging.ui.generated.resources"
}
