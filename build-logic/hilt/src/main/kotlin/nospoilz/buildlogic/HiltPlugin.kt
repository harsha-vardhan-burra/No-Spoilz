package nospoilz.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPlugin
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.implementation
import org.gradle.kotlin.dsl.kapt

class HiltPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.plugins.apply("com.google.dagger.hilt.android")
        project.plugins.apply("org.jetbrains.kotlin.android")
        project.plugins.apply("kotlin-kapt")

        val libs = project.extensions.getByType<VersionCatalogsExtension>().named("libs")!!

        project.configure<com.android.build.api.dsl.LibraryExtension> {
            namespace = "com.nospoilz.${project.name.replace(":", ".")}"
            defaultConfig {
                minSdk = 30
                targetSdk = 34
                consumerProguardFiles("consumer-rules.pro")
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            kotlinOptions {
                jvmTarget = "17"
            }
        }

        project.dependencies {
            "implementation"(libs.androidx.core.ktx)
            "implementation"(libs.androidx.lifecycle.runtime)
            "implementation"(libs.androidx.lifecycle.viewmodel)
            "implementation"(libs.kotlinx.coroutines.android)
            "implementation"(libs.kotlinx.coroutines.test)
            "implementation"(libs.hilt.android)
            "kapt"(libs.hilt.compiler)
        }

        project.tasks.withType(org.jetbrains.kotlin.gradle.tasks.KotlinCompile::class.java).configureEach {
            kotlinOptions {
                freeCompilerArgs += listOf(
                    "-Xopt-in=kotlin.RequiresOptIn",
                    "-Xopt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
                    "-Xopt-in=androidx.compose.material3.ExperimentalMaterial3Api"
                )
            }
        }
    }
}