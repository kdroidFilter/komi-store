import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Adds the browser to a module without UI; `localMain` holds what only the installed apps can do. */
class WebConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.extensions.configure<KotlinMultiplatformExtension> {
            js { browser() }

            with(sourceSets) {
                val localMain = create("localMain") { dependsOn(getByName("commonMain")) }
                getByName("androidMain").dependsOn(localMain)
                getByName("jvmMain").dependsOn(localMain)
            }
        }
    }
}
