import app.cash.licensee.LicenseeTask
import com.android.build.api.artifact.SingleArtifact
import com.github.triplet.gradle.androidpublisher.ReleaseStatus
import groovy.json.JsonSlurper

// The Android application (docs/release.md). It holds no screens: those live in :app.
// AGP 9 compiles Kotlin itself, so no Kotlin plugin is applied here.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.gradle.play.publisher)
    alias(libs.plugins.licensee)
}

// Release builds are signed with the upload key (docs/release.md, change release-signing,
// design 1). Its path and passwords come from the developer's ~/.gradle/gradle.properties or,
// in CI, from ORG_GRADLE_PROJECT_* environment variables. Never from this repository.
val uploadSigningProperties = listOf(
    "scoremateUploadStoreFile",
    "scoremateUploadStorePassword",
    "scoremateUploadKeyPassword",
).associateWith { name -> providers.gradleProperty(name).orNull?.takeIf { it.isNotBlank() } }
val missingUploadSigning = uploadSigningProperties.filterValues { it == null }.keys.toList()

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
        versionCode = 13
        versionName = "0.3.1"
    }

    signingConfigs {
        if (missingUploadSigning.isEmpty()) {
            create("upload") {
                storeFile = file(uploadSigningProperties.getValue("scoremateUploadStoreFile")!!)
                storePassword = uploadSigningProperties.getValue("scoremateUploadStorePassword")
                keyAlias = "scoremate-upload"
                keyPassword = uploadSigningProperties.getValue("scoremateUploadKeyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Installs next to the Play build.
            applicationIdSuffix = ".debug"
        }
        release {
            // Without the upload key there is no signing config, and checkUploadSigning below
            // stops the release packaging, so no unsigned bundle or APK is ever written.
            if (missingUploadSigning.isEmpty()) {
                signingConfig = signingConfigs.getByName("upload")
            }
            // R8 shrinks code and resources (design 2). The libraries bring their own keep rules;
            // a proguard-rules.pro is added only for a failure that is actually seen.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

// Uploads the release bundle to Play's internal test track (change release-signing, design 4).
// `./gradlew :androidApp:publishReleaseBundle` runs only in the release workflow. There,
// google-github-actions/auth provides short-lived credentials through Workload Identity
// Federation, which GPP picks up as Application Default Credentials. No key file exists.
play {
    track.set("internal")
    releaseStatus.set(ReleaseStatus.COMPLETED)
    defaultToAppBundles.set(true)
    useApplicationDefaultCredentials.set(true)
}

dependencies {
    implementation(projects.app)
    implementation(projects.core)
    implementation(projects.store)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.core)
}

// Checks the licence of every library in the app and puts the list into the app as the asset
// app/cash/licensee/artifacts.json, which the Licences page reads (change settings-and-colours,
// design 8). `check` fails for a library whose licence is missing or not allowed here. Before
// allowing another one, see "CI checks on the release variant" in docs/release.md.
licensee {
    allow("Apache-2.0")
    bundleAndroidAsset.set(true)
}

// Fails a release build that would otherwise come out unsigned, naming the missing properties.
// Only the release packaging depends on it: compiling, lint, `check` and debug builds work
// without any key, for example in pull requests from forks.
val checkUploadSigning = tasks.register("checkUploadSigning") {
    group = "verification"
    description = "Fails if the Gradle properties for the upload key are missing."
    val missing = missingUploadSigning
    doLast {
        check(missing.isEmpty()) {
            "Release builds are signed with the upload key, but these Gradle properties are " +
                "missing or blank: ${missing.joinToString()}. Set them in ~/.gradle/gradle.properties " +
                "(docs/release.md, one-time setup, step 8)."
        }
    }
}
tasks.named { it in setOf("packageReleaseBundle", "signReleaseBundle", "packageRelease") }
    .configureEach { dependsOn(checkUploadSigning) }

// Prints versionName, so the release workflow can check that the tag `v<versionName>` matches
// the version written here (design 3).
tasks.register("printVersionName") {
    val versionName = android.defaultConfig.versionName
    doLast { println(versionName) }
}

// The app has no proprietary Google libraries (spec android-app, design 10 of android-portrait-app
// and design 8 of release-signing). This fails the build if Play Services, Firebase or ML Kit
// reaches the debug or the release runtime classpath, even through another library. It reads the
// resolved graphs, so no artifacts are downloaded for it.
val checkNoProprietaryDependencies = tasks.register("checkNoProprietaryDependencies") {
    group = "verification"
    description = "Fails if Play Services, Firebase or ML Kit is on androidApp's debug or release runtime classpath."
    val forbiddenGroups = listOf("com.google.android.gms", "com.google.firebase", "com.google.mlkit")
    // Every external module of each graph, as "group:name:version".
    val classpaths = listOf("debugRuntimeClasspath", "releaseRuntimeClasspath").associateWith { name ->
        configurations.named(name)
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
    }
    doLast {
        classpaths.forEach { (name, modules) ->
            val all = modules.get()
            println("$name:")
            all.forEach { println("  $it") }
            val forbidden = all.filter { module ->
                forbiddenGroups.any { module.startsWith("$it:") || module.startsWith("$it.") }
            }
            check(forbidden.isEmpty()) {
                "Proprietary Google libraries on the $name: ${forbidden.joinToString()}"
            }
            println("$name: ${all.size} modules, none from ${forbiddenGroups.joinToString()}.")
        }
    }
}

// The release app requests no permission (spec android-app, design 8 of release-signing). The only
// one allowed is the signature-level permission the app declares for itself, which androidx.core
// adds to guard its unexported receivers. It reads the merged manifest of the release variant,
// so neither signing nor R8 is needed for it.
val checkReleasePermissions = tasks.register("checkReleasePermissions") {
    group = "verification"
    description = "Fails if the release manifest requests any permission besides the app's own."
}
androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val manifest = variant.artifacts.get(SingleArtifact.MERGED_MANIFEST)
        val allowed = variant.applicationId.map { "$it.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" }
        checkReleasePermissions.configure {
            inputs.file(manifest)
            doLast {
                val requested = Regex("""<uses-permission(?:-sdk-23)?\s[^>]*android:name="([^"]+)"""")
                    .findAll(manifest.get().asFile.readText())
                    .map { it.groupValues[1] }
                    .toList()
                val unexpected = requested - allowed.get()
                check(unexpected.isEmpty()) {
                    "The release manifest requests permissions it must not: ${unexpected.joinToString()}"
                }
                println("Release manifest requests only ${requested.joinToString().ifEmpty { "no permission" }}.")
            }
        }
    }
}

// Every licence in Licensee's report has its text in the app, where the Licences page opens it
// (change settings-and-colours, design 9). The texts are named after the SPDX identifier.
val checkLicenceTexts = tasks.register("checkLicenceTexts") {
    group = "verification"
    description = "Fails if a library's licence has no text in the app."
    val reports = files(tasks.withType<LicenseeTask>().named { it.startsWith("licenseeAndroid") }.map { it.jsonOutput })
    val texts = fileTree(project(":app").file("src/commonMain/composeResources/files/licences")) { include("*.txt") }
    inputs.files(reports).withPropertyName("reports").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.files(texts).withPropertyName("texts").withPathSensitivity(PathSensitivity.RELATIVE)
    doLast {
        val available = texts.files.filter { it.length() > 0 }.map { it.name.removeSuffix(".txt") }.toSet()
        check(reports.files.isNotEmpty()) { "Licensee made no report." }
        for (report in reports.files) {
            // Libraries by the licence they need a text for; one without an SPDX identifier is named as it is.
            val needed = (JsonSlurper().parse(report) as List<*>).map { it as Map<*, *> }.flatMap { library ->
                val module = "${library["groupId"]}:${library["artifactId"]}"
                val known = (library["spdxLicenses"] as? List<*>).orEmpty().map { (it as Map<*, *>)["identifier"].toString() }
                val unknown = (library["unknownLicenses"] as? List<*>).orEmpty().map { (it as Map<*, *>).values.joinToString(" ") }
                (known + unknown).ifEmpty { listOf("no licence stated") }.map { it to module }
            }.groupBy({ it.first }, { it.second })
            val missing = needed.filterKeys { it !in available }
            check(missing.isEmpty()) {
                missing.entries.joinToString("\n", prefix = "No text in app/src/commonMain/composeResources/files/licences/ for:\n") { (licence, modules) ->
                    "  $licence (${modules.take(3).joinToString()}${if (modules.size > 3) " and ${modules.size - 3} more" else ""})"
                }
            }
            println("${report.parentFile.name}: ${needed.keys.joinToString()} of ${needed.values.flatten().size} libraries in the app.")
        }
    }
}

tasks.named("check") { dependsOn(checkNoProprietaryDependencies, checkReleasePermissions, checkLicenceTexts) }
