import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.NamedDomainObjectProvider
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.gradle.language.base.plugins.LifecycleBasePlugin

/**
 * Opts a module into detekt with the default rule set. detekt never runs as part of `check`.
 */
class DetektConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("dev.detekt")

            extensions.configure<DetektExtension> {
                buildUponDefaultConfig.set(true)
                parallel.set(true)
            }

            val buildDir = layout.buildDirectory.get().asFile
            tasks.withType<Detekt>().configureEach {
                reports {
                    html.required.set(true)
                    sarif.required.set(true)
                    markdown.required.set(false)
                    checkstyle.required.set(false)
                }
                exclude("**/build/**")
                // Generated source roots sit inside build/, so their relative paths never contain build/.
                exclude { it.file.startsWith(buildDir) }
            }

            tasks.matching { it.name == LifecycleBasePlugin.CHECK_TASK_NAME }.configureEach {
                setDependsOn(dependsOn.filterNot { it.isDetektTask() })
            }
        }
    }

    private fun Any.isDetektTask(): Boolean =
        when (this) {
            is NamedDomainObjectProvider<*> -> name.startsWith(DETEKT_TASK)
            is Task -> name.startsWith(DETEKT_TASK)
            is String -> substringAfterLast(':').startsWith(DETEKT_TASK)
            else -> false
        }

    private companion object {
        const val DETEKT_TASK = "detekt"
    }
}
