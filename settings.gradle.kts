rootProject.name = "scoremate"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    // No strict repositoriesMode: the Kotlin JS/Wasm plugin adds its own
    // repositories (Node.js, Binaryen downloads) at project level.
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

// The shared rules core (ADR-0003).
include(":core")
// Offline storage of Profiles and Matches (SQLDelight), the shared Compose UI, and the
// Android application that hosts it (design of change android-portrait-app, decision 2).
include(":store")
include(":app")
include(":androidApp")
