plugins {
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.nospoilz.settings"
    compileSdk = 34
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ai"))
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt)
}