import com.bksd.convention.libs
import com.bksd.convention.pathToArtifactId
import com.bksd.convention.plugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType

/**
 * Publishes a module under the bksd coordinates: group and version come from the root
 * `gradle.properties`, the artifact ID is derived from the project path. KMP adds the
 * per-target suffixes and the sources jars itself.
 */
class PublishConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("maven-publish")
            pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
                pluginManager.apply(libs.plugin("dokka"))
            }

            val artifactIdBase = pathToArtifactId()
            val modulePath = path
            val publishedGroup = rootProject.group.toString()

            extensions.configure<PublishingExtension> {
                publications.withType<MavenPublication>().configureEach {
                    groupId = publishedGroup
                    artifactId = artifactId.replaceFirst(project.name, artifactIdBase)
                    pom {
                        name.set(artifactIdBase)
                        description.set("bksd SDK module $modulePath")
                        licenses {
                            license {
                                name.set("MIT License")
                                url.set("https://opensource.org/licenses/MIT")
                            }
                        }
                    }
                }
            }
        }
    }
}
