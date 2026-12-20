import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    // The shared UI. Only Android for now; the web target joins this module later (ADR-0003).
    android {
        namespace = "scoremate.app"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
        androidResources { enable = true }
        // android.util.Log does nothing in host tests instead of throwing.
        withHostTest { isReturnDefaultValues = true }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core)
            implementation(projects.store)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
            implementation(libs.androidx.navigation3.ui)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.core)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.android.driver)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.sqldelight.sqlite.driver)
        }
    }
}

compose.resources {
    packageOfResClass = "scoremate.app.resources"
    publicResClass = false
}

// Some host tests compare the code with files: the three strings.xml, the fonts and licence texts,
// the repository's LICENSE, the design tokens, and the start themes of :androidApp.
tasks.withType<Test>().configureEach {
    systemProperty("scoremate.composeResources", file("src/commonMain/composeResources").absolutePath)
    systemProperty("scoremate.repository", rootDir.absolutePath)
    inputs.dir("src/commonMain/composeResources").withPropertyName("composeResources").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.files("../LICENSE", "../docs/design/tokens.json", fileTree("../androidApp/src/main/res") { include("values*/*.xml") })
        .withPropertyName("repositoryFiles").withPathSensitivity(PathSensitivity.RELATIVE)
}
