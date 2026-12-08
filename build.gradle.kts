// Root build: declares plugins once (without applying them) so every module
// uses the same versions from gradle/libs.versions.toml.
plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
}
