import com.bksd.convention.configureKotlinMultiplatform
import com.bksd.convention.library
import com.bksd.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            giveNestedTestingProjectItsOwnGroup()
            with(pluginManager) {
                apply("com.android.kotlin.multiplatform.library")
                apply("org.jetbrains.kotlin.multiplatform")
            }

            configureKotlinMultiplatform()

            dependencies {
                "commonTestImplementation"(libs.library("kotlin-test"))
                "commonTestImplementation"(libs.library("assertk"))
                "commonTestImplementation"(libs.library("turbine"))
                "commonTestImplementation"(libs.library("kotlinx-coroutines-test"))
            }
        }
    }

    /**
     * Every `-testing` artifact lives in a project named `testing`. Gradle identifies a project in a
     * dependency graph by group and name, so with one shared group they are indistinguishable when
     * another build includes this one. The parent's path joins the group; published coordinates do
     * not change (see the publish convention).
     */
    private fun Project.giveNestedTestingProjectItsOwnGroup() {
        val owner = parent ?: return
        if (name != TESTING_PROJECT_NAME || owner == rootProject) return
        group = "${rootProject.group}.${owner.path.trim(':').replace(':', '.').replace('-', '.')}"
    }

    private companion object {
        const val TESTING_PROJECT_NAME = "testing"
    }
}
