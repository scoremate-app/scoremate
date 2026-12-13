import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

kotlin {
    // Java 17 bytecode runs on Android and on the server alike.
    jvm {
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
    }
    // Android: the app's own copy of the rules. The common tests and golden cases also run
    // here as host tests, so Android is checked like every other target (rules-parity).
    android {
        namespace = "scoremate.core"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
        withHostTest {}
    }
    // JS and Wasm tests run in Node.js, which the Kotlin plugin downloads itself.
    js { nodejs() }
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs { nodejs() }
    // iOS: compiled and tested on macOS only (CI), skipped on Linux.
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        // commonMain has no dependencies on purpose: pure Kotlin, no IO.
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
