rootProject.name = "scoremate"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    // No strict repositoriesMode: the Kotlin JS/Wasm plugin adds its own
    // repositories (Node.js, Binaryen downloads) at project level.
    repositories {
        mavenCentral()
    }
}

// The shared rules core (ADR-0003). More modules join here as the app grows.
include(":core")
