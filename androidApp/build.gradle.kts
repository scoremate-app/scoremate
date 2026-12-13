// The Android application (docs/release.md). It holds no screens: those live in :app.
// AGP 9 compiles Kotlin itself, so no Kotlin plugin is applied here.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "scoremate.android"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "de.scoremate.app"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // The first release of the new app is 10, above every build of the old app.
        versionCode = 10
        versionName = "0.1.0"
    }

    buildTypes {
        debug {
            // Installs next to the Play build.
            applicationIdSuffix = ".debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(projects.app)
    implementation(projects.store)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.core)
}

// The app has no proprietary Google libraries (spec android-app, design 10). This fails the
// build if Play Services, Firebase or ML Kit reaches the debug runtime classpath, even through
// another library. It reads the resolved graph, so no artifacts are downloaded for it.
val checkNoProprietaryDependencies = tasks.register("checkNoProprietaryDependencies") {
    group = "verification"
    description = "Fails if Play Services, Firebase or ML Kit is on androidApp's debug runtime classpath."
    val forbiddenGroups = listOf("com.google.android.gms", "com.google.firebase", "com.google.mlkit")
    // Every external module in the graph, as "group:name:version".
    val modules = configurations.named("debugRuntimeClasspath")
        .flatMap { it.incoming.resolutionResult.rootComponent }
        .map { root ->
            val seen = mutableSetOf<ResolvedComponentResult>()
            val queue = ArrayDeque(listOf(root))
            while (queue.isNotEmpty()) {
                val component = queue.removeFirst()
                if (!seen.add(component)) continue
                component.dependencies.filterIsInstance<ResolvedDependencyResult>().forEach { queue.add(it.selected) }
            }
            seen.mapNotNull { it.id as? ModuleComponentIdentifier }
                .map { "${it.group}:${it.module}:${it.version}" }
                .sorted()
        }
    doLast {
        val all = modules.get()
        all.forEach { println(it) }
        val forbidden = all.filter { module ->
            forbiddenGroups.any { module.startsWith("$it:") || module.startsWith("$it.") }
        }
        check(forbidden.isEmpty()) {
            "Proprietary Google libraries on the debug runtime classpath: ${forbidden.joinToString()}"
        }
        println("${all.size} modules, none from ${forbiddenGroups.joinToString()}.")
    }
}

tasks.named("check") { dependsOn(checkNoProprietaryDependencies) }
