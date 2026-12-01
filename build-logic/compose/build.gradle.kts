plugins {
    `kotlin-dsl`
    id("com.gradle.plugin-publish") version "2.1.0"
}

repositories {
    gradlePluginPortal()
}

group = "com.nospoilz.buildlogic"
version = "1.0.0"

gradlePlugin {
    plugins {
        create("nospoilz-compose") {
            id = "nospoilz.compose"
            implementationClass = "nospoilz.buildlogic.ComposePlugin"
        }
    }
}