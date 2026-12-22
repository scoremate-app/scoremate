import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.sqldelight)
}

kotlin {
    // The JVM target exists so the store's tests run on the plain JVM with the SQLite JDBC
    // driver, without an emulator. The app uses the Android target.
    jvm {
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
    }
    android {
        namespace = "scoremate.store"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
        // Device tests run on an emulator with Android's own SQLite, such as the load test of the
        // figures on Android 8.0 (change match-figures, design 7). Test-only: nothing reaches the app.
        withDeviceTestBuilder {}.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.android.driver)
        }
        jvmMain.dependencies {
            implementation(libs.sqldelight.sqlite.driver)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.ext.junit)
        }
    }
}

sqldelight {
    databases {
        create("ScoreMateDatabase") {
            packageName.set("scoremate.store.db")
            // Every schema version is kept as a .db file, so later migrations are verified
            // against it in the build (match-storage: "Saved data survives app updates").
            schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
            verifyMigrations.set(true)
        }
    }
}

// MigrationTest fills copies of the kept schemas with data from released versions.
tasks.withType<Test>().configureEach {
    systemProperty("scoremate.schemas", file("src/commonMain/sqldelight/databases").absolutePath)
}
