import com.bksd.convention.pathToArtifactId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.repositories.PasswordCredentials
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

            val artifactIdBase = pathToArtifactId()
            val modulePath = path

            extensions.configure<PublishingExtension> {
                publications.withType<MavenPublication>().configureEach {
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
                providers.gradleProperty(GITHUB_PACKAGES_URL_PROPERTY).orNull?.let { packagesUrl ->
                    repositories.maven {
                        name = GITHUB_PACKAGES_REPOSITORY
                        url = uri(packagesUrl)
                        credentials(PasswordCredentials::class.java)
                    }
                }
            }
        }
    }

    private companion object {
        const val GITHUB_PACKAGES_URL_PROPERTY = "bksd.githubPackagesUrl"
        const val GITHUB_PACKAGES_REPOSITORY = "GitHubPackages"
    }
}
