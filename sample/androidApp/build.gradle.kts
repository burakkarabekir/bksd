plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.convention.ktlint)
    alias(libs.plugins.convention.detekt)
}

dependencies {
    implementation(projects.sample.composeApp)

    implementation(libs.androidx.activity.compose)
}
