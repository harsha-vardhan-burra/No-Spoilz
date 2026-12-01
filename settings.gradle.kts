pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
        maven { url = uri("https://dl.google.com/dl/android/maven2/") }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
    versionCatalogs {
        create("libs") {
            from(files("libs.versions.toml"))
        }
    }
}

rootProject.name = "NoSpoilz"

include(":app")
include(":core:designsystem")
include(":core:detection")
include(":core:model")
include(":core:screen")
include(":core:ai")
include(":core:data")
include(":feature:onboarding")
include(":feature:watchlist")
include(":feature:settings")
include(":feature:diagnostics")
include(":testing:fakefeed")
include(":testing:fixtures")