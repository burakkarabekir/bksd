package com.bksd.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

internal fun Project.configureKotlinMultiplatform() {
    extensions.configure<KotlinMultiplatformExtension> {
        explicitApi()

        // In Kotlin 2.4 invoking the abiValidation block is what enables validation.
        @OptIn(ExperimentalAbiValidation::class)
        abiValidation {
        }

        extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
            namespace = pathToPackageName()
            compileSdk {
                version =
                    release(libs.versionInt("projectCompileSdkVersion")) {
                        minorApiLevel = libs.versionInt("projectCompileSdkMinorVersion")
                    }
            }
            minSdk = libs.versionInt("projectMinSdkVersion")

            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }

            withHostTestBuilder {}.configure {
                isReturnDefaultValues = true
            }
            withDeviceTestBuilder {
                sourceSetTreeName = "test"
            }.configure {
                instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
        }

        iosArm64()
        iosSimulatorArm64()

        applyDefaultHierarchyTemplate()

        compilerOptions {
            freeCompilerArgs.add("-Xexpect-actual-classes")
        }
    }

    // Only the Android host JVM run is filtered; iOS and device test tasks aren't of type Test.
    tasks.withType<Test>().configureEach {
        filter {
            excludeTestsMatching("*UiTest")
            excludeTestsMatching("*DeviceTest")
            isFailOnNoMatchingTests = false
        }
    }
}
