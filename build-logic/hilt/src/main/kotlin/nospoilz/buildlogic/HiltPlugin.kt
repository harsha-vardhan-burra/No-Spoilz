package nospoilz.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Convention plugin for Hilt modules.
 *
 * NOTE: Currently the modules apply `com.google.dagger.hilt.android` +
 * `com.google.devtools.ksp` directly (via the version catalog aliases), because
 * this convention plugin is not wired into an includeBuild yet. This plugin is
 * kept as the future single source of truth; when wired in, it will apply:
 *
 *  - com.google.dagger.hilt.android
 *  - com.google.devtools.ksp (NOT kapt)
 *  - ksp(libs.hilt.compiler)
 *
 * KAPT is deliberately NOT used anywhere in the repository (Kotlin 2.0 +
 * JavaPoet compatibility, and KSP is faster).
 */
class HiltPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.plugins.apply("com.google.dagger.hilt.android")
        project.plugins.apply("org.jetbrains.kotlin.android")
        project.plugins.apply("com.google.devtools.ksp")
    }
}