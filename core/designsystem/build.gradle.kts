plugins {
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.nospoilz.designsystem"
    compileSdk = 34
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(project(":core:model"))

    // Import the BOM (Bill of Materials) for managing Compose versions
    // Using BOM for all Compose libraries to ensure version compatibility
    implementation(platform(libs.compose.bom))

    // Core Compose - use api to re-export to consumers
    api(libs.compose.ui)
    api(libs.compose.ui.graphics)
    api(libs.compose.ui.text)
    api(libs.compose.ui.unit)
    api(libs.compose.ui.util)
    api(libs.compose.foundation)
    api(libs.compose.foundation.layout)
    api(libs.compose.animation)

    // Material3
    api(libs.compose.material3)

    // Navigation Compose - api to re-export to consumers
    api(libs.androidx.navigation.compose)

    // Material Icons Extended - api to re-export icons to consumers
    api(libs.compose.material.icons.extended)

    // Material Components for XML themes
    implementation(libs.androidx.material)
}