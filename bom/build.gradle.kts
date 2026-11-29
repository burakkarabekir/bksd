plugins {
    `java-platform`
    alias(libs.plugins.convention.publish)
}

dependencies {
    constraints {
        api(projects.foundation)
        api(projects.foundation.testing)
        api(projects.store.prefs)
        api(projects.store.secure)
    }
}

publishing {
    publications {
        create<MavenPublication>("bom") {
            from(components["javaPlatform"])
        }
    }
}
