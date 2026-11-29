plugins {
    `java-platform`
    alias(libs.plugins.convention.publish)
}

dependencies {
    constraints {
        api(projects.foundation)
        api(projects.foundation.testing)
    }
}

publishing {
    publications {
        create<MavenPublication>("bom") {
            from(components["javaPlatform"])
        }
    }
}
