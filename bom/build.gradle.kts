plugins {
    `java-platform`
    alias(libs.plugins.convention.publish)
}

dependencies {
    constraints {
        api(projects.components)
        api(projects.designTokens)
        api(projects.foundation)
        api(projects.foundation.testing)
        api(projects.monetization)
        api(projects.monetization.testing)
        api(projects.navigation)
        api(projects.navigation.testing)
        api(projects.navigationUi)
        api(projects.network)
        api(projects.haptics)
        api(projects.haptics.testing)
        api(projects.notifications)
        api(projects.paging)
        api(projects.pagingUi)
        api(projects.permissions)
        api(projects.permissions.testing)
        api(projects.realtime)
        api(projects.realtime.testing)
        api(projects.state)
        api(projects.store.db)
        api(projects.store.prefs)
        api(projects.store.secure)
        api(projects.store.secure.testing)
    }
}

publishing {
    publications {
        create<MavenPublication>("bom") {
            from(components["javaPlatform"])
        }
    }
}
