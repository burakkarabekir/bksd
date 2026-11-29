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
            api(projects.store.prefs)
            api(libs.androidx.appstate.statestore)
            api(libs.androidx.appstate.statestore.datastore)
            api(libs.androidx.appstate.transform)
            api(libs.androidx.savedstate)
        }
        commonTest.dependencies {
            implementation(projects.foundation.testing)
            implementation(libs.androidx.appstate.transform.testing)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
