plugins {
    alias(libs.plugins.kotlinJvm)
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:screen"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.test)
    implementation(libs.kotlinx.serialization.json)
}