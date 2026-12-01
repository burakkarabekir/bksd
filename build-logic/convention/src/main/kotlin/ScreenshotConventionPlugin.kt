import com.bksd.convention.library
import com.bksd.convention.libs
import com.bksd.convention.plugin
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class ScreenshotConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.plugin("roborazzi"))

            extensions.configure<RoborazziExtension> {
                outputDir.set(layout.projectDirectory.dir("src/screenshots"))
            }

            dependencies {
                "iosTestImplementation"(libs.library("roborazzi-compose-ios"))
            }
        }
    }
}
