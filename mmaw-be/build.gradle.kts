// Loads every plugin once for all modules: Kotlin refuses to run from several classloaders.
plugins {
    id("mmaw.kotlin-module") apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ktor) apply false
}
