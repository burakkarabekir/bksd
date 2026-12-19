plugins {
    alias(libs.plugins.convention.cmp.application)
    alias(libs.plugins.convention.serialization)
    alias(libs.plugins.convention.room)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
    alias(libs.plugins.convention.kover)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.components)
            implementation(projects.network)
            implementation(projects.realtime)
            implementation(projects.pagingUi)
            implementation(projects.store.db)
            implementation(projects.store.secure)
            implementation(projects.state)
            implementation(projects.navigationUi)
            implementation(projects.permissions)
            implementation(projects.notifications)
            implementation(projects.haptics)
            implementation(projects.monetization)
            implementation(projects.monetization.testing)
            implementation(libs.room3.paging)
        }
    }
}
