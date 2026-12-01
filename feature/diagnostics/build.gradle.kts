plugins {
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.nospoilz.diagnostics"
    compileSdk = 34
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:screen"))
    implementation(project(":core:detection"))
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt)
}