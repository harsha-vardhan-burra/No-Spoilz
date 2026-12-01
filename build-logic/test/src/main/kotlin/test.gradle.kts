package nospoilz.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.implementation
import org.gradle.kotlin.dsl.testImplementation

class TestPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        with(project) {
            pluginManager.apply("dev.zacsweers.ktlint")
            pluginManager.apply("io.gitlab.arturbosch.detekt")
            pluginManager.apply("org.jetbrains.kotlinx.kover")

            dependencies {
                val libs = project.the<VersionCatalogsExtension>().named("libs")!!
                testImplementation(libs.junit)
                testImplementation(libs.kotest.assertions)
                testImplementation(libs.kotest.runner.junit)
                testImplementation(libs.truth)
                testImplementation(libs.mockk)
                testImplementation(libs.turbine)
                testImplementation(libs.kotlinx.coroutines.test)
            }

            tasks.withType<Test>().configureEach {
                useJUnitPlatform()
                testLogging {
                    events("passed", "skipped", "failed", "standardOut", "standardError")
                    exceptionFormat = "full"
                }
            }
        }
    }
}