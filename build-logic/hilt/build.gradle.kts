plugins {
    `kotlin-dsl`
    id("com.gradle.plugin-publish") version "2.1.0"
}

repositories {
    gradlePluginPortal()
    google()
    mavenCentral()
    maven { url = uri("https://dl.google.com/dl/android/maven2/") }
}

// Force javapoet version for Hilt compatibility with Kotlin 2.0
dependencies {
    "com.squareup:javapoet" version "1.13.0"
}

group = "com.nospoilz.buildlogic"
version = "1.0.0"

gradlePlugin {
    plugins {
        create("nospoilz-hilt") {
            id = "nospoilz.hilt"
            implementationClass = "nospoilz.buildlogic.HiltPlugin"
        }
    }
}