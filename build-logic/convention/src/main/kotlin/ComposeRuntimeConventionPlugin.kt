import com.bksd.convention.configureComposeStability
import com.bksd.convention.library
import com.bksd.convention.libs
import com.bksd.convention.plugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class ComposeRuntimeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply(libs.plugin("convention-kmp-library"))
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            configureComposeStability()

            dependencies {
                "commonMainApi"(libs.library("compose-runtime"))
            }
        }
    }
}
