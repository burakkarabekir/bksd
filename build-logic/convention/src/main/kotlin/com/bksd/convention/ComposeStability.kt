package com.bksd.convention

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

private const val REPORTS_DIR = "compose_reports"
private const val STABILITY_CONFIG = "build-logic/convention/compose-stability.conf"

internal fun Project.configureComposeStability() {
    val reports = layout.buildDirectory.dir(REPORTS_DIR)
    extensions.configure<ComposeCompilerGradlePluginExtension> {
        stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file(STABILITY_CONFIG))
        reportsDestination.set(reports)
        metricsDestination.set(reports)
    }
    val stabilityCheckRequested =
        gradle.startParameter.taskNames.any { it.substringAfterLast(":") == "checkComposeStability" }
    if (stabilityCheckRequested) {
        val reportsDir = reports.get().asFile
        tasks.withType<KotlinCompile>().matching { it.name == "compileAndroidMain" }.configureEach {
            incremental = false
            outputs.upToDateWhen { false }
            doFirst { reportsDir.deleteRecursively() }
        }
    }
    tasks.register<CheckComposeStabilityTask>("checkComposeStability") {
        group = "verification"
        description = "Fails when a composable parameter is not inferred stable."
        dependsOn("compileAndroidMain")
        reportFiles.from(reports.map { dir -> dir.asFileTree.matching { include("*-composables.txt") } })
    }
}

abstract class CheckComposeStabilityTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val reportFiles: ConfigurableFileCollection

    @TaskAction
    fun check() {
        val violations = reportFiles.files.flatMap { unstableParameters(it.readLines()) }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Composable parameters not inferred stable:\n" + violations.joinToString("\n") { "  $it" },
            )
        }
    }

    private fun unstableParameters(lines: List<String>): List<String> {
        var composable = ""
        var restartable = false
        val violations = mutableListOf<String>()
        for (line in lines) {
            when {
                !line.startsWith(" ") && "fun " in line -> {
                    composable = line.substringAfter("fun ").substringBefore("(")
                    restartable = line.startsWith("restartable")
                }

                restartable && line.startsWith("  ") && !line.startsWith("   ") -> {
                    val parameter = line.trim()
                    val firstToken = parameter.substringBefore(" ")
                    if (firstToken != "unused" && firstToken != "stable") {
                        violations += "$composable(${parameter.substringBefore(" =")})"
                    }
                }
            }
        }
        return violations
    }
}
