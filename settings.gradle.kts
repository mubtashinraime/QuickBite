// Put this file at: <project-root>/settings.gradle.kts
pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
    plugins {
        // Android Gradle Plugin - adjust version if Android Studio recommends a different one
        id("com.android.application") version "8.1.1"
        id("com.android.library") version "8.1.1"
        // Google Services plugin (for google-services.json)
        id("com.google.gms.google-services") version "4.3.15"
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "QuickBite"
include(":app")