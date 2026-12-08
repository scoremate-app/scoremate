import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    // Java 17 bytecode runs on Android and on the server alike.
    jvm {
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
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
