import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

plugins {
    `kotlin-dsl`
    alias(libs.plugins.ktlint)
}

group = "com.bksd.buildlogic"

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.composeMultiplatform.gradlePlugin)
    compileOnly(libs.kover.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    compileOnly(libs.dokka.gradlePlugin)
    compileOnly(libs.ktlint.gradlePlugin)
    compileOnly(libs.room3.gradlePlugin)
    compileOnly(libs.roborazzi.gradlePlugin)
}

// A lambda written directly in the script would capture the script object, which the configuration cache rejects.
fun ktlintFilesUnder(dir: File): Spec<FileTreeElement> = Spec { it.file.startsWith(dir) }
val ktlintBuildDirFiles = ktlintFilesUnder(layout.buildDirectory.get().asFile)

// Same settings as KtlintConventionPlugin, which build-logic can't apply to itself.
ktlint {
    version.set(libs.versions.ktlint)
    outputToConsole.set(true)
    verbose.set(true)
    ignoreFailures.set(false)
    reporters {
        reporter(ReporterType.SARIF)
        reporter(ReporterType.CHECKSTYLE)
    }
    filter {
        exclude(ktlintBuildDirFiles)
    }
}

afterEvaluate {
    tasks.named("check") {
        setDependsOn(dependsOn.filterNot { (it as? NamedDomainObjectProvider<*>)?.name?.startsWith("ktlint") == true })
    }
}

tasks.validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id =
                libs.plugins.convention.kmp.library
                    .get()
                    .pluginId
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("cmpLibrary") {
            id =
                libs.plugins.convention.cmp.library
                    .get()
                    .pluginId
            implementationClass = "CmpLibraryConventionPlugin"
        }
        register("serialization") {
            id =
                libs.plugins.convention.serialization
                    .get()
                    .pluginId
            implementationClass = "SerializationConventionPlugin"
        }
        register("publish") {
            id =
                libs.plugins.convention.publish
                    .get()
                    .pluginId
            implementationClass = "PublishConventionPlugin"
        }
        register("ktlint") {
            id =
                libs.plugins.convention.ktlint
                    .get()
                    .pluginId
            implementationClass = "KtlintConventionPlugin"
        }
        register("detekt") {
            id =
                libs.plugins.convention.detekt
                    .get()
                    .pluginId
            implementationClass = "DetektConventionPlugin"
        }
        register("kover") {
            id =
                libs.plugins.convention.kover
                    .get()
                    .pluginId
            implementationClass = "KoverConventionPlugin"
        }
        register("composeRuntime") {
            id =
                libs.plugins.convention.compose.runtime
                    .get()
                    .pluginId
            implementationClass = "ComposeRuntimeConventionPlugin"
        }
        register("cmpApplication") {
            id =
                libs.plugins.convention.cmp.application
                    .get()
                    .pluginId
            implementationClass = "CmpApplicationConventionPlugin"
        }
        register("room") {
            id =
                libs.plugins.convention.room
                    .get()
                    .pluginId
            implementationClass = "RoomConventionPlugin"
        }
        register("screenshot") {
            id =
                libs.plugins.convention.screenshot
                    .get()
                    .pluginId
            implementationClass = "ScreenshotConventionPlugin"
        }
        register("androidApplication") {
            id =
                libs.plugins.convention.android.application
                    .get()
                    .pluginId
            implementationClass = "AndroidApplicationConventionPlugin"
        }
    }
}
