// Loads the plugins once for all modules: the Kotlin plugin must not be loaded
// again in a module that adds another plugin, such as `app`.
plugins {
    id("mmaw.kotlin-module") apply false
    alias(libs.plugins.ktlint)
    alias(libs.plugins.ktor) apply false
}

// `build-logic` is a separate build, so `./gradlew detekt ktlintCheck` would skip it.
private val buildLogic = gradle.includedBuild("build-logic")

tasks.register("detekt") {
    dependsOn(buildLogic.task(":detekt"))
}

tasks.ktlintCheck {
    dependsOn(buildLogic.task(":ktlintCheck"))
}
