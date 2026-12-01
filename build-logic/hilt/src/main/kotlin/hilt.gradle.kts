package nospoilz.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.ksp

class HiltPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        with(project) {
            pluginManager.apply("com.google.dagger.hilt")
            pluginManager.apply("dev.zacsweers.ktlint")
            pluginManager.apply("io.gitlab.arturbosch.detekt")
            pluginManager.apply("org.jetbrains.kotlinx.kover")

            val libs = project.extensions.getByType<VersionCatalogsExtension>().named("libs")!!

            dependencies {
                implementation(libs.hilt.android)
                // For testing
                testImplementation(libs.hilt.androidTesting)
            }

            tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
                kotlinOptions {
                    freeCompilerArgs += listOf(
                        "-Xopt-in=kotlin.RequiresOptIn",
                        "-Xopt-in=kotlinx.coroutines.ExperimentalCoroutinesApi"
                    )
                }
            }
        }
    }
}