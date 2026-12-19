rootProject.name = "bksd"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":bom")
include(":components")
include(":design-tokens")
include(":foundation")
include(":foundation:testing")
include(":haptics")
include(":haptics:testing")
include(":monetization")
include(":monetization:testing")
include(":navigation")
include(":navigation:testing")
include(":navigation-ui")
include(":network")
include(":notifications")
include(":paging")
include(":permissions")
include(":permissions:testing")
include(":paging-ui")
include(":realtime")
include(":realtime:testing")
include(":store:db")
include(":store:prefs")
include(":state")
include(":store:secure")
include(":store:secure:testing")

include(":sample:composeApp")
include(":sample:androidApp")
