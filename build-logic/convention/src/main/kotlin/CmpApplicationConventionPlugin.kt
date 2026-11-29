import com.bksd.convention.libs
import com.bksd.convention.pathToFrameworkName
import com.bksd.convention.plugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.ExplicitApiMode
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

class CmpApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.plugin("convention-cmp-library"))

            extensions.configure<KotlinMultiplatformExtension> {
                // The sample app is not a published SDK module.
                explicitApi = ExplicitApiMode.Disabled

                targets.withType(KotlinNativeTarget::class.java).configureEach {
                    binaries.framework {
                        baseName = pathToFrameworkName()
                        isStatic = true
                    }
                }
            }

            tasks.matching { it.name.endsWith("LegacyAbi") || it.name.endsWith("KotlinAbi") }.configureEach {
                enabled = false
            }
        }
    }
}
