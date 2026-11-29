import androidx.room3.gradle.RoomExtension
import com.bksd.convention.library
import com.bksd.convention.libs
import com.bksd.convention.plugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class RoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply(libs.plugin("ksp"))
                apply(libs.plugin("room3"))
            }

            extensions.configure<RoomExtension> {
                schemaDirectory(layout.projectDirectory.dir("schemas"))
            }

            dependencies {
                "commonMainImplementation"(libs.library("room3-runtime"))
                "commonMainImplementation"(libs.library("androidx-sqlite-bundled"))
                listOf("kspAndroid", "kspIosArm64", "kspIosSimulatorArm64").forEach { configuration ->
                    add(configuration, libs.library("room3-compiler"))
                }
            }
        }
    }
}
